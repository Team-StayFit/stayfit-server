package com.stayfit.server.domain.simulation.repository;

import com.stayfit.server.domain.simulation.entity.LoanSimulation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanSimulationRepository extends JpaRepository<LoanSimulation, Long> {
}
