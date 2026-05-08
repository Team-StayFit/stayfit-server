package com.stayfit.server.domain.user.dto;

import com.stayfit.server.domain.user.entity.UserFinance;
import lombok.Builder;

public class UserFinanceResDTO {

    @Builder
    public record Detail(
            Long userId,
            Long capital,
            Long annualIncome,
            Long totalDebtAmount,
            Long monthlyRepayment,
            Boolean isHomeOwner

    ) {
        public static Detail from(UserFinance userFinance) {
            return Detail.builder()
                    .userId(userFinance.getId())
                    .capital(userFinance.getCapital())
                    .annualIncome(userFinance.getAnnualIncome())
                    .totalDebtAmount(userFinance.getTotalDebtAmount())
                    .monthlyRepayment(userFinance.getMonthlyRepayment())
                    .isHomeOwner(userFinance.getIsHomeOwner())
                    .build();
        }
    }
}
