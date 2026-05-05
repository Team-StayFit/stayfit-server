package com.stayfit.server.global.auth.jwt.service;

import com.stayfit.server.global.auth.jwt.entity.RefreshToken;
import com.stayfit.server.global.auth.jwt.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final RefreshTokenRepository refreshTokenRepository;

    // JWT Refresh 토큰 발급 후 저장 메소드
    @Transactional
    public void addRefresh(String username, String refreshToken) {
        refreshTokenRepository.deleteByUsername(username);

        String expiration = LocalDateTime.now().plusDays(14).toString();

        RefreshToken token = RefreshToken.builder()
                .username(username)
                .token(refreshToken)
                .expiration(expiration)
                .build();

        refreshTokenRepository.save(token);
    }

    // JWT Refresh 토큰 기반 존재 확인 메소드
    @Transactional(readOnly = true)
    public Boolean existsRefresh(String refreshToken) {
        return refreshTokenRepository.existsByToken(refreshToken);
    }

    // JWT Refresh 토큰 기반 삭제 메소드
    @Transactional
    public void removeRefresh(String refreshToken) {
        refreshTokenRepository.deleteByToken(refreshToken);
    }

    // JWT 발급 username 기반 삭제 메소드 (탈퇴시)
    @Transactional
    public void removeRefreshUser(String username) {
        refreshTokenRepository.deleteByUsername(username);
    }
}
