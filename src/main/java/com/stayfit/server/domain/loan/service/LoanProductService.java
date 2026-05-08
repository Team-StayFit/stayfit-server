package com.stayfit.server.domain.loan.service;

import com.stayfit.server.domain.loan.entity.LoanOption;
import com.stayfit.server.domain.loan.entity.LoanProduct;
import com.stayfit.server.domain.loan.enums.FinanceGroup;
import com.stayfit.server.domain.loan.repository.LoanProductRepository;
import com.stayfit.server.externalapi.client.LoanProductClient;
import com.stayfit.server.externalapi.dto.loan_basic.LoanProductResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// TODO: 나중에 헷갈리지 않게 클래스 명 리펙토링 필요!!

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanProductService {

    private final LoanProductClient loanProductClient;
    private final LoanProductRepository loanProductRepository;

    @Transactional
    public void syncLoanProducts() {
        String bankCode = FinanceGroup.BANK.getCode();

        // 1. 주담대 수집 (MORTGAGE)
        fetchAndSave(bankCode, "mortgageLoanProductsSearch", "MORTGAGE");

        // 2. 전세 수집 (DEPOSIT)
        fetchAndSave(bankCode, "rentHouseLoanProductsSearch", "DEPOSIT");

        log.info("모든 대출 상품 동기화 완료했습니다.");
    }

    private void fetchAndSave(String groupCode, String serviceName, String loanType) {
        int currentPage = 1;
        int maxPage = 1;

        do {
            LoanProductResponse response = loanProductClient.fetchLoanProduct(serviceName, groupCode, currentPage);

            if (response == null || response.getResult() == null) {
                log.warn("데이터가 비어 있습니다. 프로세스를 종료합니다.");
                return;
            }

            maxPage = response.getResult().getMax_page_no();

            saveProducts(response, loanType);

            log.info("{} 수집 중: {} / {} 페이지 완료", loanType, currentPage, maxPage);
            currentPage++;
        } while (currentPage <= maxPage);
    }


    private void saveProducts(LoanProductResponse response, String loanType) {
        LoanProductResponse.Result result = response.getResult();

        for (LoanProductResponse.ProductItem item : result.getBaseList()) {
            LoanProduct product = LoanProduct.builder()
                    .id(item.getFin_prdt_cd())
                    .loanType(loanType)
                    .financeCompanyNo(item.getFin_co_no())
                    .bankName(item.getKor_co_nm())
                    .productName(item.getFin_prdt_nm())
                    .loanLimit(item.getLoan_lmt())
                    .dclsStartDay(item.getDcls_strt_day())
                    .dclsEndDay(item.getDcls_end_day())
                    .build();

            if (result.getOptionList() != null) {
                result.getOptionList().stream()
                        .filter(optDto -> optDto.getFin_prdt_cd().equals(item.getFin_prdt_cd()))
                        .forEach(optDto -> {
                            LoanOption option = LoanOption.builder()
                                    .repaymentType(optDto.getRpay_type_nm())
                                    .rateType(optDto.getLend_rate_type_nm())
                                    .lendRateMin(optDto.getLend_rate_min())
                                    .lendRateMax(optDto.getLend_rate_max()) // 엔티티 필드명 주의
                                    .lendRateAvg(optDto.getLend_rate_avg())
                                    .mortgageType(optDto.getMrtg_type_nm())
                                    .loanProduct(product) // 연관관계 설정
                                    .build();

                            product.getOptions().add(option);
                        });
            }
            loanProductRepository.save(product);
        }
    }
}
