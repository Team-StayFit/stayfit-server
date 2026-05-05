package com.stayfit.server.global.auth.jwt.repository;

import com.stayfit.server.global.auth.jwt.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    void deleteByUsername(String username);

    Boolean existsByToken(String refreshToken);

    void deleteByToken(String token);

    void deleteByExpirationBefore(String now);
}