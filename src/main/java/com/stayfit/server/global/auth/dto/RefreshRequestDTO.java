package com.stayfit.server.global.auth.dto;

import jakarta.validation.constraints.NotBlank;

public class RefreshRequestDTO {

    public record Renew(
            @NotBlank(message = "리프레시 토큰은 필수입니다.")
            String refreshToken
    ) {}
}
