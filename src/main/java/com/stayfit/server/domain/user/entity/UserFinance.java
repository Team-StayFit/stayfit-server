package com.stayfit.server.domain.user.entity;

import com.stayfit.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UserFinance extends BaseEntity {

    @Id
    @Column(name = "user_id")
    private Long id;

    @Builder.Default
    @Column(name = "capital")
    private Long capital=0L;

    @Builder.Default
    @Column(name = "annual_income")
    private Long annualIncome=0L;

    @Builder.Default
    @Column(name = "debt_repayment")
    private Long debtRepayment=0L;

    // 연관관계 설정
    @Setter
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;


    // 재무 정보 업데이트 메서드
    public void updateFinanceInfo(Long capital, Long annualIncome, Long debtRepayment) {
        if (capital != null) {
            this.capital = capital;
        }
        if (annualIncome != null) {
            this.annualIncome = annualIncome;
        }
        if (debtRepayment != null) {
            this.debtRepayment = debtRepayment;
        }
    }
}
