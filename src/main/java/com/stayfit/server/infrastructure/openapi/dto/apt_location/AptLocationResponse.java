package com.stayfit.server.infrastructure.openapi.dto.apt_location;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class AptLocationResponse {

    private Meta meta;
    private List<Document> documents;

    @Data
    public static class Meta {
        @JsonProperty("total_count")
        private Integer totalCount;

        @JsonProperty("pageable_count")
        private Integer pageableCount;

        @JsonProperty("is_end")
        private Boolean isEnd;
    }

    @Data
    public static class Document {
        @JsonProperty("address_name")
        private String addressName;

        @JsonProperty("address_type")
        private String addressType;

        // 핵심: 경도(Longitude)
        private String x;

        // 핵심: 위도(Latitude)
        private String y;

        private Address address;

        @JsonProperty("road_address")
        private RoadAddress roadAddress;
    }

    @Data
    public static class Address {
        @JsonProperty("address_name")
        private String addressName;
        @JsonProperty("b_code")
        private String bCode; // 법정 코드
        private String x;
        private String y;
    }

    @Data
    public static class RoadAddress {
        @JsonProperty("address_name")
        private String addressName;
        @JsonProperty("building_name")
        private String buildingName;
        @JsonProperty("zone_no")
        private String zoneNo; // 우편번호
        private String x;
        private String y;
    }
}
