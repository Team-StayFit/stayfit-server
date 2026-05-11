package com.stayfit.server.domain.loan.controller;

import com.stayfit.server.domain.loan.dto.LoanReqDTO;
import com.stayfit.server.domain.loan.dto.LoanResponseDTO;
import com.stayfit.server.domain.loan.service.LoanService;
import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.apiPayload.code.GeneralSuccessCode;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
public class LoanController implements LoanControllerDocs {

    private final LoanService loanService;

    @PostMapping("/search")
    @Override
    public ApiResponse<LoanResponseDTO.LoanSearchResultList> searchLoans(
            @RequestBody @Valid LoanReqDTO.LoanSearchCondition condition
    ) {
        LoanResponseDTO.LoanSearchResultList result = loanService.searchLoanProducts(condition);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, result);
    }
}
