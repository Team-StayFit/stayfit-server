package com.stayfit.server.domain.property.controller;

import com.stayfit.server.domain.property.dto.PropertyReqDTO;
import com.stayfit.server.domain.property.dto.PropertyResponseDTO;
import com.stayfit.server.domain.property.service.*;
import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.apiPayload.code.GeneralSuccessCode;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/properties")
@Slf4j
public class PropertyController implements PropertyControllerDocs {

    private final PropertyListService propertyListService;
    private final PropertyBasicInfoService propertyBasicInfoService;
    private final PropertyDetailInfoService propertyDetailInfoService;
    private final PropertyLocationService propertyLocationService;
    private final PropertyInfraService propertyInfraService;
    private final PropertyService propertyService;

    /**
     * 특정 아파트 목록 수집 (테스트용)
     */
    @Override
    @PostMapping("/list")
    public ApiResponse<String> syncPropertyList(@RequestParam(name = "bjdCode") String bjdCode) {
        log.info("아파트 목록 수집 요청 수신 - 법정동 코드: {}", bjdCode);

        propertyListService.syncPropertyListByBjd(bjdCode);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, bjdCode + "지역 아파트 수집 완료");
    }

    /**
     * 아파트 전체 목록 수집 (배치 작업용)
     */
    @Override
    @PostMapping("/list/sync")
    public ApiResponse<String> syncAllPropertyList() {
        log.info("서울시 아파트 데이터 전체 수집 요청");

        propertyListService.syncAllPropertyLists();
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, "지역 아파트 수집 완료");
    }

    /**
     * 특정 아파트 기본 정보 수집 (테스트용)
     */
    @Override
    @PostMapping("/{kaptCode}/basic")
    public ApiResponse<String> syncPropertyBasic(@PathVariable String kaptCode) {
        propertyBasicInfoService.syncPropertyBasicInfo(kaptCode);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, kaptCode + " 아파트 기본 정보 수집 완료");
    }

    /**
     * 아파트 전체 기본 정보 수집 (배치 작업용)
     */
    @Override
    @PostMapping("/basic/sync")
    public ApiResponse<String> syncAllPropertyBasic() {
        log.info("서울시 전체 아파트 기본 정보 배치 동기화 시작");
        propertyBasicInfoService.syncAllPropertyBasicInfo();
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, "전체 아파트 상세 정보 동기화 완료");
    }

    /**
     * 특정 아파트 상세 정보 수집 (테스트용)
     */
    @Override
    @PostMapping("/{kaptCode}/details")
    public ApiResponse<String> syncPropertyDetail(@PathVariable String kaptCode) {
        propertyDetailInfoService.syncPropertyDetailInfo(kaptCode);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, kaptCode + " 아파트 상세 정보 수집 완료");
    }

    /**
     * 아파트 전체 상세 정보 수집 (테스트용)
     */
    @Override
    @PostMapping("/details/sync")
    public ApiResponse<String> syncAllPropertyDetails() {
        log.info("서울시 전체 아파트 상세 정보 배치 동기화 시작");
        propertyDetailInfoService.syncAllPropertyDetailInfo();
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, "전체 아파트 상세 정보 동기화 완료");
    }

    /**
     * 아파트 좌표 정보 수집
     */
    @Override
    @PostMapping("/locations/sync")
    public ApiResponse<String> syncAllLocations() {
        log.info("아파트 전체 좌표 동기화 시작");
        propertyLocationService.syncAllPropertyLocations();
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, "전체 아파트 좌표 동기화가 성공적으로 완료되었습니다.");
    }

    /**
     * 아파트 좌표 정보 수집 (테스트용)
     */
    @Override
    @PostMapping("/{kaptCode}/location")
    public ApiResponse<String> syncLocationByCode(@PathVariable String kaptCode) {
        log.info("특정 아파트 좌표 동기화 시작 -> kaptCode: {}", kaptCode);
        propertyLocationService.syncPropertyLocations(kaptCode);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, "아파트 좌표 업데이트 성공");
    }

    /**
     * 모든 아파트 인프라 정보 수집
     */
    @Override
    @PostMapping("/infra/sync")
    public ApiResponse<String> syncAllPropertyInfra() {
        log.info("전체 아파트 인프라 일괄 동기화 요청");
        propertyInfraService.syncAllPropertyInfra();

        return ApiResponse.onSuccess(GeneralSuccessCode.OK, "전체 아파트 인프라 일괄 동기화 완료");
    }

    /**
     * 특정 아파트 인프라 정보 수집
     */
    @Override
    @PostMapping("/{kaptCode}/infra")
    public ApiResponse<String> syncPropertyInfra(@PathVariable String kaptCode) {
        log.info("아파트 인프라 단건 동기화 요청 -> kaptCode: {}", kaptCode);
        propertyInfraService.syncPropertyInfra(kaptCode);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, "아파트 인프라 일괄 동기화 완료");
    }

    // 사용자 아파트 추천 api
    @Override
    @PostMapping("/search")
    public ApiResponse<PropertyResponseDTO.PropertySearchResultList> searchProperties(
            @Valid @RequestBody PropertyReqDTO.PropertySearchCondition condition
            ) {
        PropertyResponseDTO.PropertySearchResultList result = propertyService.searchProperties(condition);

        return ApiResponse.onSuccess(GeneralSuccessCode.OK, result);
    }

    // Top5 인기 아파트 추천
    @GetMapping("/ranking")
    @Override
    public ApiResponse<PropertyResponseDTO.PropertySearchResultList> getPropertyRanking() {
        PropertyResponseDTO.PropertySearchResultList rankingList = propertyService.getTop5Properties();

        return ApiResponse.onSuccess(GeneralSuccessCode.OK, rankingList);
    }
}
