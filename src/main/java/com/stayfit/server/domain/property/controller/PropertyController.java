package com.stayfit.server.domain.property.controller;

import com.stayfit.server.domain.property.service.PropertyBasicInfoService;
import com.stayfit.server.domain.property.service.PropertyDetailInfoService;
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
    private final PropertyBasicInfoService propertyBasicInfoService;
    private final PropertyDetailInfoService propertyDetailInfoService;

    /**
     * 특정 아파트 목록 수집 (테스트용)
     */

    @PostMapping("/list")
    public ApiResponse<String> syncPropertyList(@RequestParam(name = "bjdCode") String bjdCode) {
        log.info("아파트 목록 수집 요청 수신 - 법정동 코드: {}", bjdCode);

        propertyListService.syncPropertyListByBjd(bjdCode);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, bjdCode + "지역 아파트 수집 완료");
    }

    /**
     * 아파트 전체 목록 수집 (배치 작업용)
     */

    @PostMapping("/list/sync")
    public ApiResponse<String> syncAllPropertyList() {
        log.info("서울시 아파트 데이터 전체 수집 요청");

        propertyListService.syncAllPropertyLists();
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, "지역 아파트 수집 완료");
    }

    /**
     * 특정 아파트 기본 정보 수집 (테스트용)
     */

    @PostMapping("/{kaptCode}/basic")
    public ApiResponse<String> syncPropertyBasic(@PathVariable String kaptCode) {
        propertyBasicInfoService.syncPropertyBasicInfo(kaptCode);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, kaptCode + " 아파트 기본 정보 수집 완료");
    }

    /**
     * 아파트 전체 기본 정보 수집 (배치 작업용)
     */
    @PostMapping("/basic/sync")
    public ApiResponse<String> syncAllPropertyBasic() {
        log.info("서울시 전체 아파트 기본 정보 배치 동기화 시작");
        propertyBasicInfoService.syncAllPropertyBasicInfo();
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, "전체 아파트 상세 정보 동기화 완료");
    }

    /**
     * 특정 아파트 상세 정보 수집 (테스트용)
     */

    @PostMapping("/{kaptCode}/details")
    public ApiResponse<String> syncPropertyDetail(@PathVariable String kaptCode) {
        propertyDetailInfoService.syncPropertyDetailInfo(kaptCode);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, kaptCode + " 아파트 상세 정보 수집 완료");
    }

    /**
     * 아파트 전체 상세 정보 수집 (테스트용)
     */

    @PostMapping("/details/sync")
    public ApiResponse<String> syncAllPropertyDetails() {
        log.info("서울시 전체 아파트 상세 정보 배치 동기화 시작");
        propertyDetailInfoService.syncAllPropertyDetailInfo();
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, "전체 아파트 상세 정보 동기화 완료");
    }
}
