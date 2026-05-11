package com.stayfit.server.domain.loan.controller;

import com.stayfit.server.domain.loan.service.LoanProductService;
import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.apiPayload.code.GeneralSuccessCode;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/loans")
@RequiredArgsConstructor
public class LoanProductController implements LoanProductControllerDocs {

    private final LoanProductService loanProductService;

    @PostMapping("/sync")
    @Override
    public ApiResponse<String> syncLoans() {
        loanProductService.syncLoanProducts();
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, "금융 상품 데이터 수집 완료");
    }
}
