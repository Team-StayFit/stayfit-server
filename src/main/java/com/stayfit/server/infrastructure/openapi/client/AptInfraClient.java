package com.stayfit.server.infrastructure.openapi.client;

import com.stayfit.server.infrastructure.openapi.dto.atp_infra.AptInfraResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@Slf4j
@RequiredArgsConstructor
public class AptInfraClient {

    @Value("${KAKAO_CLIENT_ID}")
    private String kakaoApiKey;

    private final RestTemplate restTemplate;

    public AptInfraResponse fetchInfra(String categoryCode, String x, String y, int radius, int page) {
        // uri 생성
        String url = UriComponentsBuilder.fromUriString("https://dapi.kakao.com/v2/local/search/category.json")
                .queryParam("category_group_code", categoryCode)
                .queryParam("x", x)
                .queryParam("y", y)
                .queryParam("radius", radius)
                .queryParam("sort", "distance")
                .queryParam("page", page)
                .build()
                .toUriString();

        // 헤더 생성
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "KakaoAK " + kakaoApiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 헤더를 담은 요청 객체 생성
        HttpEntity<Object> entity = new HttpEntity<>(headers);

        try {
            log.info("카카오 로컬 API 호출 시작 -> 카테고리: {}, 좌표: ({}, {}), 반경: {}m", categoryCode, x, y, radius);

            ResponseEntity<AptInfraResponse> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    AptInfraResponse.class
            );

            return response.getBody();
        } catch (Exception e) {
            log.error("인프라 API 호출 중 에러 발생: {}", e.getMessage());
            return null;
        }
    }
}
