package com.stayfit.server.batch.processor;

import com.stayfit.server.domain.property.entity.Property;
import com.stayfit.server.domain.property.entity.PropertyTransaction;
import com.stayfit.server.domain.property.enums.TransactionType;
import com.stayfit.server.domain.property.repository.PropertyRepository;
import com.stayfit.server.domain.property.repository.PropertyTransactionRepository;
import com.stayfit.server.infrastructure.openapi.dto.apt_rent.AptRentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@StepScope
@RequiredArgsConstructor
public class AptRentItemProcessor implements ItemProcessor<AptRentResponse.Item, PropertyTransaction> {

    private final PropertyTransactionRepository transactionRepository;
    private final PropertyRepository propertyRepository;


    @Override
    public PropertyTransaction process(AptRentResponse.Item item) {

        String searchKeyword = item.getRoadnm().trim();

        List<Property> properties = propertyRepository.findByRoadAddressPart(searchKeyword);

        if (properties.isEmpty()) {
            log.warn(">>>> [매핑 실패] 단지 정보 없음: {} (검색어: {})", item.getAptNm(), searchKeyword);
            return null;
        }

        Property property;
        if (properties.size() > 1) {
            property = properties.stream()
                    .filter(p -> item.getAptNm().contains(p.getName()) || p.getName().contains(item.getAptNm()))
                    .findFirst()
                    .orElseGet(() -> properties.stream()
                            .filter(p -> !p.getName().contains("임대"))
                            .findFirst()
                            .orElse(properties.get(0)));

            log.info(">>>> [중복 해결] {}건 중 선택 단지: {} (API: {})",
                    properties.size(), property.getName(), item.getAptNm());
        } else {
            property = properties.get(0);
        }

        // 2. 거래 타입 결정 (월세가 0이면 전세, 아니면 월세)
        TransactionType type = (item.getConvertedMonthlyRent() == 0) ? TransactionType.LEASE : TransactionType.RENT;


        // 3. Unique Key 설정 (필드 조합: 타입_면적_보증금_월세_층_날짜_아파트번호)
        String uniqueKey = generateUniqueKey(item, type);

        if (transactionRepository.existsByUniqueKey(uniqueKey)) {
            log.info(">>>> [필터링] 중복 데이터 존재: {} (Key: {})", item.getAptNm(), uniqueKey);
            return null;
        }


        // 4. Entity 변환
        PropertyTransaction transaction = PropertyTransaction.builder()
                .uniqueKey(uniqueKey)
                .exclusiveArea(item.getConvertedArea())
                .price(item.getConvertedDeposit())     // 전월세에선 deposit이 price 자리에 들어감
                .monthlyRent(item.getConvertedMonthlyRent())
                .floor(Integer.parseInt(item.getFloor().trim()))
                .dealDate(item.getConvertedDealDate())
                .type(type)
                .aptSeq(item.getAptSeq())
                .build();

        property.addPropertyTransaction(transaction);

        return transaction;
    }

    private String generateUniqueKey(AptRentResponse.Item item, TransactionType type) {
        // 보증금과 월세를 모두 포함해야 전세/월세 중복을 피할 수 있음
        return String.format("%s_%s_%s_%s_%s_%s_%s",
                type.name(), // 매매와 구분하기 위한 접두어
                item.getExcluUseAr().trim(),
                item.getDeposit().trim().replace(",", ""),
                item.getMonthlyRent().trim().replace(",", ""),
                item.getFloor().trim(),
                item.getDealYear() + item.getDealMonth() + item.getDealDay(),
                item.getAptSeq().trim()
        );

    }
}
