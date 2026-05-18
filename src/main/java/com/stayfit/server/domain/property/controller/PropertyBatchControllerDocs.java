package com.stayfit.server.domain.property.controller;

import com.stayfit.server.global.apiPayload.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "03. Property-Data-Pipeline",
        description = "원천 데이터 수집 및 배치 시스템")
public interface PropertyBatchControllerDocs {

    @Operation(
            summary = "전국 아파트 매매 실거래 데이터 수집 배치 실행 API by 진현준",
            description = "공공데이터포털 API를 호출하여 특정 월의 아파트 매매 데이터를 수집합니다. (비동기 실행)"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "배치 작업 시작 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "배치 실행 실패")
    })
    @PostMapping("/trade")
    ApiResponse<String> runTradeBatch(
            @Parameter(description = "수집 대상 년월 (형식: YYYYMM)", example = "202403")
            @RequestParam String dealYMD
    );

    @Operation(
            summary = "전국 아파트 전월세 실거래 데이터 수집 배치 실행 API by 진현준",
            description = "공공데이터포털 API를 호출하여 특정 월의 아파트 전월세 데이터를 수집합니다. (비동기 실행)"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "배치 작업 시작 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "배치 실행 실패")
    })
    @PostMapping("/rent")
    ApiResponse<String> runRentBatch(
            @Parameter(description = "수집 대상 년월 (형식: YYYYMM)", example = "202603")
            @RequestParam String dealYMD
    );
}
