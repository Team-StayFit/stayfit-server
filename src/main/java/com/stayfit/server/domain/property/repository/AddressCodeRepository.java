package com.stayfit.server.domain.property.repository;

import com.stayfit.server.domain.property.entity.AddressCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AddressCodeRepository extends JpaRepository<AddressCode, String> {

    // 서울(11) 지역이면서, 앞 5자리 시군구 코드만 중복 없이 추출
    @Query("SELECT DISTINCT SUBSTRING(a.id, 1, 5) FROM AddressCode a WHERE a.id LIKE '11%'")
    List<String> findDistinctSggCodes();
}
