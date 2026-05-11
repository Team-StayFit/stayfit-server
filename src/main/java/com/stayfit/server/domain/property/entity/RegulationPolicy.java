package com.stayfit.server.domain.property.entity;

import com.stayfit.server.domain.property.model.PolicyRules;
import com.stayfit.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;

@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RegulationPolicy extends BaseEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sgg_code", length = 5)
    private String sggCode; // "11680" (강남구)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    private RegulationTemplate template;

    @Column(name = "is_land_permit_area")
    private Boolean isLandPermitArea; // 토지거래허가구역 여부 (갭투자 차단용 플래그)
}
