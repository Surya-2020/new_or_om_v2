package com.mercedesbenz.om.common.dto.rpa;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.util.OmConstants;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class NetPriceCalculatorTest {

  @Test
  void should_getNettoPrice_whenOrderForNonBwfpsBrand() {
    // given
    Order order = Order.builder()
                       .brand(getBrandFor("notBwpfs"))
                       .netVehiclePrice(BigDecimal.valueOf(101L))
                       .build();

    // when
    BigDecimal result = NetPriceCalculator.calculateAndFormatBwfpsPrice(order);

    // then
    assertEquals(BigDecimal.valueOf(101L), result);
  }

  @Test
  void should_getNettoPrice_whenOrderForBwfpsBrand() {
    // given
    Order order = Order.builder()
                       .brand(getBrandFor(OmConstants.BWFPS))
                       .netVehiclePrice(BigDecimal.valueOf(1021L))
                       .vehicleConfiguration(getVehicleConfiguration())
                       .build();

    // when
    BigDecimal result = NetPriceCalculator.calculateAndFormatBwfpsPrice(order);

    // then
    assertEquals(BigDecimal.valueOf(894D), result);
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    return VehicleConfiguration.builder()
                               .vehicleConfigurationEquipments(getOptions())
                               .build();
  }

  private static List<VehicleConfigurationEquipmentDto> getOptions() {
    return List.of(
        getTransportOptionFor(21D),
        getTransportOptionFor(9D),
        getReturnOption());
  }

  private static VehicleConfigurationEquipmentDto getReturnOption() {
    return VehicleConfigurationEquipmentDto.builder()
                                           .legacyCodeType("6")
                                           .code("B61R")
                                           .priceInformation(getPriceInformationFor(97D))
                                           .build();
  }

  private static VehicleConfigurationEquipmentDto getTransportOptionFor(double netPrice) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .legacyCodeType("9")
                                           .priceInformation(getPriceInformationFor(netPrice))
                                           .build();
  }

  private static PriceInformationDto getPriceInformationFor(double netPrice) {
    return PriceInformationDto.builder()
                              .netPrice(netPrice)
                              .build();
  }

  private static Brand getBrandFor(String brandName) {
    return Brand.builder()
                .name(brandName)
                .build();
  }
}
