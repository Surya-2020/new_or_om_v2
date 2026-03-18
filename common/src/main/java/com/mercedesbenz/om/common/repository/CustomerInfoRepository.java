package com.mercedesbenz.om.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.mercedesbenz.om.common.entity.CustomerInfo;

public interface CustomerInfoRepository extends JpaRepository<CustomerInfo, Long> {

	@Query("SELECT c FROM CustomerInfo c WHERE c.brand.id = :brandId")
	public CustomerInfo findByBrandId(long brandId);
}
