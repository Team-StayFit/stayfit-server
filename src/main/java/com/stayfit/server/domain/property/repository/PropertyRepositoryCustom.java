package com.stayfit.server.domain.property.repository;

import com.stayfit.server.domain.property.dto.PropertyReqDTO;
import com.stayfit.server.domain.property.dto.PropertyResponseDTO;

import java.util.List;

public interface PropertyRepositoryCustom {
    List<PropertyResponseDTO.PropertyInfo> searchProperties(PropertyReqDTO.PropertySearchCondition condition);

    // 랭킹 조회용 메서드
    List<PropertyResponseDTO.PropertyInfo> searchPropertiesByIds(List<Long> ids);
}
