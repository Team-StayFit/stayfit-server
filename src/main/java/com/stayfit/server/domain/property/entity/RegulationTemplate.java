package com.stayfit.server.domain.property.entity;

import com.stayfit.server.domain.property.model.PolicyRules;
import com.stayfit.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RegulationTemplate extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "template_name")
    private String templateName; // "투기과열지구", "조정대상지역" 등

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "policy_rules", columnDefinition = "json")
    private PolicyRules policyRules; // 실제 한도, 비율 등 JSON
}
