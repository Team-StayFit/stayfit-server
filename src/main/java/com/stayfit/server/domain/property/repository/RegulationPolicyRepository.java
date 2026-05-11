package com.stayfit.server.domain.property.repository;

import com.stayfit.server.domain.property.entity.RegulationPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RegulationPolicyRepository extends JpaRepository<RegulationPolicy, Long> {

    /**
     * 구 코드(5자리)를 통해 해당 지역의 규제 정책과 템플릿을 한 번에 조회합니다.
     * fetch join을 사용하여 N+1 문제를 방지합니다.
     */
    @Query("SELECT rp FROM RegulationPolicy rp " +
            "JOIN FETCH rp.template " +
            "WHERE rp.sggCode = :sggCode")
    Optional<RegulationPolicy> findBySggCode(@Param("sggCode") String sggCode);
}
