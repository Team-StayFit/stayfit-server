package com.stayfit.server.domain.simulation.controller;

import com.stayfit.server.domain.simulation.dto.LoanSimulationReqDTO;
import com.stayfit.server.domain.simulation.dto.LoanSimulationResponseDTO;
import com.stayfit.server.global.auth.principal.PrincipalDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "01. Simulation-Service", description = "대출 시뮬레이션 관련 핵심 API")
public interface LoanSimulationControllerDocs {

    @Operation(
            summary = "맞춤형 대출 시뮬레이션 계산 API by 진현준",
            description = "사용자의 재무 상태, 부동산 가격, 대출 상품 정보를 결합하여 최적의 대출 한도와 월 상환액을 진단합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "시뮬레이션 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "금융 정보 미등록 또는 잘못된 요청"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "부동산 또는 대출 상품 정보를 찾을 수 없음")
    })
    ResponseEntity<LoanSimulationResponseDTO.Result> calculateLoan(
            @Valid @RequestBody LoanSimulationReqDTO.Calculate request,
            @Parameter(hidden = true) @AuthenticationPrincipal PrincipalDetails principal
    );
}
