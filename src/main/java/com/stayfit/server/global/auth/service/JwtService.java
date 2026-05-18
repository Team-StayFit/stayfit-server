package com.stayfit.server.global.auth.service;

import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import com.stayfit.server.global.auth.dto.JWTResponseDTO;
import com.stayfit.server.global.auth.dto.RefreshRequestDTO;
import com.stayfit.server.global.auth.principal.PrincipalDetails;
import com.stayfit.server.global.auth.util.JwtUtil;
import com.stayfit.server.global.auth.entity.RefreshToken;
import com.stayfit.server.global.auth.respository.RefreshTokenRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;

    // JWT Refresh 토큰 발급 후 저장
    @Transactional
    public void addRefresh(Long userId, String refreshToken) {

        // 기존 토큰 삭제 (repository 메서드도 deleteByUserId 로 변경 필요)
        refreshTokenRepository.deleteByUserId(userId);

        String expiration = String.valueOf(jwtUtil.getExpiration(refreshToken));

        RefreshToken token = RefreshToken.builder()
                .userId(userId)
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
    public void removeRefreshUser(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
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

        Long userId = jwtUtil.getUserId(refreshToken);
        String role = jwtUtil.getRole(refreshToken);

        // 신규 토큰 생성
        String newAccessToken = jwtUtil.createJWT(userId, role, true);
        String newRefreshToken = jwtUtil.createJWT(userId, role, false);
        String newExpiration = String.valueOf(jwtUtil.getExpiration(newRefreshToken));

        // DB 갱신 (직접 메서드 호출로 변경)
        this.removeRefresh(refreshToken);

        refreshTokenRepository.save(RefreshToken.builder()
                .userId(userId)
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
        Long userId = jwtUtil.getUserId(refreshToken);
        String role = jwtUtil.getRole(refreshToken);

        String newAccessToken = jwtUtil.createJWT(userId, role, true);
        String newRefreshToken = jwtUtil.createJWT(userId, role, false);

        String newExpiration = String.valueOf(jwtUtil.getExpiration(newRefreshToken));

//        this.removeRefresh(refreshToken);

        RefreshToken tokenEntity = RefreshToken.builder()
                .userId(userId)
                .token(newRefreshToken)
                .expiration(newExpiration)
                .build();

        refreshTokenRepository.save(tokenEntity);

        return JWTResponseDTO.TokenInfo.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    // 로컬 로그인 성공 후 JWT 토큰 발급
    @Transactional
    public JWTResponseDTO.TokenInfo issueTokenForLocalLogin(Authentication authentication) {
        // 인증된 객체에서 principalDetails 추출
        PrincipalDetails principalDetails = (PrincipalDetails) authentication.getPrincipal();
        Long userId = principalDetails.getUserId();

        // 권한 문자열 추출
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        
        // access, refresh 토큰 생성
        String newAccessToken = jwtUtil.createJWT(userId, role, true);
        String newRefreshToken = jwtUtil.createJWT(userId, role, false);

        // db에 refresh 토큰 저장
        this.addRefresh(userId, newRefreshToken);

        return JWTResponseDTO.TokenInfo.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }
}
