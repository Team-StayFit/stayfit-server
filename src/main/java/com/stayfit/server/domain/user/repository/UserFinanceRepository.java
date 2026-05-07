package com.stayfit.server.domain.user.repository;

import com.stayfit.server.domain.user.entity.UserFinance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserFinanceRepository extends JpaRepository<UserFinance, Long> {
}
