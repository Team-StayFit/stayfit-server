package com.stayfit.server.domain.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserReqDTO {

        // 1. 아이디 중복 확인용
        public record Exist(
                @NotBlank @Size(min = 4) String username
        ) {}

        // 2. 회원가입용
        public record Join(
                @NotBlank @Size(min = 4) String username,
                @NotBlank @Size(min = 4) String nickname,
                @NotBlank @Size(min = 4) String password,
                @Email @NotBlank String email
        ) {}

        // 3. 회원 정보 수정용
        public record Update(
                @NotBlank @Size(min = 4) String nickname,
                @Email @NotBlank String email
        ) {}
}
