package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.SystemStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.ZonedDateTime;
import java.util.List;


public interface SystemStatusRepository extends JpaRepository<SystemStatus, Long> {

    List<SystemStatus> findByEndDatetimeGreaterThanEqualOrderByStartDatetimeAsc(ZonedDateTime now);
}
