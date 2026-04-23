package com.stayfit.server.domain.property.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InfraCategory {

    SUBWAY("SW8", "지하철역"),
    HOSPITAL("HP8", "병원"),
    SCHOOL("SC4", "학교"),
    MART("MT1", "대형마트");

    private final String kakaoCode; // 카카오 API 호출 시 사용할 코드
    private final String description;
}
