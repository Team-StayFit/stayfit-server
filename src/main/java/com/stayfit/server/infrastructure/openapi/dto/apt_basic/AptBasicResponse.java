package com.stayfit.server.infrastructure.openapi.dto.apt_basic;

import lombok.Data;

import java.util.List;


// 여기서 필요한 정보는 가구수, 시행사. 사용승인일, 전용면적별 세대현황

@Data
public class AptBasicResponse {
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
    public static class Body{
        private AptBasicItem item;
    }

    @Data
    public static class AptBasicItem {
        private String zipcode;       // 우편번호
        private String kaptCode;      // 단지코드
        private String kaptName;      // 단지명
        private String kaptAddr;      // 주소
        private String codeSaleNm;    // 분양형태
        private String codeHeatNm;    // 난방방식
        private Double kaptTarea;     // 건축물연면적
        private Integer kaptDongCnt;  // 동수
        private Integer kaptdaCnt;     // 세대수
        private String kaptBcompany;  // 시공사
        private String kaptAcompany;  // 시행사
        private String kaptTel;       // 관리사무소 연락처
        private String kaptFax;       // 관리사무소 팩스
        private String kaptUrl;       // 홈페이지주소
        private String codeAptNm;     // 단지분류
        private String doroJuso;      // 도로명주소
        private Integer hoCnt;        // 호수
        private String codeMgrNm;     // 관리방식
        private String codeHallNm;    // 복도유형
        private String kaptUsedate;   // 사용승인일
        private Double kaptMarea;     // 관리비부과면적
        private Integer kaptMparea60;  // 전용면적별 세대수(60이하)
        private Integer kaptMparea85;  // 전용면적별 세대수(60~85)
        private Integer kaptMparea135; // 전용면적별 세대수(85~135)
        private Integer kaptMparea136; // 전용면적별 세대수(135초과)
        private Double privArea;      // 전용면적 합계
        private String bjdCode;       // 법정동코드
        private Integer kaptTopFloor; // 최고층수
        private Integer ktownFlrNo;   // 지상층수
        private Integer kaptBaseFloor;// 지하층수
        private Integer kaptdEcntp;   // 승강기대수
    }

}
