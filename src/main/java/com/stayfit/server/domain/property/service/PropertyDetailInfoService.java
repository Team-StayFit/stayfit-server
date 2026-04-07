package com.stayfit.server.domain.property.service;

import com.stayfit.server.domain.property.entity.Property;
import com.stayfit.server.domain.property.entity.PropertyDetail;
import com.stayfit.server.domain.property.repository.PropertyRepository;
import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import com.stayfit.server.infrastructure.openapi.client.AptDetailClient;
import com.stayfit.server.infrastructure.openapi.dto.apt_detail.AptDetailResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyDetailInfoService {

    private final AptDetailClient aptDetailClient;
    private final PropertyRepository propertyRepository;

    @Transactional
    public void syncAllPropertyDetailInfo() {
        List<Property> allProperties = propertyRepository.findAll();

        log.info("총 {}개의 아파트에 대해 상세 정보 수집을 시작합니다.", allProperties.size());

        for (Property property : allProperties) {
            try {
                String code = property.getCode();
                syncPropertyDetailInfo(code);

                Thread.sleep(25);
            } catch (Exception e) {
                log.error("[{}], [{}] 아파트에서 수집 중 에러 발생: {}", property.getName(), property.getCode(), e.getMessage());
            }

            log.info("수집 프로세스 진행 완료");
        }
    }

    @Transactional
    public void syncPropertyDetailInfo(String kaptCode) {
        Property property = propertyRepository.findByCode(kaptCode)
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        PropertyDetail detail = property.getPropertyDetail();
        if (detail == null) {
            log.warn("기본 정보가 없는 아파트는 상세 정보를 업데이트할 수 없습니다. {}", property.getName());
            return;
        }

        AptDetailResponse response = aptDetailClient.fetchAptDetailInfo(kaptCode);
        AptDetailResponse.AptDetailItem item = response.getResponse().getBody().getItem();

        detail.updateExtraDetails(item);

        log.info("아파트 [{}] 부대시설 및 상세 정보 업데이트 완료", property.getName());
    }
}
