package com.stayfit.server.domain.property.dto;

import com.stayfit.server.domain.property.enums.InfraCategory;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

import java.util.List;

public class PropertyResponseDTO {

    @Builder
    public record ResultList(
            Integer totalCount,
            List<PropertyInfo> properties
    ) {}

    @Builder
    public record PropertyInfo(
            Long propertyId,
            String name,
            String roadAddress,
            String transactionType,
            Long price,
            Long monthlyRent,
            Double exclusiveArea,
            String constructor,
            Double parkingRatio,
            // Map 대신 객체 리스트 형태로 인프라 정보를 담습니다.
            List<InfraDetail> infrastructures
    ) {}

    @Builder
    public record InfraDetail(
            InfraCategory category,
            String placeName,
            Integer distance
    ) {}
}
