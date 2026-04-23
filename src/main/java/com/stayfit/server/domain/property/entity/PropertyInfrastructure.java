package com.stayfit.server.domain.property.entity;


import com.stayfit.server.domain.property.enums.InfraCategory;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PropertyInfrastructure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "place_name")
    private String placeName;

    @Column(name = "distance")
    private Integer distance;

    @Enumerated(EnumType.STRING)
    private InfraCategory category;

    @Setter
    @ManyToOne
    @JoinColumn(name = "property_id")
    private Property property;
}
