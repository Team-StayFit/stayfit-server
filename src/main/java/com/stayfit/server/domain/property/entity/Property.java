package com.stayfit.server.domain.property.entity;

import com.stayfit.server.domain.property.enums.PropertyType;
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
public class Property extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "property_type")
    private PropertyType propertyType;

    @Column(name = "username")
    private String name;

    @Column(name = "code")
    private String code;

    // 위도(가로선) y축
    @Column(name = "latitude")
    private Double latitude;

    // 경도(세로선) x축
    @Column(name = "longitude")
    private Double longitude;

    // 상도동 1157-10번지에서 1157
    @Column(name = "bdg_mno")
    private String bdgMno;

    // 상도동 1157-10번지에서 10
    @Column(name = "bdg_sno")
    private String bdgSno;

    @Column(name = "road_address")
    private String roadAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_code_id")
    private AddressCode addressCode;

    @OneToOne(mappedBy = "property", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private PropertyDetail propertyDetail;

    @Builder.Default
    @OneToMany(mappedBy = "property", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PropertyPriceSummary> propertyPriceSummary = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "property", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PropertyInfrastructure> propertyInfrastructures = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "property", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PropertyTransaction> propertyTransactions = new ArrayList<>();

    public void updateRoadAddress(String roadAddress) {
        if (roadAddress != null && !roadAddress.isEmpty()){
            this.roadAddress = roadAddress;
        }
    }

    public void updateLocation(Double latitude, Double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public void setPropertyDetail(PropertyDetail propertyDetail) {
        this.propertyDetail = propertyDetail;
        if (propertyDetail.getProperty() != this) {
            propertyDetail.setProperty(this);
        }
    }

    public void addPropertyPriceSummary(PropertyPriceSummary summary) {
        this.propertyPriceSummary.add(summary);
        if (summary.getProperty() != this) {
            summary.setProperty(this);
        }
    }

    public void addPropertyTransaction(PropertyTransaction propertyTransaction) {
        this.propertyTransactions.add(propertyTransaction);
        if (propertyTransaction.getProperty() != this) {
            propertyTransaction.setProperty(this);
        }
    }

    public void addPropertyInfrastructure(PropertyInfrastructure infrastructure) {
        this.propertyInfrastructures.add(infrastructure);
        if (infrastructure.getProperty() != this) {
            infrastructure.setProperty(this);
        }
    }

    public void setAddressCode(AddressCode addressCode) {
        if (this.addressCode != null) {
            this.addressCode.getProperties().remove(this);
        }

        this.addressCode = addressCode;
        if (addressCode != null) {
            addressCode.getProperties().add(this);
        }
    }
}
