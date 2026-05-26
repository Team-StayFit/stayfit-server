package com.stayfit.server.global.redis;

import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.apiPayload.code.GeneralSuccessCode;
import com.stayfit.server.global.auth.principal.PrincipalDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiQuotaController implements AiQuotaControllerDocs {

    private final RateLimiter rateLimiter;

    @GetMapping("/check")
    @Override
    public ApiResponse<Boolean> checkQuota(
            @AuthenticationPrincipal PrincipalDetails principal
    ) {
        Long userId = principal.getUserId();
        boolean allowed = rateLimiter.isAllowed(userId);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, allowed);
    }
}
