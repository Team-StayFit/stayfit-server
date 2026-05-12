package com.stayfit.server.domain.simulation.service;

import com.stayfit.server.domain.loan.entity.LoanOption;
import com.stayfit.server.domain.loan.entity.LoanProduct;
import com.stayfit.server.domain.property.entity.Property;
import com.stayfit.server.domain.property.entity.PropertyTransaction;
import com.stayfit.server.domain.property.entity.RegulationPolicy;
import com.stayfit.server.domain.property.enums.TransactionType;
import com.stayfit.server.domain.property.model.PolicyRules;
import com.stayfit.server.domain.property.repository.RegulationPolicyRepository;
import com.stayfit.server.domain.simulation.dto.LoanSimulationResponseDTO;
import com.stayfit.server.domain.user.entity.UserFinance;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoanSimulationService {

    private final RegulationPolicyRepository regulationRepository;

    public LoanSimulationResponseDTO.Result simulate(UserFinance user, Property property, LoanOption option) {
        LoanProduct product = option.getLoanProduct();
        boolean isDeposit = "DEPOSIT".equals(product.getLoanType());

        // 1. 기준 금액 산정 (전세면 보증금, 매매면 매매가)
        Long basePrice = getBasePrice(property, isDeposit);
        Long neededAmount = basePrice - user.getCapital();

        if (neededAmount <= 0) {
            return createSafeResult(0L, 0L, true);
        }

        // 2. 3대 한도 필터 계산
        // [필터 1] 정부 규제 한도
        RegulationPolicy policy = regulationRepository.findBySggCode(property.getAddressCode().getId().substring(0, 5))
                .orElseThrow(() -> new IllegalArgumentException("해당 지역 규제 정보가 없습니다."));
        PolicyRules.TargetRule rule = getTargetRule(policy.getTemplate().getPolicyRules(), user);
        Long regLimit = isDeposit ? rule.deposit().calculateLimit(basePrice) : rule.mortgage().calculateLimit(basePrice);

        // [필터 2] 은행 상품 한도
        Long prodLimit = calculateProductLimit(product.getLoanLimit(), basePrice);

        // [필터 3] 개인 DSR 한도
        Double dsrRateLimit = isDeposit ? rule.deposit().dsrLimit() : rule.mortgage().dsrLimit();
        Double stressRate = isDeposit ? 0.0 : rule.mortgage().stressDsrRate();
        Long dsrLimit = calculateDsrLimit(user, option.getLendRateAvg(), dsrRateLimit, stressRate, isDeposit);

        // 3. 최저 한도 결정 및 분석 (어떤 규제가 가장 강력했는가?)
        Map<Long, String> limitMap = new TreeMap<>();
        limitMap.put(regLimit, "정부 LTV/금액 규제");
        limitMap.put(prodLimit, "은행 상품 자체 한도");
        limitMap.put(dsrLimit, "개인 상환 능력(DSR) 제한");

        Long finalLoanLimit = limitMap.keySet().iterator().next(); // 가장 작은 키(금액)
        String limitSource = limitMap.get(finalLoanLimit);

        // 4. 결과 조립
        boolean isPossible = finalLoanLimit >= neededAmount;
        Long monthlyRepayment = calculateMonthlyRepayment(finalLoanLimit, option.getLendRateAvg(), isDeposit);

        return LoanSimulationResponseDTO.Result.builder()
                .finalLoanLimit(finalLoanLimit)
                .neededAmount(neededAmount)
                .gapAmount(isPossible ? 0L : neededAmount - finalLoanLimit)
                .isPossible(isPossible)
                .monthlyRepayment(monthlyRepayment)
                .analysis(LoanSimulationResponseDTO.Analysis.builder()
                        .limitSource(limitSource)
                        .dsrValue(calculateCurrentDsr(user, finalLoanLimit, option.getLendRateAvg(), isDeposit))
                        .appliedLtv((double) finalLoanLimit / basePrice)
                        .build())
                .build();
    }

    private Long calculateDsrLimit(UserFinance user, Double rate, Double dsrLimit, Double stress, boolean isDeposit) {
        if (dsrLimit == null || dsrLimit >= 1.0) return Long.MAX_VALUE;
        long annualAvailable = (long) (user.getAnnualIncome() * dsrLimit) - (user.getMonthlyRepayment() * 12);
        if (annualAvailable <= 0) return 0L;

        double applyRate = (rate / 100.0) + (stress != null ? stress : 0.0);
        double factor = isDeposit ? applyRate : (applyRate + (1.0 / 40.0)); // 40년 만기
        return (long) (annualAvailable / factor);
    }

    private Long calculateProductLimit(String raw, Long basePrice) {
        if (!StringUtils.hasText(raw)) return Long.MAX_VALUE;
        double rate = 1.0;
        long amountCap = Long.MAX_VALUE;

        for (String part : raw.split(",")) {
            String clean = part.trim();
            if (clean.contains("%")) {
                rate = Double.parseDouble(clean.replaceAll("[^0-9.]", "")) / 100.0;
            } else {
                String num = clean.replaceAll("[^0-9]", "");
                if (!num.isEmpty()) amountCap = Long.parseLong(num);
            }
        }
        return Math.min((long) (basePrice * rate), amountCap);
    }

    private Long calculateMonthlyRepayment(Long loanAmount, Double rate, boolean isDeposit) {
        double monthlyRate = (rate / 100.0) / 12.0;
        if (isDeposit) return (long) (loanAmount * monthlyRate); // 전세는 이자만

        // 매매: 원리금균등 (40년)
        int n = 480;
        return (long) (loanAmount * (monthlyRate * Math.pow(1 + monthlyRate, n)) / (Math.pow(1 + monthlyRate, n) - 1));
    }

    private Double calculateCurrentDsr(UserFinance user, Long newLoan, Double rate, boolean isDeposit) {
        long annualNewRepayment = calculateMonthlyRepayment(newLoan, rate, isDeposit) * 12;
        long totalAnnualRepayment = (user.getMonthlyRepayment() * 12) + annualNewRepayment;
        return (double) totalAnnualRepayment / user.getAnnualIncome();
    }

    private Long getBasePrice(Property property, boolean isDeposit) {
        TransactionType target = isDeposit ? TransactionType.LEASE : TransactionType.TRADING;
        return property.getPropertyTransactions().stream()
                .filter(t -> t.getType() == target)
                .findFirst()
                .map(PropertyTransaction::getPrice)
                .orElseThrow(() -> new IllegalArgumentException("실거래가 데이터가 부족합니다."));
    }

    private PolicyRules.TargetRule getTargetRule(PolicyRules rules, UserFinance user) {
        return user.getIsHomeOwner() ? rules.general() : rules.firstTimeBuyer();
    }

    private LoanSimulationResponseDTO.Result createSafeResult(Long limit, Long needed, boolean possible) {
        return LoanSimulationResponseDTO.Result.builder()
                .finalLoanLimit(limit).neededAmount(needed).gapAmount(0L).isPossible(possible)
                .monthlyRepayment(0L).build();
    }
}