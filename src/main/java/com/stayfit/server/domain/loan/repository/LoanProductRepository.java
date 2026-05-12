package com.stayfit.server.domain.loan.repository;

import com.stayfit.server.domain.loan.entity.LoanProduct;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanProductRepository extends JpaRepository<LoanProduct, Long>, LoanProductRepositoryCustom {
}
