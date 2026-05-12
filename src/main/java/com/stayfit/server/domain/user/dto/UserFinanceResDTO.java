package com.stayfit.server.domain.user.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.stayfit.server.domain.user.entity.UserFinance;
import lombok.Builder;

public class UserFinanceResDTO {

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @Builder
    public record UserFinanceDetailResult(
            Long userId,
            Long capital,
            Long annualIncome,
            Long totalDebtAmount,
            Long monthlyRepayment,
            Boolean isHomeOwner

    ) {
        public static UserFinanceDetailResult from(UserFinance userFinance) {
            return UserFinanceDetailResult.builder()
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
