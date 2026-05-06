package com.stayfit.server.global.auth.handler;

import com.stayfit.server.global.auth.principal.CustomOAuth2User;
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

        Object principal = authentication.getPrincipal();
        String username;
        String role = authentication.getAuthorities().iterator().next().getAuthority();

        // 1. 타입 체크를 통해 안전하게 username 추출
        if (principal instanceof CustomOAuth2User) {
            username = ((CustomOAuth2User) principal).getName();
        } else if (principal instanceof org.springframework.security.oauth2.core.user.OAuth2User) {
            // OIDC 유저(구글 등)를 포함한 일반적인 OAuth2User 처리
            username = ((org.springframework.security.oauth2.core.user.OAuth2User) principal).getAttribute("email");
            // 혹은 소셜 서비스별로 설정한 고유 식별자 키값
        } else {
            username = principal.toString();
        }

        System.out.println("핸들러에서 확인한 username: " + username);

        // 2. JWT 발급 (이후 로직은 동일)
        String refreshToken = jwtUtil.createJWT(username, role, false);

        // 3. DB 저장 및 쿠키 설정
        jwtService.addRefresh(username, refreshToken);

        Cookie refreshCookie = new Cookie("refreshToken", refreshToken);
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(false);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(60 * 60 * 24);

        response.addCookie(refreshCookie);
        response.sendRedirect("http://localhost:5173/cookie");
    }
}
