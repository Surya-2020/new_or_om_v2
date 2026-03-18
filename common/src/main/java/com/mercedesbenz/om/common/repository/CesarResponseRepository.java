package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.CesarReplyData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CesarResponseRepository extends JpaRepository<CesarReplyData, Long>{

}
