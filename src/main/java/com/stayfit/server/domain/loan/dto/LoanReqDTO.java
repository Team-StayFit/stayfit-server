package com.stayfit.server.domain.loan.dto;

import jakarta.validation.constraints.NotBlank;

public class LoanReqDTO {

    public record Search(
            @NotBlank(message = "대출 목적(전세/주담대)은 필수입니다.")
            String loanType, // DEPOSIT(전세), MORTGAGE(주담대)
            String bankName,
            String rateType, // 고정, 변동금리
            String repaymentType, // 만기일시상환, 분할상환
            String mortgageType   // 선택: 주담대일 경우 아파트/아파트외 구분
    ) {}
}
