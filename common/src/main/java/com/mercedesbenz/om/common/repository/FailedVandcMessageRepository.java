package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.FailedVandcMessage;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.ZonedDateTime;

public interface FailedVandcMessageRepository extends
    JpaRepository<FailedVandcMessage, Long> {
    @Modifying
    @Transactional
    @Query(value = "delete from order_management.failed_vandc_message f where f.created_date < :date",
    nativeQuery = true)
    int deleteByCreatedDateBefore(@Param("date") ZonedDateTime date);
}
