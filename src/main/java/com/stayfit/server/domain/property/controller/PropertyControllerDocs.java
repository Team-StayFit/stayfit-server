package com.stayfit.server.domain.property.controller;

import com.stayfit.server.domain.property.dto.PropertyReqDTO;
import com.stayfit.server.domain.property.dto.PropertyResponseDTO;
import com.stayfit.server.global.apiPayload.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

public interface PropertyControllerDocs {

    // --- [사용자용 API 섹션] ---
    @Tag(name = "01. Simulation-Service", description = "대출 시뮬레이션 및 재무 정보 관리 API") // 실제 서비스 그룹
    @Operation(
            summary = "사용자 아파트 맞춤 검색 API by 진현준",
            description = "필터 조건(지역, 가격, 인프라 등)에 맞는 아파트 목록을 검색하여 반환합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "검색 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 검색 조건")
    })
    @GetMapping("/search")
    ApiResponse<PropertyResponseDTO.PropertySearchResultList> searchProperties(
            @RequestBody @Valid PropertyReqDTO.PropertySearchCondition condition
    );

    // Top5 인기 아파트 추천
    @Tag(name = "02. Redis-Service", description = "레디스 기반 AI 사용 할당량, 랭킹 API")
    @GetMapping("/ranking")
    ApiResponse<PropertyResponseDTO.PropertySearchResultList> getPropertyRanking();


    // --- [관리자용 데이터 동기화 API 섹션] ---
    @Tag(name = "03. Property-Data-Pipeline",
            description = "원천 데이터 수집 및 배치 시스템") // 관리자 그룹
    @Operation(summary = "특정 법정동 아파트 목록 수집 API by 진현준")
    @PostMapping("/list")
    ApiResponse<String> syncPropertyList(@RequestParam(name = "bjdCode") String bjdCode);

    @Tag(name = "03. Property-Data-Pipeline", 
     description = "원천 데이터 수집 및 배치 시스템")
    @Operation(summary = "서울시 아파트 전체 목록 수집 API by 진현준")
    @PostMapping("/list/sync")
    ApiResponse<String> syncAllPropertyList();

    @Tag(name = "03. Property-Data-Pipeline", 
     description = "원천 데이터 수집 및 배치 시스템")
    @Operation(summary = "특정 아파트 기본 정보 수집 API by 진현준")
    @PostMapping("/{kaptCode}/basic")
    ApiResponse<String> syncPropertyBasic(@PathVariable String kaptCode);

    @Tag(name = "03. Property-Data-Pipeline", 
     description = "원천 데이터 수집 및 배치 시스템")
    @Operation(summary = "아파트 전체 기본 정보 동기화 API by 진현준")
    @PostMapping("/basic/sync")
    ApiResponse<String> syncAllPropertyBasic();

    @Tag(name = "03. Property-Data-Pipeline", 
     description = "원천 데이터 수집 및 배치 시스템")
    @Operation(summary = "특정 아파트 상세 정보 수집 API by 진현준")
    @PostMapping("/{kaptCode}/details")
    ApiResponse<String> syncPropertyDetail(@PathVariable String kaptCode);

    @Tag(name = "03. Property-Data-Pipeline", 
     description = "원천 데이터 수집 및 배치 시스템")
    @Operation(summary = "아파트 전체 상세 정보 동기화 API by 진현준")
    @PostMapping("/details/sync")
    ApiResponse<String> syncAllPropertyDetails();

    @Tag(name = "03. Property-Data-Pipeline", 
     description = "원천 데이터 수집 및 배치 시스템")
    @Operation(summary = "아파트 전체 좌표 정보 동기화 API by 진현준")
    @PostMapping("/locations/sync")
    ApiResponse<String> syncAllLocations();

    @Tag(name = "03. Property-Data-Pipeline", 
     description = "원천 데이터 수집 및 배치 시스템")
    @Operation(summary = "특정 아파트 좌표 정보 수집 API by 진현준")
    @PostMapping("/{kaptCode}/location")
    ApiResponse<String> syncLocationByCode(@PathVariable String kaptCode);

    @Tag(name = "03. Property-Data-Pipeline", 
     description = "원천 데이터 수집 및 배치 시스템")
    @Operation(summary = "전체 아파트 인프라 정보 동기화 API by 진현준")
    @PostMapping("/infra/sync")
    ApiResponse<String> syncAllPropertyInfra();

    @Tag(name = "03. Property-Data-Pipeline", 
     description = "원천 데이터 수집 및 배치 시스템")
    @Operation(summary = "특정 아파트 인프라 정보 수집 API by 진현준")
    @PostMapping("/{kaptCode}/infra")
    ApiResponse<String> syncPropertyInfra(@PathVariable String kaptCode);
}
