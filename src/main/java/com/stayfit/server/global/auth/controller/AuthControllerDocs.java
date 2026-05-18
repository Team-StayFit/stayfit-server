package com.stayfit.server.global.auth.controller;

import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.auth.dto.JWTResponseDTO;
import com.stayfit.server.global.auth.dto.LoginRequestDTO;
import com.stayfit.server.global.auth.dto.RefreshRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "00. Auth-Service", description = "인증 및 토큰 관리 API (소셜 로그인 연동 및 토큰 갱신)\n 이 API는 헤더가 아닌 쿠키를 통해 토큰을 관리합니다. \n http://localhost:8080/oauth2/authorization/google")
public interface AuthControllerDocs {

    @Operation(
            summary = "소셜 로그인 토큰 교환 API by 진현준",
            description = "소셜 로그인 후 쿠키에 담긴 Refresh 토큰을 검증하여 헤더 방식의 Access/Refresh 토큰으로 교환합니다. 기존 쿠키는 삭제됩니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "토큰 교환 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "유효하지 않은 쿠키 또는 인증 실패")
    })
    ApiResponse<JWTResponseDTO.TokenInfo> jwtExchangeApi(
            HttpServletRequest request,
            HttpServletResponse response
    );

    @Operation(
            summary = "토큰 갱신(Refresh) API by 진현준",
            description = "만료된 Access 토큰을 갱신하기 위해 Refresh 토큰을 사용합니다. RTR(Refresh Token Rotation) 방식이 적용되어 신규 Refresh 토큰도 함께 발급됩니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "토큰 재발급 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Refresh 토큰 만료 또는 변조됨")
    })
    ApiResponse<JWTResponseDTO.TokenInfo> jwtRefreshApi(
            @Validated @RequestBody RefreshRequestDTO.Renew dto
    );

    @Operation(
            summary = "로컬 로그인 API by 진현준",
            description = "만료된 Access 토큰을 갱신하기 위해 Refresh 토큰을 사용합니다. RTR(Refresh Token Rotation) 방식이 적용되어 신규 Refresh 토큰도 함께 발급됩니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "토큰 재발급 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Refresh 토큰 만료 또는 변조됨")
    })
    @PostMapping("/login")
    ApiResponse<JWTResponseDTO.TokenInfo> localLogin(
            @Validated @RequestBody LoginRequestDTO.localLogin dto
    );
}
