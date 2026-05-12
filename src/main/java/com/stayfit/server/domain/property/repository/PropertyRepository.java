package com.stayfit.server.domain.property.repository;

import com.stayfit.server.domain.property.entity.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long>, PropertyRepositoryCustom {
    boolean existsByCode(String Code);

    Optional<Property> findByCode(String code);

    List<Property> findAllByRoadAddressIsNotNullAndLatitudeIsNull();

    List<Property> findAllByLatitudeIsNotNullAndLongitudeIsNotNull();

    @Query("SELECT p FROM Property p WHERE p.roadAddress LIKE %:roadNamePart%")
    List<Property>findByRoadAddressPart(@Param("roadNamePart") String roadNamePart);
}
