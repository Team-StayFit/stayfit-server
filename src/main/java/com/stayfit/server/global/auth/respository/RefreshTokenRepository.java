package com.stayfit.server.global.auth.respository;

import com.stayfit.server.global.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    void deleteByUsername(String username);

    Boolean existsByToken(String refreshToken);

    void deleteByToken(String token);

    void deleteByExpirationBefore(String now);
}