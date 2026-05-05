package com.stayfit.server.global.auth.jwt.entity;

import com.stayfit.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED) // 기본 생성자 접근 제어
@AllArgsConstructor
public class RefreshToken extends BaseEntity { // BaseEntity 상속으로 createdDate 등 자동 관리

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false, length = 512)
    private String token;

    @Column(nullable = false)
    private String expiration;

    // 필요 시 토큰 갱신 메서드
    public void updateToken(String newToken, String expiration) {
        this.token = newToken;
        this.expiration = expiration;
    }
}
