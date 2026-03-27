package com.stayfit.server.domain.property.repository;

import com.stayfit.server.domain.property.entity.AddressCode;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressCodeRepository extends JpaRepository<AddressCode, String> {
}
