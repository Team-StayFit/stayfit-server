package com.stayfit.server.global.auth.service;

import com.stayfit.server.domain.user.entity.User;
import com.stayfit.server.domain.user.enums.Role;
import com.stayfit.server.domain.user.enums.SocialType;
import com.stayfit.server.domain.user.repository.UserRepository;
import com.stayfit.server.global.auth.principal.CustomOAuth2User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PrincipalOAuth2UserService extends DefaultOAuth2UserService {
    private final UserRepository userRepository;

    // 소셜 로그인
    @Transactional
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {

        // 부모 메소드 호출
        OAuth2User oAuth2User = super.loadUser(userRequest);

        // 데이터 제공자 확인
        String registrationId = userRequest.getClientRegistration().getRegistrationId().toUpperCase();

        // 구글 데이터 파싱
        Map<String, Object> attributes = oAuth2User.getAttributes();
        String sub = (String) attributes.get("sub");
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");

        // 시스템 식별자 생성 (Provider_Sub 조합)
        String username = registrationId + "_" + sub;

        // db 조회 및 저장 및 업데이트
        User user = userRepository.findByUsername(username)
                .map(existingUser -> {
                    return existingUser.updateNickname(name);
                })
                .orElseGet(() -> {
                    return User.builder()
                            .username(username)
                            .nickname(name)
                            .email(email)
                            .password("") // 소셜 로그인이라 비번 불필요
                            .role(Role.USER)
                            .socialType(SocialType.valueOf(registrationId.toUpperCase()))
                            .socialId(sub)
                            .build();
                });


        // 시큐리티 세션에 담길 CustomOAuth2User 객체 반환
        return new CustomOAuth2User(
                attributes,
                Collections.singleton(new SimpleGrantedAuthority(user.getRole().name())),
                user.getUsername()
        );
    }
}
