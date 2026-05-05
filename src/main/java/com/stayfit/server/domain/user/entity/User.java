package com.stayfit.server.domain.user.entity;

import com.stayfit.server.domain.simulation.entity.LoanSimulation;
import com.stayfit.server.domain.user.enums.Role;
import com.stayfit.server.domain.user.enums.SocialType;
import com.stayfit.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "social_type", length = 20)
    private SocialType socialType;

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    @Column(name = "nickname")
    private String nickname;

    @Column(name = "social_id")
    private String socialId;

    @Column(name = "role")
    @Enumerated(EnumType.STRING)
    private Role role;

    @Column(name = "password")
    private String password;

    // 연관관계 설정
    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private UserFinance userFinance;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LoanSimulation> loanSimulations = new ArrayList<>();

    // 연관관계 편의 메서드
    public void setUserFinance(UserFinance userFinance) {
        this.userFinance = userFinance;
        if (userFinance.getUser() != this) {
            userFinance.setUser(this);
        }
    }

    public void addLoanSimulation(LoanSimulation loanSimulation) {
        this.loanSimulations.add(loanSimulation);
        if (loanSimulation.getUser() != this) {
            loanSimulation.setUser(this);
        }
    }

    public void updateUser(String name, String email) {
        this.nickname = name;
        this.email = email;
    }

    public User updateNickname(String nickname) {
        this.nickname = nickname;
        return this;
    }
}
