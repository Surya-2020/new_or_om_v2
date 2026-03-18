package com.mercedesbenz.om.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mercedesbenz.om.common.entity.FailureCesarReplication;

@Repository
public interface CesarReplicationFailureRepository extends JpaRepository<FailureCesarReplication, Long> {

}
