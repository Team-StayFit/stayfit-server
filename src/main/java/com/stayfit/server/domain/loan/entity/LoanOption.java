package com.stayfit.server.domain.loan.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LoanOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "repayment_type")
    private String repaymentType; // 상환 방식

    @Column(name = "rate_type")
    private String rateType; // 금리 유형 (고정/변동)

    @Column(name = "lend_rate_min")
    private Double lendRateMin; // 최저 금리

    @Column(name = "lend_rate_max")
    private Double lend_rate_max; // 최고 금리

    @Column(name = "lend_rate_avg")
    private Double lendRateAvg; // 평균 금리

    @Column(name = "mortgage_type")
    private String mortgageType; // 담보 유형 (전세일 땐 null)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private LoanProduct loanProduct;
}
