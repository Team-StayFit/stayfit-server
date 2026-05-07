package com.stayfit.server.domain.user.service;

import com.stayfit.server.domain.user.dto.UserReqDTO;
import com.stayfit.server.domain.user.dto.UserResponseDTO;
import com.stayfit.server.domain.user.entity.User;
import com.stayfit.server.domain.user.enums.Role;
import com.stayfit.server.domain.user.enums.SocialType;
import com.stayfit.server.domain.user.repository.UserRepository;
import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import com.stayfit.server.global.auth.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JwtService jwtService;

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

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        // 본인 확인 (소셜 유저의 비밀번호 변경 방지 등)
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new GeneralException(GeneralErrorCode.FORBIDDEN);
        }

        user.updateUser(dto.nickname(), dto.email());

        return user.getId();
    }

    // 유저 정보 조회
    @Transactional(readOnly = true)
    public UserResponseDTO.Detail readUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        return UserResponseDTO.Detail.builder()
                .username(user.getUsername())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .build();
    }

    // 유저 삭제
    @Transactional
    public UserResponseDTO.DeleteResult deleteUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        String deletedUsername = user.getUsername();

        // 1. 유저 삭제 (deleteByUsername 보다 엔티티 직접 삭제나 deleteById가 성능상 더 좋습니다)
        userRepository.delete(user);

        // 2. 화이트리스트 Refresh 토큰도 함께 제거 (userId 기반)
        jwtService.removeRefreshUser(userId);

        // 삭제 결과 반환
        return UserResponseDTO.DeleteResult.builder()
                .username(deletedUsername)
                .message("회원 탈퇴가 성공적으로 처리되었습니다.")
                .deletedAt(LocalDateTime.now())
                .build();
    }
}
