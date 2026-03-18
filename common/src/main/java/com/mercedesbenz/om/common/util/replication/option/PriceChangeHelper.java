package com.mercedesbenz.om.common.util.replication.option;

import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;

import com.mercedesbenz.om.common.dto.ConfigurationInfo;
import com.mercedesbenz.om.common.dto.Options;
import com.mercedesbenz.om.common.dto.PricingData;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.Order;
import java.util.List;
import java.util.Objects;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.StringUtils;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PriceChangeHelper {

  private static boolean optionsPriceChangeOccurred(Order order, List<Options> cesarOptionList) {
    return checkPriceChangeIn(order.getAddedOptions())
        || checkPriceChangeIn(order.getRemovedOptions())
        || checkPriceChangeInOptionCode(order, cesarOptionList);

  }

  private static boolean checkPriceChangeInOptionCode(Order order, List<Options> cesarOptionList) {
    return order
        .getOptions()
        .stream()
        .anyMatch(sourceOption ->
            cesarOptionList.stream()
                           .filter(cesarCode -> isEquals(sourceOption, cesarCode))
                           .anyMatch(cesarOption -> {
                             PriceInformationDto priceInformation = sourceOption.getPriceInformation();
                             return Objects.nonNull(priceInformation)
                                 && Objects.nonNull(priceInformation.getNetPrice())
                                 && Objects.nonNull(cesarOption.getOptionCodePrice())
                                 && compare(priceInformation.getNetPrice(),
                                 cesarOption.getOptionCodePrice());
                           })
        );
  }

  private static boolean isEquals(
      VehicleConfigurationEquipmentDto sourceOption,
      Options cesarCode
  ) {
    return StringUtils.equals(cesarCode.getOptionCode(), sourceOption.getCode());
  }

  private static boolean checkPriceChangeIn(List<VehicleConfigurationEquipmentDto> options) {
    return emptyIfNull(options)
        .stream()
        .map(VehicleConfigurationEquipmentDto::getPriceInformation)
        .filter(Objects::nonNull)
        .map(PriceInformationDto::getNetPrice)
        .anyMatch(PriceChangeHelper::isNotZero);
  }

  private static boolean isNotZero(Double price) {
    return price != 0.0;
  }

  public static boolean priceChangeOccurred(
      Order order,
      ConfigurationInfo configurationInfo,
      PricingData pricingData
  ) {
    return compareBaseVehiclePrice(order, configurationInfo)
        || compareTotalVehiclePrice(order, pricingData)
        || optionsPriceChangeOccurred(order, configurationInfo.getOptions());
  }

  private static boolean compareTotalVehiclePrice(Order order, PricingData pricingData) {
    return Objects.nonNull(pricingData)
        && Objects.nonNull(order.getTotalVehiclePrice())
        && Objects.nonNull(pricingData.getListPriceVehicle())
        && compare(order.getTotalVehiclePrice(), pricingData.getListPriceVehicle());
  }

  private static boolean compareBaseVehiclePrice(Order order, ConfigurationInfo configurationInfo) {
    return Objects.nonNull(configurationInfo)
        && Objects.nonNull(configurationInfo.getBaumusterPrice())
        && Objects.nonNull(order.getBaseVehiclePrice())
        && compare(order.getBaseVehiclePrice()
                        .doubleValue(), configurationInfo.getBaumusterPrice());
  }

  private static boolean compare(double sourcePrice, Double cesarPrice) {
    return Double.compare(sourcePrice, cesarPrice) != 0;

  }
}
