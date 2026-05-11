package com.stayfit.server.domain.property.entity;

import com.stayfit.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AddressCode extends BaseEntity {

    @Id
    @Column(name = "id", length = 10)
    private String id;

    // 시, 도
    @Column(name = "sido_name")
    private String sidoName;

    // 시 군 구
    @Column(name = "sgg_name")
    private String sggName;

    // 읍 면 동
    @Column(name = "umd_name")
    private String umdName;

    @OneToMany(mappedBy = "addressCode", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Property> properties = new ArrayList<>();

//    @OneToMany(mappedBy = "addressCode", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
//    @Builder.Default
//    private List<RegulationPolicy> regulationPolicies = new ArrayList<>();
}
