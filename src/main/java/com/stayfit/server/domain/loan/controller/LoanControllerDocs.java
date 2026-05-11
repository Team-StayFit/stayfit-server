package com.stayfit.server.domain.loan.controller;

import com.stayfit.server.domain.loan.dto.LoanReqDTO;
import com.stayfit.server.domain.loan.dto.LoanResponseDTO;
import com.stayfit.server.global.apiPayload.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "01. Simulation-Service", description = "대출 시뮬레이션 관련 핵심 API")
public interface LoanControllerDocs {


    @Operation(
            summary = "대출 상품 조회 API by 진현준",
            description = "대출 상품 조회 API입니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "실패")
    })
    @GetMapping("/search")
    ApiResponse<LoanResponseDTO.LoanSearchResultList> searchLoans(
            @RequestBody @Valid LoanReqDTO.LoanSearchCondition condition
    );
}
