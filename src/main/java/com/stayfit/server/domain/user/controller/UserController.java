package com.stayfit.server.domain.user.controller;

import com.stayfit.server.domain.user.dto.UserReqDTO;
import com.stayfit.server.domain.user.dto.UserResponseDTO;
import com.stayfit.server.domain.user.service.UserService;
import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.apiPayload.code.GeneralSuccessCode;
import com.stayfit.server.global.auth.principal.PrincipalDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController implements UserControllerDocs {

    private final UserService userService;

    /**
     * 1. 아이디 중복 확인
     * POST /api/v1/users/exists
     */
    @Override
    @PostMapping("/exists")
    public ApiResponse<Boolean> checkUserExists(
            @Valid @RequestBody UserReqDTO.Exist dto
    ) {
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, userService.existUser(dto));
    }

    /**
     * 2. 회원 가입
     * POST /api/v1/users
     */
    @Override
    @PostMapping
    public ApiResponse<Map<String, Long>> join(
            @Valid @RequestBody UserReqDTO.Join dto
    ) {
        Long id = userService.addUser(dto);

        return ApiResponse.onSuccess(GeneralSuccessCode.CREATED, Collections.singletonMap("userEntityId", id));
    }

    /**
     * 3. 회원 정보 수정(자체 로그인)
     * PATCH /api/v1/users/{userId}
     */
    @Override
    @PatchMapping("/me")
    public ApiResponse<Map<String, Long>> updateUserInfo(
            @AuthenticationPrincipal PrincipalDetails principal,
            @Valid @RequestBody UserReqDTO.Update dto
    ) {
        Long id = userService.updateUser(principal.getUserId(), dto);
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, Collections.singletonMap("userEntityId", id));
    }

    /**
     * 4. 내 정보 조회
     * GET /api/v1/users/me
     */
    @Override
    @GetMapping("/me")
    public ApiResponse<UserResponseDTO.Detail> getMyInfo(
            @AuthenticationPrincipal PrincipalDetails principal
    ) {
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, userService.readUser(principal.getUserId()));
    }

    /**
     * 5. 회원 탈퇴
     * DELETE /api/v1/users/me
     */
    @Override
    @DeleteMapping("/me")
    public ApiResponse<UserResponseDTO.DeleteResult> deleteMe(
            @AuthenticationPrincipal PrincipalDetails principal
    ) {
        return ApiResponse.onSuccess(GeneralSuccessCode.OK, userService.deleteUser(principal.getUserId()));
    }
}
