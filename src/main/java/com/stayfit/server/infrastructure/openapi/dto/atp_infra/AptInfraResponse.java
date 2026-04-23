package com.stayfit.server.infrastructure.openapi.dto.atp_infra;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class AptInfraResponse {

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

        @JsonProperty("same_name")
        private SameName sameName;
    }

    @Data
    public static class SameName {
        private List<String> region;
        private String keyword;
        @JsonProperty("selected_region")
        private String selectedRegion;
    }

    @Data
    public static class Document {
        private String id;

        @JsonProperty("place_name")
        private String placeName;

        @JsonProperty("category_name")
        private String categoryName;

        @JsonProperty("category_group_code")
        private String categoryGroupCode;

        @JsonProperty("category_group_name")
        private String categoryGroupName;

        private String phone;

        @JsonProperty("address_name")
        private String addressName;

        @JsonProperty("road_address_name")
        private String roadAddressName;

        private String x; // 경도
        private String y; // 위도

        @JsonProperty("place_url")
        private String placeUrl;

        private String distance; // 중심 좌표로부터의 거리(m)
    }
}
