package com.stayfit.server.global.auth.config;

import com.stayfit.server.global.auth.filter.JWTFilter;
import com.stayfit.server.global.auth.filter.LoginFilter;
import com.stayfit.server.global.auth.handler.RefreshTokenLogoutHandler;
import com.stayfit.server.global.auth.util.JwtUtil;
import com.stayfit.server.global.auth.service.JwtService;
import com.stayfit.server.global.auth.service.PrincipalDetailsService;
import com.stayfit.server.global.auth.service.PrincipalOAuth2UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final AuthenticationConfiguration authenticationConfiguration;
    private final AuthenticationSuccessHandler localHandler;
    private final AuthenticationSuccessHandler socialHandler;
    private final JwtService jwtService;
    private final JwtUtil jwtUtil;
    private final PrincipalDetailsService principalDetailsService;
    private final PrincipalOAuth2UserService principalOAuth2UserService;

    public SecurityConfig(
            AuthenticationConfiguration authenticationConfiguration,
            @Qualifier("LocalSuccessHandler") AuthenticationSuccessHandler localHandler,
            @Qualifier("SocialSuccessHandler") AuthenticationSuccessHandler socialHandler,
            JwtService jwtService,
            JwtUtil jwtUtil,
            PrincipalDetailsService principalDetailsService,
            PrincipalOAuth2UserService principalOAuth2UserService) {

        this.authenticationConfiguration = authenticationConfiguration;
        this.localHandler = localHandler;
        this.socialHandler = socialHandler;
        this.jwtService = jwtService;
        this.jwtUtil = jwtUtil;
        this.principalDetailsService = principalDetailsService;
        this.principalOAuth2UserService = principalOAuth2UserService;
    }

    @Bean
    public RoleHierarchy roleHierarchy() {
        // ADMIN은 USER의 모든 권한을 포함한다.
        return RoleHierarchyImpl.withRolePrefix("ROLE_")
                .role("ADMIN").implies("USER")
                .build();
    }

    // CORS 설정 빈
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // 프론트엔드 주소 (Vite 기본 포트 5173 반영)
        configuration.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "https://stayfit-back-api.ngelsh.com"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));

        // 쿠키 및 인증 헤더 허용
        configuration.setAllowCredentials(true);

        // 클라이언트(프론트)가 자바스크립트로 읽을 수 있게 노출할 헤더
        configuration.setExposedHeaders(List.of("Authorization", "Set-Cookie"));

        // 설정 캐싱 시간 (1시간)
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // CORS & CSRF & FormLogin 비활성화
        http.cors(cors -> cors.configurationSource(corsConfigurationSource()));
        http.csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable);

        // 세션 정책 (Stateless) - OAuth2 사용 시에도 JWT 기반이면 Stateless 유지
        http.sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // 인가 설정
        http.authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()
        );

        // OAuth2 로그인 설정
        http.oauth2Login(oauth2 -> oauth2
                .userInfoEndpoint(userInfo -> userInfo
                        .userService(principalOAuth2UserService) // 우리가 만든 서비스
                        // 아래 줄을 추가하여 OIDC 서비스가 가로채지 못하게 방어합니다.
                        .oidcUserService(new org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService())
                )
                .successHandler(socialHandler)
        );

        // 로컬 로그인 & 필터 설정
        http.userDetailsService(principalDetailsService);
        LoginFilter loginFilter = new LoginFilter(authenticationManager(authenticationConfiguration), localHandler);
        http.addFilterAt(loginFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(new JWTFilter(jwtUtil), LoginFilter.class);

        // 예외 처리 & 로그아웃
        http.exceptionHandling(e -> e
                .authenticationEntryPoint((request, response, authException) -> response.sendError(HttpServletResponse.SC_UNAUTHORIZED))
                .accessDeniedHandler((request, response, accessDeniedException) -> response.sendError(HttpServletResponse.SC_FORBIDDEN))
        );

        http.logout(logout -> logout
                .logoutUrl("/api/v1/logout")
                .addLogoutHandler(new RefreshTokenLogoutHandler(jwtService, jwtUtil))
                .logoutSuccessHandler((request, response, authentication) -> response.setStatus(HttpServletResponse.SC_OK))
        );

        return http.build();
    }
}
