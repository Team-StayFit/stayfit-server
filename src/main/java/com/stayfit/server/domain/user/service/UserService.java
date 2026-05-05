package com.stayfit.server.domain.user.service;

import com.stayfit.server.domain.user.dto.UserReqDTO;
import com.stayfit.server.domain.user.dto.UserResponseDTO;
import com.stayfit.server.domain.user.entity.User;
import com.stayfit.server.domain.user.enums.Role;
import com.stayfit.server.domain.user.enums.SocialType;
import com.stayfit.server.domain.user.repository.UserRepository;
import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import com.stayfit.server.global.auth.jwt.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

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
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        // 본인 확인
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new GeneralException(GeneralErrorCode.FORBIDDEN);
        }

        // 엔티티의 updateUser 메서드가 (nickname, email)을 인자로 받으므로 이에 맞춤
        user.updateUser(dto.nickname(), dto.email());

        return user.getId();
    }

    // 유저 정보 조회
    @Transactional(readOnly = true)
    public UserResponseDTO.Detail readUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("존재하지 않는 사용자입니다."));

        return UserResponseDTO.Detail.builder()
                .username(user.getUsername())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .build();

    }

    // 유저 삭제
    @Transactional
    public UserResponseDTO.DeleteResult deleteUser() { // 이 이름이 정확해야 합니다!
        // 현재 인증된 유저 정보 추출
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        // 유저 존재 여부 확인 후 삭제
        if (!userRepository.existsByUsername(username)) {
            throw new NoSuchElementException("삭제할 유저를 찾을 수 없습니다.");
        }

        userRepository.deleteByUsername(username);

        // 화이트리스트 방식으로 관리되는 Refresh 토큰도 함께 제거
        jwtService.removeRefreshUser(username);

        // 삭제 결과 반환
        return UserResponseDTO.DeleteResult.builder()
                .username(username)
                .message("회원 탈퇴가 성공적으로 처리되었습니다.")
                .deletedAt(LocalDateTime.now())
                .build();
    }
}
