package com.stayfit.server.domain.user.dto;

import lombok.Builder;

import java.time.LocalDateTime;

public class UserResponseDTO {

    // 유저 정보 조회
    @Builder
    public record Detail(
            String username,
            String nickname,
            String email
    ) {}

    // 유저 회원 탈퇴 후 응답값
    @Builder
    public record DeleteResult(
            String username,
            String message,
            LocalDateTime deletedAt
    ) {}
}
