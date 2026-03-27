package com.stayfit.server.domain.property.controller;

import com.stayfit.server.domain.property.service.PropertyListService;
import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.apiPayload.code.GeneralSuccessCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/properties")
@Slf4j
public class PropertyController {

    private final PropertyListService propertyListService;

    @PostMapping("/collect")
    public ApiResponse<String> collectAptList(@RequestParam(name = "bjdCode") String bjdCode) {
        log.info("아파트 목록 수집 요청 수신 - 법정동 코드: {}", bjdCode);

        propertyListService.collectAptList(bjdCode);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, bjdCode + "지역 아파트 수집 완료");
    }

    @PostMapping("/collect/all")
    public ApiResponse<String> collectAllAptList() {
        log.info("서울시 아파트 데이터 전체 수집 요청");

        propertyListService.collectAllProperties();
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, "지역 아파트 수집 완료");
    }
}
