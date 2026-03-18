package com.mercedesbenz.om.common.dto.rpa;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.order.option.OptionPicker;
import java.math.BigDecimal;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class NetPriceCalculator {

  private NetPriceCalculator() {
  }

  public static BigDecimal calculateAndFormatBwfpsPrice(Order order) {
    BigDecimal netVehiclePrice = order.getNetVehiclePrice();
    List<VehicleConfigurationEquipmentDto> options = order.getOptions();
    BigDecimal transportationCost = getTransportationCost(options);
    BigDecimal returnCost = getReturnCost(options);
    log.info("Net vehicle price {}; transportation cost {}; return cost {}", netVehiclePrice,
        transportationCost, returnCost);
    return netVehiclePrice.subtract(transportationCost)
                          .subtract(returnCost);
  }

  private static BigDecimal getReturnCost(List<VehicleConfigurationEquipmentDto> options) {
    return OptionPicker.filterReturnOptionCode(options)
                       .map(VehicleConfigurationEquipmentDto::getPriceInformation)
                       .map(PriceInformationDto::getNetPrice)
                       .map(BigDecimal::valueOf)
                       .orElse(BigDecimal.ZERO);
  }

  private static BigDecimal getTransportationCost(List<VehicleConfigurationEquipmentDto> options) {
    return OptionPicker
        .filterTransportationOptions(options)
        .stream()
        .map(VehicleConfigurationEquipmentDto::getPriceInformation)
        .map(PriceInformationDto::getNetPrice)
        .map(BigDecimal::valueOf)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }
}
