package com.stayfit.server.global.auth.dto;

import lombok.Builder;

public class JWTResponseDTO {

    /**
     * 토큰 발급 응답용 DTO
     * Access Token과 Refresh Token을 세트로 반환합니다.
     */
    @Builder
    public record TokenInfo(
            String accessToken,
            String refreshToken
    ) {}
}
