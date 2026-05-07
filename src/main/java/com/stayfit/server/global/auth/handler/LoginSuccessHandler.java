package com.stayfit.server.global.auth.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stayfit.server.global.auth.dto.LoginResponse;
import com.stayfit.server.global.auth.principal.PrincipalDetails;
import com.stayfit.server.global.auth.util.JwtUtil;
import com.stayfit.server.global.auth.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Qualifier("LocalSuccessHandler")
@RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final JwtUtil jwtUtil;
    private final JwtService jwtService;
    private final ObjectMapper objectMapper = new ObjectMapper(); // JSON 변환기


    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        PrincipalDetails principal = (PrincipalDetails) authentication.getPrincipal();
        Long userId = principal.getUserId();
        String role = authentication.getAuthorities().iterator().next().getAuthority();

        String accessToken = jwtUtil.createJWT(userId, role, true);
        String refreshToken = jwtUtil.createJWT(userId, role, false);

        jwtService.addRefresh(userId, refreshToken);

        // json 응답 처리
        LoginResponse loginResponse = new LoginResponse(accessToken, refreshToken);
        String result = objectMapper.writeValueAsString(loginResponse);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);

        response.getWriter().write(result);
        response.getWriter().flush();
    }
}
