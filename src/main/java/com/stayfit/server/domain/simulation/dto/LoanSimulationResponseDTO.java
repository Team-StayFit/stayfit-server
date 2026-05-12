package com.stayfit.server.domain.simulation.dto;

import lombok.Builder;

public class LoanSimulationResponseDTO {

    @Builder
    public record Result(
            Long finalLoanLimit,    // 최종 대출 가능 한도
            Long neededAmount,      // 실제 필요한 대출 금액 (매물가 - 내 자본)
            Long gapAmount,         // 부족한 금액 (neededAmount - finalLoanLimit)
            boolean isPossible,     // 실행 가능 여부
            Long monthlyRepayment,  // 예상 월 상환액
            Analysis analysis       // 추가 분석 정보
    ) {}

    @Builder
    public record Analysis(
            String limitSource,     // 한도를 결정한 결정적 요인 (예: "DSR 규제", "정부 LTV 캡")
            Double dsrValue,        // 계산된 예상 DSR 수치
            Double appliedLtv       // 적용된 최종 LTV 비율
    ) {}
}
