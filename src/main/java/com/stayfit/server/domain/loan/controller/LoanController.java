package com.stayfit.server.domain.loan.controller;

import com.stayfit.server.domain.loan.dto.LoanReqDTO;
import com.stayfit.server.domain.loan.dto.LoanResponseDTO;
import com.stayfit.server.domain.loan.service.LoanService;
import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.apiPayload.code.GeneralSuccessCode;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @GetMapping("/search")
    public ApiResponse<LoanResponseDTO.ResultList> searchLoans(
            @ModelAttribute @Valid LoanReqDTO.Search condition
            ) {
        LoanResponseDTO.ResultList result = loanService.searchLoanProducts(condition);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, result);
    }
}
