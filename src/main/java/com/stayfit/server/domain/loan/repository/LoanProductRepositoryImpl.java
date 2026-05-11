package com.stayfit.server.domain.loan.repository;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.stayfit.server.domain.loan.dto.LoanReqDTO;
import com.stayfit.server.domain.loan.entity.LoanProduct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.stayfit.server.domain.loan.entity.QLoanProduct.loanProduct;
import static com.stayfit.server.domain.loan.entity.QLoanOption.loanOption;

@Repository
@RequiredArgsConstructor
public class LoanProductRepositoryImpl implements LoanProductRepositoryCustom {

    private final JPAQueryFactory queryFactory;


    @Override
    public List<LoanProduct> searchLoans(LoanReqDTO.LoanSearchCondition condition) {
        return queryFactory
                .selectFrom(loanProduct).distinct()
                .leftJoin(loanProduct.options, loanOption).fetchJoin()
                .where(
                        eqLoanType(condition.loanType()),
                        eqBankName(condition.bankName()),
                        eqRateType(condition.rateType()),
                        eqRepaymentType(condition.repaymentType()),
                        eqMortgageType(condition.mortgageType(), condition.loanType()) // 주담대/전세 분기 처리
                )
                .fetch();
    }

    // --- 동적 쿼리를 위한 BooleanExpression ---
    private BooleanExpression eqLoanType(String loanType) {
        return loanType != null ? loanProduct.loanType.eq(loanType) : null;
    }

    private BooleanExpression eqBankName(String bankName) {
        return bankName != null ? loanProduct.bankName.eq(bankName) : null;
    }

    private BooleanExpression eqRateType(String rateType) {
        return rateType != null ? loanOption.rateType.eq(rateType) : null;
    }

    private BooleanExpression eqRepaymentType(String repaymentType) {
        return repaymentType != null ? loanOption.repaymentType.eq(repaymentType) : null;
    }

    private BooleanExpression eqMortgageType(String mortgageType, String loanType) {
        // 전세대출(DEPOSIT)은 담보물 조건이 무의미하므로 필터링 패스
        if ("DEPOSIT".equals(loanType)) {
            return null;
        }
        // 주담대(MORTGAGE)인데 담보유형이 안 들어왔다면 기본값 "아파트"로 필터링
        if (mortgageType == null) {
            return loanOption.mortgageType.eq("아파트");
        }
        return loanOption.mortgageType.eq(mortgageType);
    }
}
