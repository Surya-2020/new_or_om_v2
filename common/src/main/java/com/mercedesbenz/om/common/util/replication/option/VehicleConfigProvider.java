package com.mercedesbenz.om.common.util.replication.option;

import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_LANGUAGE;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.util.ConfigurationUtils;
import com.mercedesbenz.om.common.util.MarketUtils;
import com.mercedesbenz.om.common.util.ModelUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;


@Slf4j
@AllArgsConstructor
class VehicleConfigProvider {

  private final CcsService ccsService;

  private static String getTargetMarket(Order order) {
    Brand brand = order.getBrand();
    return !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : MarketUtils.getMarket(DEFAULT_LANGUAGE, brand.getParsedCountryIsoCode(),
        brand.getParsedTargetMarket());
  }

  private static String getRequestDate(Order order) {
    return order.getVehicleContracts()
                .getRequestedDeliveryDateFrom()
                .toString();
  }

  public VehicleConfigDto getConfiguration(Order order) {
    var date = getRequestDate(order);
	var pricingDate = Objects.nonNull(order.getPricingDate()) ? order.getPricingDate().toString() : date;
    var targetMarket = getTargetMarket(order);
    var models = ModelUtils.getModels(order.getBaumuster(), order.getNst());
    log.info("Fetching ccs configuration to enrich added options with category info . . . with configuration date {} , pricing date :{}", date, pricingDate);
    var vehicleId = ConfigurationUtils.buildVehicleIdForVehicleConfigurationEquipment(models, targetMarket , order.getOptions());
    return ccsService.getVehicleConfig(vehicleId, date, pricingDate);
  }

  public VehicleConfigDto getConfigurationForCesar(Order order,
      MasterDataService masterDataService) {
    MasterData portfolio = getPortfolio(order, masterDataService);
    Brand brand = order.getBrand();
    String targetMarket = brand.getTargetMarket();
    String models = ModelUtils.getModels(order.getBaumuster(), order.getNst());
    log.info("Fetching ccs configuration to enrich added options with category info . . .");
    var vehicleId = ConfigurationUtils.buildVehicleIdForVehicleConfigurationEquipment(models, targetMarket , order.getOptions());
    return ccsService.getVehicleConfig(vehicleId,  getConfigurationDateFrom(portfolio),
            getPricingDateFrom(portfolio));
  }

  private static String getPricingDateFrom(MasterData portfolio) {
    return portfolio.getPricingDate()
                    .toString();
  }

  private static String getConfigurationDateFrom(MasterData portfolio) {
    return portfolio.getConfigurationDate()
                    .toString();
  }

  private MasterData getPortfolio(Order order, MasterDataService masterDataService) {
    return masterDataService.findByDealNumber(order.getDealNumber());
  }
}
