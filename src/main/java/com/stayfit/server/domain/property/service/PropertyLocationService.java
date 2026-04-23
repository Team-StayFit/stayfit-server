package com.stayfit.server.domain.property.service;

import com.stayfit.server.domain.property.entity.Property;
import com.stayfit.server.domain.property.repository.PropertyRepository;
import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import com.stayfit.server.infrastructure.openapi.client.AptLocationClient;
import com.stayfit.server.infrastructure.openapi.dto.apt_location.AptLocationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyLocationService {

    private final AptLocationClient aptLocationClient;
    private final PropertyRepository propertyRepository;

    @Transactional
    public void syncAllPropertyLocations() {
        List<Property> targetProperties = propertyRepository.findAllByRoadAddressIsNotNullAndLatitudeIsNull();

        log.info("총 {}개의 아파트에 대한 좌표 수집 시작", targetProperties.size());

        for (Property property : targetProperties) {
            try {
                String code = property.getCode();
                syncPropertyLocations(code);
                Thread.sleep(10);
            } catch (Exception e) {
                log.error("[{}] 좌표 수집 중 에러 발생: {}", property.getName(), e.getMessage());            }
        }

        log.info("모든 좌표 수집 완료");
    }

    @Transactional
    public void syncPropertyLocations (String kaptCode) {
        Property property = propertyRepository.findByCode(kaptCode)
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        String address = property.getRoadAddress();

        if (address == null || address.isEmpty()) {
            log.warn("[{}] 아파트의 도로명 주소가 없어 좌표를 조회할 수 없습니다.", property.getName());
            return;
        }

        AptLocationResponse response = aptLocationClient.fetchLocation(address);

        if (response != null && response.getDocuments() != null && !response.getDocuments().isEmpty()) {
            AptLocationResponse.Document doc = response.getDocuments().getFirst();

            double longitude = Double.parseDouble(doc.getX());
            double latitude = Double.parseDouble(doc.getY());

            property.updateLocation(latitude, longitude);

            log.info("아파트 [{}] 좌표 업데이트 완료: {}, {}", property.getName(), latitude, longitude);
        } else {
            log.warn("아파트 [{}]에 해당하는 좌표를 찾을 수 없습니다. (주소: {})", property.getName(), address);
        }
    }

}
