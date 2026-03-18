package com.mercedesbenz.om.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mercedesbenz.om.common.entity.TransportationCost;

public interface TransportationCostRepository extends JpaRepository<TransportationCost, Long> {

	List<TransportationCost> findAllByBrand_IdAndActiveTrue(Long brandId);
	boolean existsByRangeAndActiveTrue(String range);
	TransportationCost findByRangeAndActiveTrue(String range);
	boolean existsByRangeAndActiveTrueAndIdNot(String range, long id);

}
