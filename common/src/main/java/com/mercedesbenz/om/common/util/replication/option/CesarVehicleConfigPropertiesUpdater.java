package com.mercedesbenz.om.common.util.replication.option;

import static org.apache.commons.lang3.ObjectUtils.isNotEmpty;

import com.mercedesbenz.om.common.dto.ConfigurationInfo;
import com.mercedesbenz.om.common.dto.Options;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.util.OmConstants;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.StringUtils;

@Slf4j
public class CesarVehicleConfigPropertiesUpdater extends OrderVehicleConfigurationUpdater {

  private String currency;
  private final VehicleConfigProvider vehicleConfigProvider;

  CesarVehicleConfigPropertiesUpdater(VehicleConfigProvider vehicleConfigProvider) {
    this.vehicleConfigProvider = vehicleConfigProvider;
  }

  private static void updateOptionsWithVehicleComponents(
      List<VehicleConfigurationEquipmentDto> options,
      VehicleConfigDto configuration) {
    options.forEach(e -> updateOptionWithVehicleComponents(configuration, e));
  }

  private static void updateOptionWithVehicleComponents(VehicleConfigDto configuration,
      VehicleConfigurationEquipmentDto e) {
    configuration.getVehicleComponents()
                 .stream()
                 .filter(o -> StringUtils.equals(e.getCode(), o.getCode()))
                 .findFirst()
                 .ifPresent(option -> updateOption(e, option));
  }

  private static void updateOption(VehicleConfigurationEquipmentDto e,
      SelectableOptionCodeDto option) {
    e.setStandard(option.getStandard());
    e.setSelected(option.getSelected());
    e.setFixed(option.getFixed());
    e.setHidden(option.getHidden());
    e.setRebatable(true);
  }

  @Override
  Order execute(OptionUpdateTask task) {
    return execute((CesarOptionUpdaterTask) task);
  }

  private Order execute(CesarOptionUpdaterTask task) {
    ConfigurationInfo configurationInfo = task.getConfigurationInfo();
    Order order = task.getOrder();
    currency = order.getCurrency();
    updateAddedOptions(order.getAddedOptions(), configurationInfo);
    VehicleConfigurationEquipmentsPropertiesUpdater updater = getUpdater();
    try {
      if (isNotEmpty(order.getAddedOptions())) {
        VehicleConfigDto configuration =  vehicleConfigProvider.getConfigurationForCesar(order, task.getMasterDataService());
        updateOptionsWithVehicleComponents(order.getAddedOptions(), configuration);
        updater.updateOptionsWithSecondLevelComponents(order.getAddedOptions(), configuration);
      }
    } catch (Exception e) {
      log.error("Failed to get ccs configuration. Error: {}", e.getMessage(), e);
    }
	
	order.setPriceChange(PriceChangeHelper.priceChangeOccurred(order, configurationInfo, task.getPricingData()));
	order.getOptions().forEach(option -> updateOptions(option, configurationInfo));
    updater.setDefaultCategory(order);
    return order;
  }

  private VehicleConfigurationEquipmentsPropertiesUpdater getUpdater() {
    return new VehicleConfigurationEquipmentsPropertiesUpdater(vehicleConfigProvider);
  }


  private void updateAddedOptions(List<VehicleConfigurationEquipmentDto> addedOptions,
      ConfigurationInfo configurationInfo) {
    if (Objects.nonNull(configurationInfo) && Objects.nonNull(addedOptions)
        && !addedOptions.isEmpty()) {
      addedOptions.forEach(sourceOption -> configurationInfo
          .getOptions()
          .stream()
          .filter(
              cesarCode -> StringUtils.equals(cesarCode.getOptionCode(), sourceOption.getCode()))
          .findFirst()
          .ifPresent(cesarOption -> updateAddedOption(cesarOption, sourceOption)));
    }
  }

  private void updateAddedOption(Options cesarOption,
      VehicleConfigurationEquipmentDto sourceOption) {
    sourceOption.setPriceInformation(setPricingInfo(cesarOption.getOptionCodePrice()));
    sourceOption.setName(cesarOption.getOptionDescription());
    sourceOption.setCodeType(cesarOption.getOptionCodeType());
  }

  private void updateOptions(VehicleConfigurationEquipmentDto option,
      ConfigurationInfo configurationInfo) {
    if (Objects.nonNull(configurationInfo)) {
      configurationInfo.getOptions()
                       .stream()
                       .filter(cesarCode -> StringUtils.equals(cesarCode.getOptionCode(),
                           option.getCode()))
                       .findFirst()
                       .ifPresent(cesarOption -> setFieldsInOption(cesarOption, option));
    }
  }

  private void setFieldsInOption(Options cesarOption, VehicleConfigurationEquipmentDto option) {
    if (OmConstants.CESAR_CODE_TYPES.contains(cesarOption.getOptionCodeType())) {
      option.setCodeType(OmConstants.ZERO_CODE_TYPE);
      option.setLegacyCodeType(cesarOption.getOptionCodeType());
    } else {
      option.setCodeType(cesarOption.getOptionCodeType());
    }

    option.setPriceInformation(setPricingInfo(cesarOption.getOptionCodePrice()));

  }

  private PriceInformationDto setPricingInfo(Double optionCodePrice) {
    return PriceInformationDto.builder()
                              .netPrice(optionCodePrice)
                              .currency(currency)
                              .build();

  }
}
