package com.stayfit.server.infrastructure.openapi.client;

// 카카오 아파트 x,y축 정보 수집을 위한 클래스

import com.stayfit.server.infrastructure.openapi.dto.apt_location.AptLocationResponse;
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
public class AptLocationClient {

    @Value("${KAKAO_CLIENT_ID}")
    private String kakaoApiKey;

    private final RestTemplate restTemplate;

    public AptLocationResponse fetchLocation(String roadAddress) {
        // uri 생성
        String url = UriComponentsBuilder.fromUriString("https://dapi.kakao.com/v2/local/search/address.json")
                .queryParam("query", roadAddress)
                .build()
                .toUriString();

        // 헤더 생성
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "KakaoAK " + kakaoApiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 헤더를 담은 요청 객체 생성
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            log.info("카카오 로컬 API 호출 시작 -> 주소 {}", roadAddress);

            ResponseEntity<AptLocationResponse> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    AptLocationResponse.class
            );

            return response.getBody();
        } catch (Exception e) {
            log.error("카카오 API 호출 중 예외 발생 {}", e.getMessage());
            return null;
        }
    }
}
