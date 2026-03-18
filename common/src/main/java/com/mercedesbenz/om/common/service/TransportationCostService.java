package com.mercedesbenz.om.common.service;

import java.util.List;

import com.mercedesbenz.om.common.entity.TransportationCost;

public interface TransportationCostService {

	List<TransportationCost> getAll(Long brandId);

	List<Long> deleteByIds(List<Long> ids);

	TransportationCost create(TransportationCost transportationCost);
	
	TransportationCost update(long id, TransportationCost transportationCost);
	

}
