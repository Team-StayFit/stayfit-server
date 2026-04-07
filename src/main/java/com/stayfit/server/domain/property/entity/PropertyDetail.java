package com.stayfit.server.domain.property.entity;

import com.stayfit.server.global.entity.BaseEntity;
import com.stayfit.server.infrastructure.openapi.dto.apt_detail.AptDetailResponse;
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

    @Column(name = "area_60_count")
    private Integer area60Count;

    @Column(name = "area_85_count")
    private Integer area85Count;

    @Column(name = "area_135_count")
    private Integer area135Count;

    @Column(name = "area_over_135_count")
    private Integer areaOver135Count;

    @Column(name = "build_date")
    private LocalDate buildDate;

    @Setter
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "property_id")
    private Property property;

    public void updateExtraDetails(AptDetailResponse.AptDetailItem item) {
        if (item == null) return;

        this.parkingAbove = item.getKaptdPcnt() != null ? item.getKaptdPcnt() : 0;
        this.parkingUnder = item.getKaptdPcntu() != null ? item.getKaptdPcntu() : 0;
    }
}
