package com.stayfit.server.domain.loan.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.constraints.NotBlank;

public class LoanReqDTO {

    // [핵심] 이 어노테이션이 JSON의 loan_type을 Java의 loanType으로 자동 변환해줍니다.
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record LoanSearchCondition(
            @NotBlank(message = "대출 목적(전세/주담대)은 필수입니다.")
            String loanType, // DEPOSIT(전세), MORTGAGE(주담대)

            String bankName,

            String rateType, // 고정, 변동금리

            String repaymentType, // 만기일시상환, 분할상환

            String mortgageType   // 선택: 주담대일 경우 아파트/아파트외 구분
    ) {}
}
