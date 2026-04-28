package com.stayfit.server.batch.reader;

import com.stayfit.server.infrastructure.openapi.client.AptTradeClient;
import com.stayfit.server.infrastructure.openapi.dto.apt_trade.AptTradeResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@StepScope
@RequiredArgsConstructor
public class AptTradeApiItemReader implements ItemReader<AptTradeResponse.Item> {

    private final AptTradeClient aptTradeClient;

    @Value("#{stepExecutionContext['sggCd']}")
    private String sggCd;

    @Value("#{jobParameters['dealYMD']}")
    private String yearMonth;

    private int pageNo = 1;
    private List<AptTradeResponse.Item> cache = new ArrayList<>();
    private boolean isEnd = false;

    @Override
    public AptTradeResponse.Item read() {
        log.info(">>>> Reader.read() 실행됨! (Cache Size: {})", cache.size());
        // 1. 캐시가 비어있고 아직 데이터가 더 있다면 API 호출
        if (cache.isEmpty() && !isEnd) {
            fetchFromApi();
        }

        if (cache.isEmpty()) {
            return null;
        }

        return cache.removeFirst();
    }

    private void fetchFromApi() {
        log.info("국토부 API 호출: 지역={}, 날짜={}, 페이지={}", sggCd, yearMonth, pageNo);

        AptTradeResponse response = aptTradeClient.fetchAptTrade(sggCd, yearMonth, pageNo);

        // API 응답 자체가 없거나 구조가 깨진 경우 종료 처리
        if (response == null || response.getResponse() == null ||
                response.getResponse().getBody() == null ||
                response.getResponse().getBody().getItems() == null) {
            log.info("더 이상 가져올 데이터가 없습니다. (응답 없음)");
            isEnd = true;
            return;
        }

        List<AptTradeResponse.Item> items = response.getResponse().getBody().getItems().getItem();

        // 가져온 아이템 리스트가 비어있는 경우 종료 처리
        if (items == null || items.isEmpty()) {
            log.info(">>>> [{} 지역] 마지막 페이지 도달", sggCd);
            isEnd = true;
        } else {
            // 캐시에 담고 다음 페이지 번호 증가
            cache.addAll(items);
            pageNo++;
            log.info(">>>> [{} 지역] {} 건 캐시 추가 (Next Page: {})", sggCd, items.size(), pageNo);
        }
    }
}
