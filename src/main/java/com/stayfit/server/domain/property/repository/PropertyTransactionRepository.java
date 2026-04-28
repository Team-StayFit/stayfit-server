package com.stayfit.server.domain.property.repository;

import com.stayfit.server.domain.property.entity.PropertyTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyTransactionRepository extends JpaRepository<PropertyTransaction, Long> {
    boolean existsByUniqueKey(String uniqueKey);
}
