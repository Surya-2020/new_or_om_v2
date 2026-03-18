package com.mercedesbenz.om.common.util.replication.option;

import java.util.List;

import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.cesar.strategy.CesarTaskStrategy;
import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.MarketType;
import com.mercedesbenz.om.common.service.MasterDataService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MocDirectSalesStrategy implements CesarTaskStrategy {

	@Override
	public OrderOptionUpdateTask createOptionUpdateTask(Order order, List<String> listOfCesarCodes,
			OrderReplication cesarReplicationDto, MasterDataService masterDataService) {
		return new CesarOptionUpdaterTask(order, listOfCesarCodes, cesarReplicationDto, masterDataService);
	}

	@Override
	public MarketType getMarket() {
		return MarketType.MOC_DIRECT_SALES;
	}
}
