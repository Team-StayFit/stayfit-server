package com.stayfit.server.domain.user.controller;

import com.stayfit.server.domain.user.dto.UserFinanceReqDTO;
import com.stayfit.server.domain.user.dto.UserFinanceResDTO;
import com.stayfit.server.domain.user.service.UserFinanceService;
import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.apiPayload.code.GeneralSuccessCode;
import com.stayfit.server.global.auth.principal.PrincipalDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/me/finance")
@RequiredArgsConstructor
public class UserFinanceController implements UserFinanceControllerDocs {

    private final UserFinanceService userFinanceService;

    @Override
    @PatchMapping
    public ApiResponse<UserFinanceResDTO.UserFinanceDetailResult> updateMyFinance(
            @AuthenticationPrincipal PrincipalDetails principal,
            @RequestBody UserFinanceReqDTO.UpdateUserFinanceRequest request
            ) {
        UserFinanceResDTO.UserFinanceDetailResult response = userFinanceService.upsertFinanceInfo(principal.getUserId(), request);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, response);
    }

    @GetMapping
    @Override
    public ApiResponse<UserFinanceResDTO.UserFinanceDetailResult> getMyFinance(
            @AuthenticationPrincipal PrincipalDetails principal
    ) {
        UserFinanceResDTO.UserFinanceDetailResult response = userFinanceService.getFinanceInfo(principal.getUserId());
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, response);
    }
}
