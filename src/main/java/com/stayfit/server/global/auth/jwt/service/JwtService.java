package com.stayfit.server.global.auth.jwt.service;

import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import com.stayfit.server.global.auth.dto.JWTResponseDTO;
import com.stayfit.server.global.auth.dto.RefreshRequestDTO;
import com.stayfit.server.global.auth.jwt.JwtUtil;
import com.stayfit.server.global.auth.jwt.entity.RefreshToken;
import com.stayfit.server.global.auth.jwt.repository.RefreshTokenRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;

    // JWT Refresh 토큰 발급 후 저장
    @Transactional
    public void addRefresh(String username, String refreshToken) {

        System.out.println(">>> JwtService.addRefresh 호출됨!");

        // 기존 토큰 삭제
        refreshTokenRepository.deleteByUsername(username);

        // JwtUtil을 사용하여 실제 토큰의 만료 시간을 가져옴
        String expiration = String.valueOf(jwtUtil.getExpiration(refreshToken));

        RefreshToken token = RefreshToken.builder()
                .username(username)
                .token(refreshToken)
                .expiration(expiration)
                .build();

        refreshTokenRepository.save(token);
    }

    // 존재 확인
    @Transactional(readOnly = true)
    public Boolean existsRefresh(String refreshToken) {
        return refreshTokenRepository.existsByToken(refreshToken);
    }

    // 토큰 기반 삭제
    @Transactional
    public void removeRefresh(String refreshToken) {
        refreshTokenRepository.deleteByToken(refreshToken);
    }

    // 유저 기반 삭제 (탈퇴 시)
    @Transactional
    public void removeRefreshUser(String username) {
        refreshTokenRepository.deleteByUsername(username);
    }

    // 소셜 로그인 성공 후 쿠키(Refresh) -> 헤더 방식으로 응답
    @Transactional
    public JWTResponseDTO.TokenInfo cookie2Header(HttpServletRequest request, HttpServletResponse response) {

        // 쿠키 추출
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            throw new GeneralException(GeneralErrorCode.NOT_FOUND); // 혹은 적절한 에러코드
        }

        String refreshToken = Arrays.stream(cookies)
                .filter(cookie -> "refreshToken".equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        // 검증 및 정보 추출
        if (!jwtUtil.isValid(refreshToken, false)) {
            throw new GeneralException(GeneralErrorCode.BAD_REQUEST);
        }

        String username = jwtUtil.getUsername(refreshToken);
        String role = jwtUtil.getRole(refreshToken);

        // 신규 토큰 생성
        String newAccessToken = jwtUtil.createJWT(username, role, true);
        String newRefreshToken = jwtUtil.createJWT(username, role, false);
        String newExpiration = String.valueOf(jwtUtil.getExpiration(newRefreshToken));

        // DB 갱신 (직접 메서드 호출로 변경)
        this.removeRefresh(refreshToken);

        refreshTokenRepository.save(RefreshToken.builder()
                .username(username)
                .token(newRefreshToken)
                .expiration(newExpiration)
                .build());

        // 임시 쿠키 삭제
        ResponseCookie deleteCookie = ResponseCookie.from("refreshToken", "")
                .path("/")
                .maxAge(0)
                .httpOnly(true)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, deleteCookie.toString());

        return JWTResponseDTO.TokenInfo.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    @Transactional
    public JWTResponseDTO.TokenInfo refreshRotate(RefreshRequestDTO.Renew dto) {

        String refreshToken = dto.refreshToken(); // record의 getter 활용

        // 1. 토큰 자체 유효성 및 타입 검증 (isAccess = false)
        if (!jwtUtil.isValid(refreshToken, false)) {
            throw new GeneralException(GeneralErrorCode.BAD_REQUEST);
        }

        // 2. DB 존재 여부 확인 (화이트리스트 방식)
        if (!this.existsRefresh(refreshToken)) {
            throw new GeneralException(GeneralErrorCode.NOT_FOUND);
        }

        // 3. 기존 토큰에서 정보 추출
        String username = jwtUtil.getUsername(refreshToken);
        String role = jwtUtil.getRole(refreshToken);

        // 4. 새로운 토큰 세트 발급 (Rotation)
        String newAccessToken = jwtUtil.createJWT(username, role, true);
        String newRefreshToken = jwtUtil.createJWT(username, role, false);

        // 신규 토큰의 실제 만료 시간 추출
        String newExpiration = String.valueOf(jwtUtil.getExpiration(newRefreshToken));

        // 5. DB 갱신: 기존 토큰 제거 후 신규 저장
        this.removeRefresh(refreshToken);

        RefreshToken tokenEntity = RefreshToken.builder()
                .username(username)
                .token(newRefreshToken)
                .expiration(newExpiration)
                .build();

        refreshTokenRepository.save(tokenEntity);

        // 6. 리팩토링된 Record Builder 응답 반환
        return JWTResponseDTO.TokenInfo.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }
}
