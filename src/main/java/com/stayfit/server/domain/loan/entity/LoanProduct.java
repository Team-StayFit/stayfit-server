package com.stayfit.server.domain.loan.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LoanProduct {

    @Id
    @Column(name = "product_id")
    private String id; // 상품 고유 코드

    @Column(name = "loan_type")
    private String loanType; // 전세, 주택담보 등

    @Column(name = "kor_co_nm")
    private String bankName;

    @Column(name = "fin_prdt_nm")
    private String productName;

    @Column(name = "lend_rate_min")
    private Double lendRateMin;

    @Column(name = "lend_rate_max")
    private Double lendRateMax;

    @Column(name = "lend_rate_avg")
    private Double lendRateAvg;

    @Column(name = "rpay_type_nm")
    private String repaymentType;

    @Column(name = "loan_lmt")
    private Long loanLimit;

}
