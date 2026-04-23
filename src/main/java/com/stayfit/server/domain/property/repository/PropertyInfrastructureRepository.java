package com.stayfit.server.domain.property.repository;

import com.stayfit.server.domain.property.entity.Property;
import com.stayfit.server.domain.property.entity.PropertyInfrastructure;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyInfrastructureRepository extends JpaRepository<PropertyInfrastructure, Long> {
    void deleteAllByProperty(Property property);
}
