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
public class PropertyDetail extends BaseEntity {

    @Id
    private Long id;

    @Column(name = "total_households")
    private Integer totalHouseHolds;

    @Column(name = "constructor")
    private String constructor;

    @Column(name = "parking_above")
    private Integer parkingAbove;

    @Column(name = "parking_under")
    private Integer parkingUnder;

    @Column(name = "build_date")
    private LocalDate buildDate;

    @Column(name = "exclusive_area")
    private Double exclusiveArea;

    @Setter
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "property_id")
    private Property property;
}
