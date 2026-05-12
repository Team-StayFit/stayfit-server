package com.stayfit.server.global.auth.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    private final SecretKey secretKey;
    private final Long accessTokenExpiresIn;
    private final Long refreshTokenExpiresIn;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiration}") Long accessExpiry, // yml 키와 매칭
            @Value("${jwt.refresh-token-expiration}") Long refreshExpiry) { // yml 키와 매칭

        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpiresIn = accessExpiry;
        this.refreshTokenExpiresIn = refreshExpiry;
    }

    // JWT 클레임 userId 파싱
    public Long getUserId(String token) {
        // subject는 무조건 String으로 저장되므로 꺼내서 Long으로 파싱합니다.
        String subject = parseClaims(token).getSubject();
        return Long.parseLong(subject);
    }
    // JWT 클레임 role 파싱
    public String getRole(String token) {
        return parseClaims(token).get("role", String.class);
    }

    // JWT 유효 여부 검증
    public Boolean isValid(String token, Boolean isAccess) {
        try {
            Claims claims = parseClaims(token);
            String type = claims.get("type", String.class);

            if (type == null) return false;

            // 타입 검증 (Access 토큰인지 Refresh 토큰인지)
            return isAccess ? "access".equals(type) : "refresh".equals(type);

        } catch (JwtException | IllegalArgumentException e) {
            // 토큰 만료, 위조, 잘못된 형식 모두 여기서 잡힘
            return false;
        }
    }

    // JWT(Access/Refresh) 생성
    public String createJWT(Long userId, String role, Boolean isAccess) {
        long now = System.currentTimeMillis();
        long expiry = isAccess ? accessTokenExpiresIn : refreshTokenExpiresIn;
        String type = isAccess ? "access" : "refresh";

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", role)
                .claim("type", type)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expiry))
                .signWith(secretKey)
                .compact();
    }

    public Long getExpiration(String token) {
        // parseClaims를 통해 만료 시간을 Date 객체로 가져온 뒤 ms 단위로 변환
        return parseClaims(token).getExpiration().getTime();
    }

    // 공통 파싱 로직 분리
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}
