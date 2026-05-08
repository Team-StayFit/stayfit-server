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
    private Long capital = 0L; // 보유 자본

    @Builder.Default
    @Column(name = "annual_income")
    private Long annualIncome = 0L; // 연 소득

    @Builder.Default
    @Column(name = "total_debt_amount")
    private Long totalDebtAmount = 0L; // 총 부채 원금 (만기일시상환 등 고려)

    @Builder.Default
    @Column(name = "monthly_repayment")
    private Long monthlyRepayment = 0L; // 매월 원리금 상환액

    @Builder.Default
    @Column(name = "is_home_owner")
    private Boolean isHomeOwner = false; // 주택 보유 여부 (세금 및 규제 계산용)

    // 연관관계 설정
    @Setter
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;


    // 재무 정보 업데이트 메서드
    public void updateFinanceInfo(Long capital, Long annualIncome, Long totalDebtAmount, Long monthlyRepayment, Boolean isHomeOwner) {
        if (capital != null) {
            this.capital = capital;
        }
        if (annualIncome != null) {
            this.annualIncome = annualIncome;
        }
        if (totalDebtAmount != null) {
            this.totalDebtAmount = totalDebtAmount;
        }
        if (monthlyRepayment != null) {
            this.monthlyRepayment = monthlyRepayment;
        }
        if (isHomeOwner != null) {
            this.isHomeOwner = isHomeOwner;
        }
    }
}
