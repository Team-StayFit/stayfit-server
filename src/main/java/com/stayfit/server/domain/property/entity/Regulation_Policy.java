package com.stayfit.server.domain.property.entity;

import com.stayfit.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Regulation_Policy extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "is_speculative")
    private Boolean isSpeculative;

    @Column(name = "dsr_limit")
    private Double dsr_limit;

    @Column(name = "ltv_limit")
    private Double ltv_limit;

    @Column(name = "apply_date")
    private LocalDate applyDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_code_id")
    private AddressCode addressCode;

}
