package com.mercedesbenz.om.common.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mercedesbenz.om.common.entity.BulkOrderMaster;

public interface BulkOrderMasterRepository  extends JpaRepository<BulkOrderMaster, Long>{


    Optional<BulkOrderMaster> findByBrandIdAndIsActiveTrue(Long brandId);


    @Query("SELECT b FROM BulkOrderMaster b WHERE b.brand.id = :brandId and isActive=true")
	BulkOrderMaster getBulkOrderMasterFromBrandId(@Param("brandId") Long brandId);


	boolean existsByIdAndIsActiveTrue(Long masterId);
   

}
