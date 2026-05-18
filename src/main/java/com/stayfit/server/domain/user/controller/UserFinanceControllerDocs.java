package com.stayfit.server.domain.user.controller;

import com.stayfit.server.domain.user.dto.UserFinanceReqDTO;
import com.stayfit.server.domain.user.dto.UserFinanceResDTO;
import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.auth.principal.PrincipalDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "01. Simulation-Service", description = "대출 시뮬레이션 및 재무 정보 관리 API")
public interface UserFinanceControllerDocs {

    @Operation(
            summary = "내 재무 정보 등록 및 수정 API by 진현준",
            description = "대출 시뮬레이션을 위해 사용자의 연소득, 보유 자산, 기존 대출 상환액 등의 정보를 등록하거나 업데이트합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "재무 정보 저장 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 입력값 형식")
    })
    ApiResponse<UserFinanceResDTO.UserFinanceDetailResult> updateMyFinance(
            @Parameter(hidden = true) @AuthenticationPrincipal PrincipalDetails principal,
            @RequestBody UserFinanceReqDTO.UpdateUserFinanceRequest request
    );

    @Operation(
            summary = "내 재무 정보 조회 API by 진현준",
            description = "대출 시뮬레이션을 위한 사용자의 연소득, 보유 자산, 기존 대출 상환액 등의 정보를 조회합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "재무 정보 저장 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 입력값 형식")
    })
    @GetMapping
    ApiResponse<UserFinanceResDTO.UserFinanceDetailResult> getMyFinance(
            @AuthenticationPrincipal PrincipalDetails principal
    );
}
