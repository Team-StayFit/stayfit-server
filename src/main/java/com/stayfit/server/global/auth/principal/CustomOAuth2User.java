package com.stayfit.server.global.auth.principal;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Map;

public class CustomOAuth2User implements OAuth2User {

    private final Map<String, Object> attributes;
    private final Collection<? extends GrantedAuthority> authorities;
    private final String username; // 시스템 고유 식별자 (GOOGLE_번호)

    public CustomOAuth2User(Map<String, Object> attributes,
                            Collection<? extends GrantedAuthority> authorities,
                            String username) {
        this.attributes = attributes;
        this.authorities = authorities;
        this.username = username;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /**
     * SecurityContext에서 꺼내 쓸 시스템 식별자 반환
     */
    @Override
    public String getName() {
        return username;
    }
}
