package com.stayfit.server.domain.user.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

public class UserFinanceReqDTO {

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record UpdateUserFinanceRequest(
            Long capital,
            Long annualIncome,
            Long totalDebtAmount,
            Long monthlyRepayment,
            Boolean isHomeOwner
    ) {}
}
