package com.stayfit.server.infrastructure.openapi.dto.apt_list;

import lombok.Data;

import java.util.List;

@Data
public class AptListResponse {
    private Response response;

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
        private List<AptItem> items;
        private String numOfRows;
        private String pageNo;
        private String totalCount;
    }

    @Data
    public static class AptItem {
        private String kaptCode;
        private String kaptName;
        private String as1; // 시도
        private String as2; // 시군구
        private String as3; // 읍면동
        private String as4; // 리
        private String bjdCode; // 법정동 코드
    }
}
