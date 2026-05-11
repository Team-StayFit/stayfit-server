package com.stayfit.server.domain.property.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.stayfit.server.domain.property.enums.InfraCategory;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class PropertyReqDTO {

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record PropertySearchCondition(
            @NotBlank(message = "시/군/구 이름은 필수입니다.")
            String sggName,
            String umdName,
            String transactionType, // "TRADING", "LEASE", "RENT"
            Long maxPrice,
            Long maxMonthlyRent,
            String constructor,
            Double minParkingRatio,
            Double exclusiveArea,
            List<InfraCategory> infraCategories // SUBWAY, HOSPITAL, SCHOOL, MART
    ) {}
}
