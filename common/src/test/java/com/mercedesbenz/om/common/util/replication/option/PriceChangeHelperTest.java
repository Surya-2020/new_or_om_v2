package com.mercedesbenz.om.common.util.replication.option;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mercedesbenz.om.common.dto.ConfigurationInfo;
import com.mercedesbenz.om.common.dto.Options;
import com.mercedesbenz.om.common.dto.PricingData;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PriceChangeHelperTest {

  private static final String COMMISSION_NUMBER = "123";
  private static final String BRAND_NAME = "TEST";

  @Test
  void should_checkIsPriceNotChange() {
    // given
    Order order = getOrder();
    List<Options> optionsList = List.of(getOptionsFor("123", 9.0),
        getOptionsFor("456", 4.0));
    ConfigurationInfo configurationInfo = getConfigurationInfoFor(10.0, optionsList);
    PricingData pricingData = getPricingDataFor(33.0);

    // when
    boolean result = PriceChangeHelper.priceChangeOccurred(order, configurationInfo, pricingData);

    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsPriceChangeBecauseOfOptionsPriceChangeDifference() {
    // given
    Order order = getOrder();
    List<Options> optionsList = List.of(getOptionsFor("123", 9.0),
        getOptionsFor("456", 5.0));
    ConfigurationInfo configurationInfo = getConfigurationInfoFor(10.0, optionsList);
    PricingData pricingData = getPricingDataFor(33.0);

    // when
    boolean result = PriceChangeHelper.priceChangeOccurred(order, configurationInfo, pricingData);

    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsPriceChangeBecauseOfBaseVehiclePriceDifference() {
    // given
    Order order = getOrder();
    List<Options> optionsList = List.of(getOptionsFor("123", 9.0),
        getOptionsFor("456", 4.0));
    ConfigurationInfo configurationInfo = getConfigurationInfoFor(12.0, optionsList);
    PricingData pricingData = getPricingDataFor(33.0);

    // when
    boolean result = PriceChangeHelper.priceChangeOccurred(order, configurationInfo, pricingData);

    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsPriceChangeBecauseOfTotalVehiclePriceDifference() {
    // given
    Order order = getOrder();
    List<Options> optionsList = List.of(getOptionsFor("123", 9.0),
        getOptionsFor("456", 4.0));
    ConfigurationInfo configurationInfo = getConfigurationInfoFor(10.0, optionsList);
    PricingData pricingData = getPricingDataFor(37.0);

    // when
    boolean result = PriceChangeHelper.priceChangeOccurred(order, configurationInfo, pricingData);

    // then
    assertTrue(result);
  }

  private static ConfigurationInfo getConfigurationInfoFor(Double baumusterPrice,
      List<Options> optionsList) {
    return ConfigurationInfo.builder()
                            .baumusterPrice(baumusterPrice)
                            .options(optionsList)
                            .build();
  }

  private static Options getOptionsFor(String number, double optionCodePrice) {
    return Options.builder()
                  .optionCode(number)
                  .optionCodePrice(optionCodePrice)
                  .build();
  }

  private static PricingData getPricingDataFor(Double listPriceVehicle) {
    return PricingData.builder()
                      .listPriceVehicle(listPriceVehicle)
                      .build();
  }


  private static Order getOrder() {
    return getOrderFor(Brand.builder()
                            .name(BRAND_NAME)
                            .build());
  }

  private static Order getOrderFor(Brand brand) {
    return Order.builder()
                .number(COMMISSION_NUMBER)
                .brand(brand)
                .approvedConfig(getVehicleConfiguration())
                .vehicleConfiguration(getVehicleConfiguration())
                .baseVehiclePrice(BigDecimal.TEN)
                .totalVehiclePrice(33.0)
                .build();
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments = new ArrayList<>();
    vehicleConfigurationEquipments.add(getVehicleConfigurationEquipment("123", 9.0));
    vehicleConfigurationEquipments.add(getVehicleConfigurationEquipment("456", 4.0));
    return VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(vehicleConfigurationEquipments)
        .build();
  }

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipment(
      String code,
      Double netPrice
  ) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .codeType("1")
                                           .code(code)
                                           .priceInformation(getPriceInformationFor(netPrice))
                                           .build();
  }

  private static PriceInformationDto getPriceInformationFor(Double netPrice) {
    return PriceInformationDto.builder()
                              .netPrice(netPrice)
                              .build();
  }
}
