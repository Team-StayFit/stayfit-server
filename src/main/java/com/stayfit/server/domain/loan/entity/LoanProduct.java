package com.stayfit.server.domain.loan.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LoanProduct {

    @Id
    @Column(name = "product_id") // fin_prdt_cd (상품 고유 코드)
    private String id;

    @Column(name = "loan_type", nullable = false)
    private String loanType; // DEPOSIT(전세), MORTGAGE(주담대) 구분용

    @Column(name = "fin_co_no")
    private String financeCompanyNo; // 금융회사 코드

    @Column(name = "bank_name") // kor_co_nm (금융회사 명)
    private String bankName;

    @Column(name = "product_name") // fin_prdt_nm (금융 상품명)
    private String productName;

    @Column(name = "loan_limit", length = 1000) // loan_lmt (대출 한도)
    private String loanLimit;

    @Column(name = "dcls_month")
    private String dclsStartDay; // 공시 제출월 [YYYYMM]

    @Column(name = "dcls_end_day")
    private String dclsEndDay; // 공시 종료일 [YYYYMM]

    @Builder.Default
    @OneToMany(mappedBy = "loanProduct", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LoanOption> options = new ArrayList<>();

}
