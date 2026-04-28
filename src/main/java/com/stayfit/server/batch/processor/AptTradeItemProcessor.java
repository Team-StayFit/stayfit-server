package com.stayfit.server.batch.processor;

import com.stayfit.server.domain.property.entity.Property;
import com.stayfit.server.domain.property.entity.PropertyTransaction;
import com.stayfit.server.domain.property.enums.TransactionType;
import com.stayfit.server.domain.property.repository.PropertyRepository;
import com.stayfit.server.domain.property.repository.PropertyTransactionRepository;
import com.stayfit.server.infrastructure.openapi.dto.apt_trade.AptTradeResponse;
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
public class AptTradeItemProcessor implements ItemProcessor<AptTradeResponse.Item, PropertyTransaction> {

    private final PropertyTransactionRepository transactionRepository;
    private final PropertyRepository propertyRepository;

    @Override
    public PropertyTransaction process(AptTradeResponse.Item item)  {

        // 취소된 거래는 저장하지 않는다
        if (item.isCancelled()) {
            return null;
        }

        // 도로명주소 조립 ex: 여의대방로62길 7
        String searchKeyword = item.getRoadNm().trim() + " " + Integer.parseInt(item.getRoadNmBonbun());

        List<Property> properties = propertyRepository.findByRoadAddressPart(searchKeyword);

        if (properties.isEmpty()) {
            log.warn(">>>> [매핑 실패] 단지 정보 없음: {} (검색어: {})", item.getAptNm(), searchKeyword);
            return null;
        }

        Property property;
        if (properties.size() > 1) {
            // 이름 유사도 매칭 (하계청구 vs 하계한신 구분용)
            property = properties.stream()
                    .filter(p -> item.getAptNm().contains(p.getName()) || p.getName().contains(item.getAptNm()))
                    .findFirst()
                    .orElseGet(() -> properties.stream()
                            .filter(p -> !p.getName().contains("임대")) // 임대 제외 시도
                            .findFirst()
                            .orElse(properties.get(0))); // 다 안 되면 첫 번째 데이터

            log.info(">>>> [중복 해결] {}건 중 선택 단지: {} (API 요청: {})",
                    properties.size(), property.getName(), item.getAptNm());
        } else property = properties.get(0);


        // unique key 설정(필드 조합: 타입_면적_금액_층_날짜_아파트번호)
        String uniqueKey = generateUniqueKey(item);

        log.info("Processing item: {}, UniqueKey: {}", item.getAptNm(), uniqueKey);

        // 이미 수집된 거래 내역인지 조회
        if (transactionRepository.existsByUniqueKey(uniqueKey)) {
            log.info(">>>> [필터링] 중복 데이터 존재: {} (Key: {})", item.getAptNm(), uniqueKey);
            return null;
        }

        // dto -> entity 변환
        PropertyTransaction transaction = PropertyTransaction.builder()
                .uniqueKey(uniqueKey)
                .exclusiveArea(item.getConvertedArea())
                .price(item.getConvertedPrice())
                .monthlyRent(0L)
                .floor(Integer.parseInt(item.getFloor().trim()))
                .dealDate(item.getConvertedDealDate())
                .type(TransactionType.TRADING)
                .aptSeq(item.getAptSeq())
                .build();

        property.addPropertyTransaction(transaction);

        return transaction;
    }

    private static String generateUniqueKey(AptTradeResponse.Item item) {
        return String.format("%s_%s_%s_%s_%s_%s",
                TransactionType.TRADING,
                item.getExcluUseAr(),
                item.getDealAmount().trim(),
                item.getFloor().trim(),
                item.getDealYear() + item.getDealMonth() + item.getDealDay(),
                item.getAptSeq()
        );
    }
}
