package com.mercedesbenz.om.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mercedesbenz.om.common.entity.SteeringCode;

public interface SteeringCodeRepository extends JpaRepository<SteeringCode, Long> {
    boolean existsByCode(String code);
    
    @Query("SELECT s.code FROM SteeringCode s WHERE s.code IN :codes")
    List<String> findMatchingCodes(@Param("codes") List<String> codes);
}
