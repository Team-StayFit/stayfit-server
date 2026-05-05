package com.stayfit.server.domain.user.dto;

import lombok.Builder;

import java.time.LocalDateTime;

public class UserResponseDTO {

    @Builder
    public record Detail(
            String username,
            String nickname,
            String email
    ) {}

    @Builder
    public record DeleteResult(
            String username,
            String message,
            LocalDateTime deletedAt
    ) {}
}
