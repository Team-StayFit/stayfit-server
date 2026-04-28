package com.stayfit.server.domain.property.entity;

import com.stayfit.server.domain.property.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PropertyTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "unique_key", nullable = false)
    private String uniqueKey;

    @Column(name = "exclusive_area")
    private Double exclusiveArea; // 전용면적

    @Column(name = "price", nullable = false)
    private Long price; // 매매가 또는 보증금

    @Column(name = "monthly_rent", nullable = false)
    private Long monthlyRent; // 월세 (monthlyRent, 매매/전세는 0)

    @Column(name = "floor", nullable = false)
    private Integer floor; // 층수 (floor)

    @Column(name = "deal_date", nullable = false)
    private LocalDate dealDate; // 계약일 (dealYear + dealMonth + dealDay 조합)

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType type; // TRADING, LEASE, RENT

    @Column(name = "apt_seq")
    private String aptSeq; // 국토부 아파트 고유번호 (매칭 보조용)

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id")
    private Property property;
}
