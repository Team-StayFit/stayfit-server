package com.stayfit.server.domain.loan.repository;

import com.stayfit.server.domain.loan.entity.LoanOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LoanOptionRepository extends JpaRepository<LoanOption, Long> {

    // 시뮬레이션에 필요한 금리(Option)와 상품한도(Product)를 한 번에 조회
    @Query("SELECT lo FROM LoanOption lo " +
            "JOIN FETCH lo.loanProduct " +
            "WHERE lo.id = :id")
    Optional<LoanOption> findByIdWithProduct(@Param("id") Long id);
}
