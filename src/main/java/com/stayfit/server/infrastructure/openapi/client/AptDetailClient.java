package com.stayfit.server.infrastructure.openapi.client;

import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import com.stayfit.server.infrastructure.openapi.dto.apt_detail.AptDetailResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
@Slf4j
public class AptDetailClient {

    private final RestTemplate restTemplate;

    @Value("${openapi.service-key}")
    private String serviceKey;

    public AptDetailResponse fetchAptDetailInfo(String kaptCode) {
        String url = UriComponentsBuilder.fromUriString("http://apis.data.go.kr/1613000/AptBasisInfoServiceV4/getAphusDtlInfoV4")
                .queryParam("serviceKey", serviceKey)
                .queryParam("kaptCode", kaptCode)
                .encode()
                .build(true)
                .toUriString();

        try {
            log.info("국토부 API v4 호출 시작 (fromUriString 방식) -> kaptCode: {}", kaptCode);

            AptDetailResponse response = restTemplate.getForObject(url, AptDetailResponse.class);

            if (response != null && response.getResponse().getHeader() != null) {
                log.info("API 응답 결과: {} ({})", response.getResponse().getHeader().getResultMsg(), response.getResponse().getHeader().getResultCode());
            }

            return response;
        } catch (Exception e) {
            log.error("API 호출 중 예외 발생: {}", e.getMessage());
            throw new GeneralException(GeneralErrorCode.INTERNAL_SERVER_ERROR);
        }
    }


}
