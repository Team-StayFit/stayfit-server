package com.stayfit.server.domain.property.service;

import com.stayfit.server.domain.property.entity.AddressCode;
import com.stayfit.server.domain.property.entity.Property;
import com.stayfit.server.domain.property.enums.PropertyType;
import com.stayfit.server.domain.property.repository.AddressCodeRepository;
import com.stayfit.server.domain.property.repository.PropertyRepository;
import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import com.stayfit.server.infrastructure.openapi.client.AptListClient;
import com.stayfit.server.infrastructure.openapi.dto.apt_list.AptListResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyListService {

    private final AddressCodeRepository addressCodeRepository;
    private final AptListClient aptListClient;
    private final PropertyRepository propertyRepository;

    public void syncAllPropertyLists() {
        List<AddressCode> allAddressCodes = addressCodeRepository.findAll();

        log.info("총 {}개의 법정동에 대해 수집을 시작합니다.", allAddressCodes.size());

        for (AddressCode address : allAddressCodes) {
            try {
                syncPropertyListByBjd(address.getId());

                Thread.sleep(100);
            } catch (Exception e) {
                log.error("법정동 코드[{}] 수집 중 에러 발생: {}", address.getId(), e.getMessage());
                continue;
            }

            log.info("수집 프로세스 진행 완료");
        }
    }

    @Transactional
    public void syncPropertyListByBjd(String bjdCode) {
        AddressCode addressCode = addressCodeRepository.findById(bjdCode)
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        AptListResponse response = aptListClient.fetchAptList(bjdCode);

        if (response == null || response.getResponse().getBody() == null || response.getResponse().getBody().getItems() == null) {
            log.warn("법정동 코드 [{}]에 해당하는 데이터가 없습니다.", bjdCode);
            return;
        }

        List<AptListResponse.AptItem> items = response.getResponse().getBody().getItems();

        for (AptListResponse.AptItem item : items) {
            if (!propertyRepository.existsByCode(item.getKaptCode())) {

                Property property = Property.builder()
                        .propertyType(PropertyType.APT)
                        .name(item.getKaptName())
                        .code(item.getKaptCode())
                        .build();

                property.setAddressCode(addressCode);

                propertyRepository.save(property);
                log.info("새로운 아파트 등록 완료: {} (주소: {})", item.getKaptName(), addressCode.getSidoName());
            }
        }
    }
}
