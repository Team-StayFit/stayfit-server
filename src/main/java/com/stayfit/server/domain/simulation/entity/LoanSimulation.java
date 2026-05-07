package com.stayfit.server.domain.simulation.entity;

import com.stayfit.server.domain.loan.entity.LoanOption;
import com.stayfit.server.domain.loan.entity.LoanProduct;
import com.stayfit.server.domain.property.entity.Property;
import com.stayfit.server.domain.simulation.enums.SimulationType;
import com.stayfit.server.domain.user.entity.User;
import com.stayfit.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LoanSimulation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "simulation_type")
    private SimulationType simulationType;

    @Column(name = "snapshot_apartment_name")
    private String snapshotApartmentName;

    @Column(name = "snapshot_price")
    private Long snapshotPrice;

    @Column(name = "snapshot_income")
    private Long snapshotIncome;

    @Column(name = "snapshot_interest_rate")
    private Double snapshotInterestRate;

    @Column(name = "total_loan_amount")
    private Long totalLoanAmount;

    @Column(name = "monthly_repayment")
    private Long monthlyRepayment;

    // AI 맞춤형 추천 사유
    @Column(name = "recommendation_reason", columnDefinition = "TEXT")
    private String recommendationReason;

    // AI 맞춤형 대출 상품 설명
    @Column(name = "loan_description", columnDefinition = "TEXT")
    private String loanDescription;

    // FK 연결
    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "option_id")
    private LoanOption loanOption;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id")
    private Property property;
}
