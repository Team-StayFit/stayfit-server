package com.stayfit.server.domain.user.controller;

import com.stayfit.server.domain.user.dto.UserReqDTO;
import com.stayfit.server.domain.user.dto.UserResponseDTO;
import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.auth.principal.PrincipalDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@Tag(name = "00. User-Service", description = "회원 가입, 수정 및 정보 관리 API")
public interface UserControllerDocs {

    @Operation(
            summary = "아이디 중복 확인 API by 진현준",
            description = "입력한 아이디(이메일 등)가 이미 존재하는지 확인합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "성공 (true: 존재함, false: 사용 가능)")
    })
    ApiResponse<Boolean> checkUserExists(@Valid @RequestBody UserReqDTO.Exist dto);

    @Operation(
            summary = "회원 가입 API by 진현준",
            description = "StayFit 서비스의 새로운 회원을 등록합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "회원가입 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "입력값 검증 실패")
    })
    ApiResponse<Map<String, Long>> join(@Valid @RequestBody UserReqDTO.Join dto);

    @Operation(
            summary = "내 정보 수정 API by 진현준",
            description = "로그인한 유저의 정보를 수정합니다. (비밀번호, 닉네임 등)"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공")
    })
    ApiResponse<Map<String, Long>> updateUserInfo(
            @Parameter(hidden = true) @AuthenticationPrincipal PrincipalDetails principal,
            @Valid @RequestBody UserReqDTO.Update dto
    );

    @Operation(
            summary = "내 정보 조회 API by 진현준",
            description = "현재 로그인된 유저의 프로필 및 상세 정보를 조회합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공")
    })
    ApiResponse<UserResponseDTO.Detail> getMyInfo(
            @Parameter(hidden = true) @AuthenticationPrincipal PrincipalDetails principal
    );

    @Operation(
            summary = "회원 탈퇴 API by 진현준",
            description = "StayFit 서비스에서 회원 탈퇴를 진행합니다. (소프트 삭제 권장)"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "탈퇴 처리 완료")
    })
    ApiResponse<UserResponseDTO.DeleteResult> deleteMe(
            @Parameter(hidden = true) @AuthenticationPrincipal PrincipalDetails principal
    );
}
