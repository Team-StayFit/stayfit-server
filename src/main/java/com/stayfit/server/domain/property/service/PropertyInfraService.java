package com.stayfit.server.domain.property.service;

import com.stayfit.server.domain.property.entity.Property;
import com.stayfit.server.domain.property.entity.PropertyInfrastructure;
import com.stayfit.server.domain.property.enums.InfraCategory;
import com.stayfit.server.domain.property.repository.PropertyInfrastructureRepository;
import com.stayfit.server.domain.property.repository.PropertyRepository;
import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import com.stayfit.server.infrastructure.openapi.client.AptInfraClient;
import com.stayfit.server.infrastructure.openapi.dto.atp_infra.AptInfraResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyInfraService {

    private final AptInfraClient aptInfraClient;
    private final PropertyInfrastructureRepository propertyInfrastructureRepository;
    private final PropertyRepository propertyRepository;

    @Transactional
    public void syncAllPropertyInfra() {
        List<Property> targetProperties= propertyRepository.findAllByLatitudeIsNotNullAndLongitudeIsNotNull();

        log.info("총 {}개의 아파트에 대한 인프라 수집 시작", targetProperties.size());

        for (Property property : targetProperties) {
            try {
                syncPropertyInfra(property.getCode());
                Thread.sleep(10);
            } catch (Exception e) {
                log.error("[{}] 인프라 수집 중 에러 발생: {}", property.getName(), e.getMessage());
            }
        }
        
        log.info("모든 인프라 정보 수집 완료");
    }

    @Transactional
    public void syncPropertyInfra(String kaptCode) {
        Property property = propertyRepository.findByCode(kaptCode)
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        // 기존에 저장된 인프라 정보 삭제(데이터 최신화)
        propertyInfrastructureRepository.deleteAllByProperty(property);
        property.getPropertyInfrastructures().clear();

        if (property.getLongitude() == null || property.getLatitude() == null) {
            log.warn("[{}] 아파트의 위도, 경도 정보가 없습니다.", property.getName());
            return;
        }

        String x = String.valueOf(property.getLongitude());
        String y = String.valueOf(property.getLatitude());

        for (InfraCategory category : InfraCategory.values()) {

            // 병원은 데이터가 많아 종합병원이 밀릴 수 있으므로 3페이지(45개)까지 확인
            // 그 외(지하철, 학교, 마트)는 보통 1페이지만으로 충분
            int maxPage = (category == InfraCategory.HOSPITAL) ? 3 : 1;

            for (int page = 1; page <= maxPage; page++) {
                AptInfraResponse response = aptInfraClient.fetchInfra(category.getKakaoCode(), x, y, 1000, page);

                if (response != null && response.getDocuments() != null) {
                    for (AptInfraResponse.Document doc : response.getDocuments()) {

                        // 병원 필터링 로직
                        if (category == InfraCategory.HOSPITAL) {
                            String categoryName = doc.getCategoryName();

                            // 종합병원/대학병원 키워드가 없으면 저장하지 않음
                            if (!(categoryName.contains("종합병원") || categoryName.contains("대학병원"))) {
                                continue;
                            }
                            log.info("큰 병원 발견 -> 이름: {}, 카테고리: {}", doc.getPlaceName(), categoryName);
                        }

                        PropertyInfrastructure infra = PropertyInfrastructure.builder()
                                .placeName(doc.getPlaceName())
                                .distance(Integer.parseInt(doc.getDistance()))
                                .category(category)
                                .build();

                        property.addPropertyInfrastructure(infra);
                    }
                    if (response.getMeta().getIsEnd()) {
                        break;
                    }
                } else {
                    break;
                }
            }
        }

        log.info("[{}] 아파트 인프라 4종 동기화 완료", property.getName());
    }
}
