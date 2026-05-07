package com.stayfit.server.global.auth.handler;

import com.stayfit.server.global.auth.principal.PrincipalDetails;
import com.stayfit.server.global.auth.util.JwtUtil;
import com.stayfit.server.global.auth.service.JwtService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Qualifier("SocialSuccessHandler")
@RequiredArgsConstructor
public class SocialSuccessHandler implements AuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final JwtUtil jwtUtil;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {

        // 1. 인증 객체에서 PrincipalDetails 추출
        Object principal = authentication.getPrincipal();

        if (!(principal instanceof PrincipalDetails)) {
            // 보안상 혹은 구조상 발생하면 안 되는 상황에 대한 예외 처리
            throw new ServletException("인증 객체 타입이 올바르지 않습니다.");
        }

        PrincipalDetails userDetails = (PrincipalDetails) principal;

        // 2. 이제 username 대신 userId와 권한(role)만 있으면 됩니다.
        Long userId = userDetails.getUserId();
        String role = authentication.getAuthorities().iterator().next().getAuthority();

        // 2. JWT 발급 (이후 로직은 동일)
        String refreshToken = jwtUtil.createJWT(userId, role, false);

        // 3. DB 저장 및 쿠키 설정
        jwtService.addRefresh(userId, refreshToken);

        Cookie refreshCookie = new Cookie("refreshToken", refreshToken);
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(false);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(60 * 60 * 24);

        response.addCookie(refreshCookie);
        response.sendRedirect("http://localhost:5173/cookie");
    }
}
