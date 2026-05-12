package com.stayfit.server.domain.property.model;

import java.util.List;

public record PolicyRules(
        TargetRule general,           // 일반 (무주택 / 1주택자)
        TargetRule firstTimeBuyer,    // 생애최초 주택구입자
        TargetRule multiHomeOwner     // 다주택자
) {

    public record TargetRule(
            MortgageRule mortgage,    // 매매 관련 규제
            DepositRule deposit         // 전세 관련 규제
    ) {}

    /**
     * 매매 대출 규제 로직
     */
    public record MortgageRule(
            Double dsrLimit,              // DSR 한도 (예: 0.4)
            Double stressDsrRate,         // 스트레스 DSR 가산 금리 (예: 0.03)
            List<LtvBracket> ltvBrackets  // 가격대별 LTV 및 금액 캡 리스트
    ) {
        public Long calculateLimit(Long propertyPrice) {
            if (ltvBrackets == null || ltvBrackets.isEmpty()) return 0L;

            // 집값이 속한 구간(Bracket)을 찾아 금액 계산 후 캡(MaxLimit) 적용
            return ltvBrackets.stream()
                    .filter(bracket -> propertyPrice > bracket.minPrice() && propertyPrice <= bracket.maxPrice())
                    .findFirst()
                    .map(bracket -> {
                        long calculatedByRate = (long) (propertyPrice * bracket.ltvRate());
                        // 계산된 금액과 해당 구간의 절대 상한액 중 작은 값 반환
                        return Math.min(calculatedByRate, bracket.bracketMaxLimit());
                    })
                    .orElse(0L);
        }
    }

    /**
     * 전세 대출 규제 로직
     */
    public record DepositRule(
            Double dsrLimit,          // 전세 대출 시 적용되는 DSR (2026 규제 대응)
            Double depositRate,       // 보증금 대비 대출 비율 (예: 0.8)
            Long maxDepositLimit,     // 대출이 가능한 보증금 자체의 상한액 (예: 7억 이하만 가능)
            Long absoluteMaxLimit     // 대출 실행액의 절대 상한액 (예: 최대 5억)
    ) {
        public Long calculateLimit(Long depositAmount) {
            // 1. 보증금 자체가 규제 선을 넘으면 대출 불가
            if (maxDepositLimit != null && depositAmount > maxDepositLimit) return 0L;

            // 2. (보증금 * 비율)과 (절대 한도) 중 작은 값 선택
            long calculatedByRate = (long) (depositAmount * depositRate);
            return absoluteMaxLimit != null ? Math.min(calculatedByRate, absoluteMaxLimit) : calculatedByRate;
        }
    }

    /**
     * 매매 시 가격 구간별 세부 규칙
     */
    public record LtvBracket(
            Long minPrice,           // 구간 시작가 (단위: 만 원)
            Long maxPrice,           // 구간 종료가 (단위: 만 원)
            Double ltvRate,          // LTV 비율 (예: 0.4)
            Long bracketMaxLimit     // 해당 구간에서 허용하는 최대 대출액 (예: 6억 -> 60000)
    ) {}
}
