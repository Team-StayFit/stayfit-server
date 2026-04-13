package com.stayfit.server.infrastructure.openapi.dto.loan_basic;

import lombok.Data;

import java.util.List;

@Data
public class LoanProductResponse {
    private Result result;

    @Data
    public static class Result {
        private String prdt_div;         // "M"(주담대) 또는 "D"(전세)
        private Integer total_count;      // 검색된 총 상품 수
        private Integer max_page_no;      // 전체 페이지 수
        private Integer now_page_no;      // 현재 페이지 번호
        private String err_cd;            // 에러 코드 (000: 정상)
        private String err_msg;           // 에러 메시지

        private List<ProductItem> baseList;   // 상품 기본 정보 리스트
        private List<OptionItem> optionList;  // 금리/옵션 상세 정보 리스트
    }

    @Data
    public static class ProductItem {
        private String dcls_month;        // 공시 제출월 [YYYYMM]
        private String fin_co_no;         // 금융회사 코드
        private String kor_co_nm;         // 금융회사 명 (ex: 우리은행)
        private String fin_prdt_cd;       // 금융상품 코드 (매칭 키)
        private String fin_prdt_nm;       // 금융상품명
        private String join_way;          // 가입 방법
        private String loan_inci_expn;    // 대출 부대비용
        private String erly_rpay_fee;     // 중도상환 수수료
        private String dly_rate;          // 연체 이자율
        private String loan_lmt;          // 대출 한도 (ex: LTV 70%)
        private String dcls_strt_day;     // 공시 시작일 [YYYYMMDD]
        private String dcls_end_day;      // 공시 종료일 (종료 안 됐으면 null)
        private String fin_co_subm_day;   // 금융회사 제출일
    }

    @Data
    public static class OptionItem {
        private String fin_prdt_cd;       // 금융상품 코드 (BaseList와 매칭용)
        private String mrtg_type;         // 담보유형 코드
        private String mrtg_type_nm;      // 담보유형 명 (ex: 아파트)
        private String rpay_type;         // 대출상환유형 코드
        private String rpay_type_nm;      // 대출상환유형 명 (ex: 분할상환방식)
        private String lend_rate_type;    // 대출금리유형 코드
        private String lend_rate_type_nm; // 대출금리유형 명 (ex: 고정금리)
        private Double lend_rate_min;     // 최저 금리
        private Double lend_rate_max;     // 최고 금리
        private Double lend_rate_avg;     // 평균 금리
    }
}
