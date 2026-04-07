package com.stayfit.server.infrastructure.openapi.dto.apt_detail;

import lombok.*;

@Data
public class AptDetailResponse {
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
        private AptDetailItem item;
    }

    @Data
    public static class AptDetailItem {

        // --- 단지 기본 정보 ---
        private String kaptCode;            // 단지코드
        private String kaptName;            // 단지명

        // --- 관리/경비/청소 시설 ---
        private String codeMgr;             // 일반관리방식
        private Integer kaptMgrCnt;         // 일반관리인원
        private String kaptCcompany;        // 일반관리 계약업체
        private String codeSec;             // 경비관리방식
        private Integer kaptdScnt;          // 경비관리인원
        private String kaptdSecCom;         // 경비관리 계약업체
        private String codeClean;           // 청소관리방식
        private Integer kaptdClcnt;         // 청소관리인원

        // --- 생활 처리 및 소독 ---
        private String codeGarbage;         // 음식물처리방법
        private String codeDisinf;          // 소독관리방식
        private Integer kaptdDcnt;          // 소독관리 연간소독횟수
        private String disposalType;        // 소독방법

        // --- 건물 구조 및 에너지 ---
        private String codeStr;             // 건물구조 (ex: 철근콘크리트)
        private Integer kaptdEcapa;         // 수전용량
        private String codeEcon;            // 세대전기계약방식
        private String codeEmgr;            // 전기안전관리자법정선임여부
        private String codeFalarm;          // 화재수신반방식
        private String codeWsupply;         // 급수방식

        // --- 승강기 및 주차  ---
        private String codeElev;            // 승강기관리형태
        private Integer kaptdEcnt;          // 승강기대수
        private Integer kaptdPcnt;          // 주차대수 (지상)
        private Integer kaptdPcntu;         // 주차대수 (지하)
        private String codeNet;             // 주차관제·홈네트워크 여부
        private Integer kaptdCccnt;         // CCTV대수

        // --- 교통 및 주변 인프라 (참고용) ---
        private String welfareFacility;     // 부대·복리시설
        private String kaptdWtimebus;       // 버스정류장 거리
        private String subwayLine;          // 지하철호선
        private String subwayStation;       // 지하철역명
        private String kaptdWtimesub;       // 지하철역 거리
        private String convenientFacility;  // 편의시설
        private String educationFacility;   // 교육시설

        // --- 전기차 충전 및 기타 ---
        private Integer groundElChargerCnt;      // 지상 전기차 충전기 수
        private Integer undergroundElChargerCnt; // 지하 전기차 충전기 수
        private String useYn;                    // 사용 여부
    }
}
