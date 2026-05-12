package com.stayfit.server.domain.property.service;

import com.stayfit.server.domain.property.dto.PropertyReqDTO;
import com.stayfit.server.domain.property.dto.PropertyResponseDTO;
import com.stayfit.server.domain.property.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;

    @Transactional(readOnly = true)
    public PropertyResponseDTO.PropertySearchResultList searchProperties(PropertyReqDTO.PropertySearchCondition condition) {
        List<PropertyResponseDTO.PropertyInfo> properties = propertyRepository.searchProperties(condition);

        return PropertyResponseDTO.PropertySearchResultList.builder()
                .totalCount(properties.size())
                .properties(properties)
                .build();
    }
}
