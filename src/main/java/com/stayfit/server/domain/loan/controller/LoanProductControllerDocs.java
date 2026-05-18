package com.stayfit.server.domain.loan.controller;

import com.stayfit.server.global.apiPayload.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;

@Tag(name = "03. Property-Data-Pipeline",
        description = "원천 데이터 수집 및 배치 시스템")
public interface LoanProductControllerDocs {

    @Operation(
            summary = "금감원 대출 데이터 연동 API by 진현준",
            description = "금감원 대출 데이터 연동 API입니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "실패")
    })
    @PostMapping("/sync")
    ApiResponse<String> syncLoans();
}
