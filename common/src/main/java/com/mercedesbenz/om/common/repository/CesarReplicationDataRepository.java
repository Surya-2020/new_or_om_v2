package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.CesarData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CesarReplicationDataRepository extends JpaRepository<CesarData, Long> {

}
