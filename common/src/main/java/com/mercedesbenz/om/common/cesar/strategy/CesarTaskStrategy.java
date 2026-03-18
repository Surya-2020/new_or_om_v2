package com.mercedesbenz.om.common.cesar.strategy;

import java.util.List;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.MarketType;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.util.replication.option.OrderOptionUpdateTask;

public interface CesarTaskStrategy {

	OrderOptionUpdateTask createOptionUpdateTask(Order order, List<String> listOfCesarCodes,
			OrderReplication cesarReplicationDto, MasterDataService masterDataService);
	
	MarketType getMarket();
}
