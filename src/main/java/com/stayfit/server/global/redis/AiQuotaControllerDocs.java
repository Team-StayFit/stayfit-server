package com.stayfit.server.global.redis;

import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.auth.principal.PrincipalDetails;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;

public interface AiQuotaControllerDocs {

    @Tag(name = "02. Redis-Service", description = "레디스 기반 AI 사용 할당량, 랭킹 API")
    @GetMapping("/check")
    ApiResponse<Boolean> checkQuota(
            @AuthenticationPrincipal PrincipalDetails principal
    );
}
