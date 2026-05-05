package com.stayfit.server.global.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

public record LoginResponse(
        String accessToken,
        String refreshToken
) {}
