package com.mercedesbenz.om.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mercedesbenz.om.common.entity.FailureCesarResponse;

@Repository
public interface CesarResponseFailureRepository extends JpaRepository<FailureCesarResponse, Long> {

}
