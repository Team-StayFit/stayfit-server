package com.stayfit.server.infrastructure.openapi.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import com.stayfit.server.infrastructure.openapi.dto.apt_trade.AptTradeResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
@Slf4j
public class AptTradeClient {

    private final RestTemplate restTemplate;

    @Value("${openapi.service-key}")
    private String serviceKey;

    public AptTradeResponse fetchAptTrade(String lawdCd, String dealYMD, int pageNo) {
        UriComponents builder = UriComponentsBuilder.fromUriString("https://apis.data.go.kr/1613000/RTMSDataSvcAptTradeDev/getRTMSDataSvcAptTradeDev")
                .queryParam("LAWD_CD", lawdCd)
                .queryParam("DEAL_YMD", dealYMD)
                .queryParam("pageNo", pageNo)
                .queryParam("numOfRows", 100)
                .queryParam("_type", "json")
                .build();

        // UriComponentsBuilder의 자동 인코딩 방지
        String url = builder.toUriString() + "&serviceKey=" + serviceKey;

        try {
            String rawResponse = restTemplate.getForObject(url, String.class);

            // "items":"" 를 "items":null 로 강제 치환
            if (rawResponse != null) {
                rawResponse = rawResponse.replace("\"items\":\"\"", "\"items\":null");
            }

            return new ObjectMapper().readValue(rawResponse, AptTradeResponse.class);
        } catch (Exception e) {
            log.error("API 호출 중 예외 발생 {}", e.getMessage());
            throw new GeneralException(GeneralErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
}
