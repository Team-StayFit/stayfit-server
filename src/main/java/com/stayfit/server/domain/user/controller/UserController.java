package com.stayfit.server.domain.user.controller;

import com.stayfit.server.domain.user.dto.UserReqDTO;
import com.stayfit.server.domain.user.dto.UserResponseDTO;
import com.stayfit.server.domain.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 1. 아이디 중복 확인
     * POST /api/v1/users/exists
     */
    @PostMapping("/exists")
    public ResponseEntity<Boolean> checkUserExists(
            @Valid @RequestBody UserReqDTO.Exist dto
    ) {
        return ResponseEntity.ok(userService.existUser(dto));
    }

    /**
     * 2. 회원 가입
     * POST /api/v1/users
     */
    @PostMapping
    public ResponseEntity<Map<String, Long>> join(
            @Valid @RequestBody UserReqDTO.Join dto
    ) {
        Long id = userService.addUser(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Collections.singletonMap("userEntityId", id));
    }

    /**
     * 3. 회원 정보 수정(자체 로그인)
     * PATCH /api/v1/users/{userId}
     */
    @PatchMapping("/{userId}")
    public ResponseEntity<Map<String, Long>> updateUserInfo(
            @PathVariable Long userId,
            @Valid @RequestBody UserReqDTO.Update dto
    ) {
        Long id = userService.updateUser(userId, dto);
        return ResponseEntity.ok(Collections.singletonMap("userEntityId", id));
    }

    /**
     * 4. 내 정보 조회
     * GET /api/v1/users/me
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO.Detail> getMyInfo() {
        return ResponseEntity.ok(userService.readUser());
    }

    /**
     * 5. 회원 탈퇴
     * DELETE /api/v1/users/me
     */
    @DeleteMapping("/me")
    public ResponseEntity<UserResponseDTO.DeleteResult> deleteMe() {
        // 경로 변수나 DTO 없이 토큰 정보를 통해 본인을 안전하게 삭제
        return ResponseEntity.ok(userService.deleteUser());
    }
}
