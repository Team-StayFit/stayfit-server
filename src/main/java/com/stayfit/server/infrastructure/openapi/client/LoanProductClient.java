package com.stayfit.server.infrastructure.openapi.client;

import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import com.stayfit.server.infrastructure.openapi.dto.loan_basic.LoanProductResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
@Slf4j
public class LoanProductClient {

    private final RestTemplate restTemplate;

    @Value("${FINANCE_SERVICE_KEY}")
    private String serviceKey;

    private static final String BASE_URL = "https://finlife.fss.or.kr/finlifeapi/";


    /**
     * @param serviceName mortgageLoanProductsSearch (주담대) 또는 rentHouseLoanProductsSearch (전세)
     * @param topFinGrpNo 권역코드 (은행: 020000, 보험: 050000 등)
     * @param pageNo 조회할 페이지 번호
     */
    public LoanProductResponse fetchLoanProduct(String serviceName, String topFinGrpNo, Integer pageNo) {
        String url = UriComponentsBuilder.fromUriString(BASE_URL + serviceName + ".json")
                .queryParam("auth", serviceKey)
                .queryParam("topFinGrpNo", topFinGrpNo)
                .queryParam("pageNo", pageNo)
                .build(true)
                .toUriString();

        try {
            log.info("금융감독원 API 호출 시작 -> 서비스: {}, 권역: {}, 페이지: {}", serviceName, topFinGrpNo, pageNo);

            LoanProductResponse response = restTemplate.getForObject(url, LoanProductResponse.class);

            String rawJson = restTemplate.getForObject(url, String.class);
            log.info("금감원 Raw JSON 응답: {}", rawJson);
            log.info("api 링크 {}", url);

            if (response != null && response.getResult() != null) {
                log.info("API 응답 성공: {} (총 {}건)", response.getResult().getErr_msg(), response.getResult().getTotal_count());
            }

            return response;
        } catch (Exception e) {
            log.error("금융 API 호출 중 예외 발생: {}", e.getMessage());
            throw new GeneralException(GeneralErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
}
