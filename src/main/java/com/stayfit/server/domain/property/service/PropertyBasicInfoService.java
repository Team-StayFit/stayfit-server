package com.stayfit.server.domain.property.service;

import com.stayfit.server.domain.property.entity.Property;
import com.stayfit.server.domain.property.entity.PropertyDetail;
import com.stayfit.server.domain.property.repository.PropertyRepository;
import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import com.stayfit.server.infrastructure.openapi.client.AptBasicClient;
import com.stayfit.server.infrastructure.openapi.dto.apt_basic.AptBasicResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyBasicInfoService {

    private final AptBasicClient aptBasicClient;
    private final PropertyRepository propertyRepository;

    @Transactional
    public void syncAllPropertyBasicInfo() {
        List<Property> allProperties = propertyRepository.findAll();

        log.info("총 {}개의 아파트에 대해 수집을 시작합니다.", allProperties.size());

        for (Property property : allProperties) {
            try {
                String code = property.getCode();
                syncPropertyBasicInfo(code);

                Thread.sleep(10);
            } catch (Exception e) {
                log.error("[{}], [{}] 아파트에서 수집 중 에러 발생: {}", property.getName(), property.getCode(), e.getMessage());
            }

            log.info("수집 프로세스 진행 완료");
        }
    }

    @Transactional
    public void syncPropertyBasicInfo(String kaptCode) {
        Property property = propertyRepository.findByCode(kaptCode)
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        AptBasicResponse response = aptBasicClient.fetchAptBasicInfo(kaptCode);

        if (response == null || response.getResponse().getBody() == null || response.getResponse().getBody().getItem() == null) {
            log.warn("아파트 코드 [{}]에 해당하는 데이터가 없습니다.", kaptCode);
            return;
        }

        AptBasicResponse.AptBasicItem item = response.getResponse().getBody().getItem();

        // 도로명 주소 수집
        if (item.getDoroJuso() != null && !item.getDoroJuso().isEmpty()) {
            property.updateRoadAddress(item.getDoroJuso());
        }

        if (property.getPropertyDetail() == null) {
            PropertyDetail detail = PropertyDetail.builder()
                    .totalHouseHolds(item.getKaptdaCnt())
                    .constructor(item.getKaptBcompany())
                    .buildDate(parseLocalDate(item.getKaptUsedate()))
                    .area60Count(item.getKaptMparea60())
                    .area85Count(item.getKaptMparea85())
                    .area135Count(item.getKaptMparea135())
                    .areaOver135Count(item.getKaptMparea136())
                    .build();

            property.setPropertyDetail(detail);

            log.info("아파트 [{}] 기본 정보 및 평형 데이터 적재 완료", property.getName());
        } else {
            log.info("아파트 [{}]는 이미 상세 정보가 존재하여 주소만 업데이트했습니다.", property.getName());
        }

    }

    private LocalDate parseLocalDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try {
            return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyyMMdd"));
        } catch (Exception e) {
            log.warn("날짜 파싱 실패: {}", dateStr);
            return null;
        }
    }
}
