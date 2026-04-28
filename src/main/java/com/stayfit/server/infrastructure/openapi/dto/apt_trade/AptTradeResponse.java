package com.stayfit.server.infrastructure.openapi.dto.apt_trade;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class AptTradeResponse {

    private ResponseData response;

    @Data
    public static class ResponseData {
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
        private Integer numOfRows;
        private Integer pageNo;
        private Integer totalCount;
    }

    @Data
    public static class Items {
        private List<Item> item;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Item {

        @JsonProperty("aptDong")
        private String aptDong;          // 아파트 동

        @JsonProperty("aptNm")
        private String aptNm;            // 아파트 이름

        @JsonProperty("aptSeq")
        private String aptSeq;           // 아파트 고유번호

        @JsonProperty("bonbun")
        private String bonbun;           // 지번 본번

        @JsonProperty("bubun")
        private String bubun;            // 지번 부번

        @JsonProperty("buildYear")
        private String buildYear;        // 건축년도

        @JsonProperty("buyerGbn")
        private String buyerGbn;         // 매수자 구분

        @JsonProperty("cdealDay")
        private String cdealDay;         // 해제사유발생일

        @JsonProperty("cdealType")
        private String cdealType;        // 해제여부

        @JsonProperty("dealAmount")
        private String dealAmount;       // 거래금액(매매가)

        @JsonProperty("dealDay")
        private String dealDay;          // 일

        @JsonProperty("dealMonth")
        private String dealMonth;        // 월

        @JsonProperty("dealYear")
        private String dealYear;         // 년

        @JsonProperty("dealingGbn")
        private String dealingGbn;       // 중개구분

        @JsonProperty("estateAgentSggNm")
        private String estateAgentSggNm; // 중개사 소재지

        @JsonProperty("excluUseAr")
        private String excluUseAr;       // 전용면적

        @JsonProperty("floor")
        private String floor;            // 층

        @JsonProperty("jibun")
        private String jibun;            // 지번

        @JsonProperty("landCd")
        private String landCd;           // 대지권구분

        @JsonProperty("landLeaseholdGbn")
        private String landLeaseholdGbn; // 토지임대부아파트여부

        @JsonProperty("rgstDate")
        private String rgstDate;         // 등기일자

        @JsonProperty("roadNm")
        private String roadNm;           // 도로명

        @JsonProperty("roadNmBonbun")
        private String roadNmBonbun;     // 도로명 본번

        @JsonProperty("roadNmBubun")
        private String roadNmBubun;      // 도로명 부번

        @JsonProperty("roadNmCd")
        private String roadNmCd;         // 도로명코드

        @JsonProperty("roadNmSeq")
        private String roadNmSeq;        // 도로명일련번호

        @JsonProperty("roadNmSggCd")
        private String roadNmSggCd;      // 도로명시군구코드

        @JsonProperty("roadNmbCd")
        private String roadNmbCd;        // 도로명지상지하코드

        @JsonProperty("sggCd")
        private String sggCd;            // 시군구코드

        @JsonProperty("slerGbn")
        private String slerGbn;          // 매도자 구분

        @JsonProperty("umdCd")
        private String umdCd;            // 법정동읍면동코드

        @JsonProperty("umdNm")
        private String umdNm;            // 법정동명

        /* --- 데이터 변환 헬퍼 메서드 --- */

        public Long getConvertedPrice() {
            if (dealAmount == null || dealAmount.isEmpty()) return 0L;
            return Long.parseLong(dealAmount.replace(",", "").trim());
        }

        public Double getConvertedArea() {
            return excluUseAr != null ? Double.parseDouble(excluUseAr) : 0.0;
        }

        public LocalDate getConvertedDealDate() {
            return LocalDate.of(
                    Integer.parseInt(dealYear.trim()),
                    Integer.parseInt(dealMonth.trim()),
                    Integer.parseInt(dealDay.trim())
            );
        }

        public boolean isCancelled() {
            return cdealDay != null && !cdealDay.trim().isEmpty();
        }
    }
}
