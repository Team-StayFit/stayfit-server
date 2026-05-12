package com.stayfit.server.domain.property.repository;

import com.stayfit.server.domain.property.dto.PropertyReqDTO;
import com.stayfit.server.domain.property.dto.PropertyResponseDTO;

import java.util.List;

public interface PropertyRepositoryCustom {
    List<PropertyResponseDTO.PropertyInfo> searchProperties(PropertyReqDTO.PropertySearchCondition condition);
}
