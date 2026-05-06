package com.stayfit.server.global.auth.filter;

import com.stayfit.server.global.auth.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@RequiredArgsConstructor
public class JWTFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // authentication 헤더 검증

        String authorization = request.getHeader("Authorization");

        if (authorization == null || !authorization.startsWith("Bearer ")) {
            // 토큰이 없으면 다음 필터로 넘김 (인증이 필요 없는 API일 수 있음)
            filterChain.doFilter(request, response);
            return;
        }

        // 토큰 추출
        String accessToken = authorization.split(" ")[1];

        // 토큰 유효성 검사 (JwtUtil 인스턴스 메서드 활용)
        if (!jwtUtil.isValid(accessToken, true)) {
            sendErrorResponse(response, "만료되었거나 유효하지 않은 액세스 토큰입니다.");
            return;
        }
        // 인증 객체 생성 및 Context 저장
        String username = jwtUtil.getUsername(accessToken);
        String role = jwtUtil.getRole(accessToken);

        // 유저 엔티티를 매번 조회하기보다 토큰의 정보로 Authentication 객체 생성
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority(role));

        Authentication authToken = new UsernamePasswordAuthenticationToken(
                username,
                null, // 비밀번호는 보안상 인증 후 제거된 상태로 유지
                authorities
        );

        SecurityContextHolder.getContext().setAuthentication(authToken);

        filterChain.doFilter(request, response);
    }

    // 에러 응답 공통 메서드
    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}
