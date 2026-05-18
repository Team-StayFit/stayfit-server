package com.stayfit.server.global.auth.controller;

import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.apiPayload.code.GeneralSuccessCode;
import com.stayfit.server.global.auth.dto.JWTResponseDTO;
import com.stayfit.server.global.auth.dto.LoginRequestDTO;
import com.stayfit.server.global.auth.dto.RefreshRequestDTO;
import com.stayfit.server.global.auth.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController implements AuthControllerDocs {

    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager; // 로컬 로그인용

    /**
     * 1. 소셜 로그인 쿠키 방식의 Refresh 토큰을 헤더 방식으로 교환
     * POST /api/v1/jwt/exchange
     */
    @Override
    @PostMapping("/exchange")
    public ApiResponse<JWTResponseDTO.TokenInfo> jwtExchangeApi(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        // 서비스에서 쿠키 추출, 검증, 신규 토큰 발급 및 기존 쿠키 삭제 수행
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, jwtService.cookie2Header(request,response));
    }

    /**
     * 2. Refresh 토큰으로 Access 토큰 재발급 (Rotate 포함)
     * POST /api/v1/jwt/refresh
     */
    @Override
    @PostMapping("/refresh")
    public ApiResponse<JWTResponseDTO.TokenInfo> jwtRefreshApi(
            @Validated @RequestBody RefreshRequestDTO.Renew dto
    ) {
        // RTR(Refresh Token Rotation) 로직 수행
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, jwtService.refreshRotate(dto));
    }

    /**
     * 3. 로컬 로그인 (이메일, 비밀번호)
     * POST /api/v1/auth/login
     */
    @PostMapping("/login")
    @Override
    public ApiResponse<JWTResponseDTO.TokenInfo> localLogin(
            @Validated @RequestBody LoginRequestDTO.localLogin dto
    ) {
        // 1. 인증 토큰 생성
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(dto.email(), dto.password());

        // 2. 인증 위임
        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        // 3. 토큰 발급
        JWTResponseDTO.TokenInfo tokenInfo = jwtService.issueTokenForLocalLogin(authentication);

        return ApiResponse.onSuccess(GeneralSuccessCode.OK, tokenInfo);
    }
}
