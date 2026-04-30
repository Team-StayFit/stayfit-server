package com.stayfit.server.infrastructure.openapi.dto.apt_rent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class AptRentResponse {
    private Response response; // 최상위 response 객체 추가

    @Data
    public static class Response {
        private Header header;
        private Body body;
    }

    @Data
    public static class Header {
        private String resultCode;
        private String resultMsg;
    }

    @Data
    public static class Body {
        private Items items;
        private int numOfRows;
        private int pageNo;
        private int totalCount;
    }

    @Data
    public static class Items {
        private List<Item> item; // 객체가 아닌 리스트 구조
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Item {
        /* [지역 및 단지 정보] */
        private String sggCd;        // 시군구코드
        private String umdNm;        // 법정동
        private String aptNm;        // 아파트명
        private String jibun;        // 지번
        private String buildYear;    // 건축년도
        private String floor;        // 층
        private String excluUseAr;   // 전용면적
        private String aptSeq;       // 아파트 일련번호

        /* [거래 정보] */
        private String dealYear;     // 계약년
        private String dealMonth;    // 계약월
        private String dealDay;      // 계약일
        private String deposit;      // 보증금
        private String monthlyRent;  // 월세

        /* [계약 상세 정보] */
        private String contractTerm; // 계약기간
        private String contractType; // 계약구분
        private String useRRRight;   // 갱신요구권 사용여부
        private String preDeposit;   // 종전 보증금
        private String preMonthlyRent; // 종전 월세

        /* [도로명 정보] */
        private String roadnm;       // 도로명 (예: 서달로 90)
        private String roadnmcd;     // 도로명코드
        private String roadnmsggcd;  // 도로명시군구코드
        private String roadnmbonbun; // 도로명본번
        private String roadnmbubun;  // 도로명부번

        /* --- 데이터 변환 헬퍼 메서드 --- */

        public Long getConvertedDeposit() {
            if (deposit != null || deposit.trim().isEmpty()) return 0L;
            return Long.parseLong(deposit.replace(",","").trim());
        }

        public Long getConvertedMonthlyRent() {
            if (monthlyRent == null || monthlyRent.trim().isEmpty()) return 0L;
            return Long.parseLong(monthlyRent.replace(",", "").trim());
        }

        public Double getConvertedArea() {
            if (excluUseAr == null || excluUseAr.trim().isEmpty()) return 0.0;
            return Double.parseDouble(excluUseAr.trim());
        }

        public LocalDate getConvertedDealDate() {
            return LocalDate.of(
                    Integer.parseInt(dealYear.trim()),
                    Integer.parseInt(dealMonth.trim()),
                    Integer.parseInt(dealDay.trim())
            );
        }

        public boolean isJeonse() {
            return getConvertedMonthlyRent() == 0L;
        }
    }
}
