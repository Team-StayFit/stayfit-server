package com.stayfit.server.domain.user.service;

import com.stayfit.server.domain.user.dto.UserReqDTO;
import com.stayfit.server.domain.user.entity.User;
import com.stayfit.server.domain.user.enums.Role;
import com.stayfit.server.domain.user.enums.SocialType;
import com.stayfit.server.domain.user.repository.UserRepository;
import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService extends DefaultOAuth2UserService implements UserDetailsService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Boolean existUser(UserReqDTO.Exist dto) {
        return userRepository.existsByUsername(dto.username());
    }

    @Transactional
    public Long addUser(UserReqDTO.Join dto) {

        if (userRepository.existsByUsername(dto.username())) {
            throw new GeneralException(GeneralErrorCode.USER_ALREADY_EXISTS);
        }

        User user = User.builder()
                .email(dto.email())
                .username(dto.username())
                .password(passwordEncoder.encode(dto.password()))
                .socialType(SocialType.LOCAL)
                .role(Role.USER)
                .build();

        return userRepository.save(user).getId();
    }

    @Transactional
    public Long updateUser(Long userId, UserReqDTO.Update dto) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        // 본인 확인
        if (!user.getUsername().equals(currentUsername)) {
            throw new GeneralException(GeneralErrorCode.FORBIDDEN);
        }

        // 엔티티의 updateUser 메서드가 (username, email)을 인자로 받으므로 이에 맞춤
        user.updateUser(dto.username(), dto.email());

        return user.getId();
    }

    // 자체 로그인
    @Transactional(readOnly = true)
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameAndSocialType(username, SocialType.LOCAL)
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }
}
