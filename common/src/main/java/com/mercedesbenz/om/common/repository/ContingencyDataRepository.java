package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.ContingencyData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContingencyDataRepository extends JpaRepository<ContingencyData, Long> {

  boolean existsByDealNumber(String dealNumber);
}
