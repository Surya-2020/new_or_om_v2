package com.mercedesbenz.om.common.service.impl;

import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;

import com.mercedesbenz.om.common.cesar.strategy.CesarTaskStrategy;
import com.mercedesbenz.om.common.dto.Options;
import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.rpa.AfabDataReplicationDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.MarketType;
import com.mercedesbenz.om.common.exception.DataValidationException;
import com.mercedesbenz.om.common.order.option.OptionPicker;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.DcReplicationObtainedOptions;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.OrderOptionsUpdateService;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import com.mercedesbenz.om.common.util.replication.option.OrderOptionTaskFactory;
import com.mercedesbenz.om.common.util.replication.option.OrderOptionUpdateTask;

import jakarta.annotation.PostConstruct;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderOptionsUpdateServiceImpl implements OrderOptionsUpdateService {

  private final SteeringCodeService steeringCodeService;
  private final CcsService ccsService;
  private final MasterDataService masterDataService;
  private final List<CesarTaskStrategy> cesarStrategiesList;
  private Map<MarketType, CesarTaskStrategy> cesarStrategies;

  
  @PostConstruct
  public void init() {
		this.cesarStrategies = cesarStrategiesList.stream()
				.collect(Collectors.toMap(CesarTaskStrategy::getMarket, Function.identity()));
  }
	
	
  private static List<String> mapRetrievedListOfAfabCodes(AfabDataReplicationDto retrievedData) {
    return emptyIfNull(retrievedData.getCodes()).stream()
                                                .filter(StringUtils::isNotBlank)
                                                .toList();
  }

  private static void logSuccess(Order order) {
    log.info("Order with commissionNumber={}, options update is complete.", order.getNumber());
  }

  @Override
  public void updateOptions(Order order,
      DcReplicationObtainedOptions dcReplicationObtainedOptions) {
    OrderOptionUpdateTask task = OrderOptionTaskFactory.createVandcOrderOptionUpdateTask(
        order,
        dcReplicationObtainedOptions.getOptionCodes(),
        dcReplicationObtainedOptions.getColor()
                                    .orElseThrow(
                                        () -> new DataValidationException("Color is missing")));
    task.executeWith(steeringCodeService, ccsService);
    logSuccess(order);
  }

  @Override
  public void updateOptions(Order order, AfabDataReplicationDto replicationDto) {
    List<String> listOfAfabCodes = mapRetrievedListOfAfabCodes(replicationDto);
    OrderOptionUpdateTask task = OrderOptionTaskFactory.createAfabOrderOptionUpdateTask(order,
        listOfAfabCodes);
    task.executeWith(steeringCodeService, ccsService);
    logSuccess(order);
  }

  @Override
  public void updateOptions(Order order, OrderReplication cesarReplicationDto) {
	var marketType=determineMarketType(order.getBrand());
	log.info("Cesar MarketType : {}", marketType);
	var cesarStrategy=cesarStrategies.get(marketType);;
	OrderOptionUpdateTask task = cesarStrategy.createOptionUpdateTask(order, retrieveAllCesarOptionCodes(cesarReplicationDto), cesarReplicationDto, masterDataService);
/*    OrderOptionUpdateTask task = OrderOptionTaskFactory.createCesarOrderOptionUpdateTask(order,
        retrieveAllCesarOptionCodes(cesarReplicationDto), cesarReplicationDto, masterDataService);
*/
    task.executeWith(steeringCodeService, ccsService);
    logSuccess(order);

  }
  
	private MarketType determineMarketType(Brand brand) {	
		if(brand .isOrganizationLevelEs()) 
			return MarketType.MOC_RENTAL;	
		else 
			return MarketType.MOC_DIRECT_SALES;
		
}


  private List<String> retrieveAllCesarOptionCodes(OrderReplication cesarReplicationDto) {
    if (Objects.nonNull(cesarReplicationDto.getConfigurationInfo())) {
      return emptyIfNull(cesarReplicationDto.getConfigurationInfo()
                                            .getOptions()).stream()
    		                                              .filter(Objects::nonNull)
    		                                              .filter(code-> !OptionPicker.isColor(code.getOptionCodeType()))
                                                          .map(Options::getOptionCode)
                                                          .filter(StringUtils::isNotBlank)
                                                          .toList();
    }
    return Collections.emptyList();
  }




}
