package com.stayfit.server.domain.user.dto;

public class UserFinanceReqDTO {

    public record Update(
            Long capital,
            Long annualIncome,
            Long totalDebtAmount,
            Long monthlyRepayment,
            Boolean isHomeOwner
    ) {}
}
