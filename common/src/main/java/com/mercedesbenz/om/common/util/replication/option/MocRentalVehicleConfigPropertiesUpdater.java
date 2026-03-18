package com.mercedesbenz.om.common.util.replication.option;

import java.util.List;
import java.util.Objects;

import org.apache.commons.codec.binary.StringUtils;

import com.mercedesbenz.om.common.dto.ConfigurationInfo;
import com.mercedesbenz.om.common.dto.Options;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.util.OmConstants;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MocRentalVehicleConfigPropertiesUpdater extends OrderVehicleConfigurationUpdater{


	  private final VehicleConfigProvider vehicleConfigProvider;

	  MocRentalVehicleConfigPropertiesUpdater(VehicleConfigProvider vehicleConfigProvider) {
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
	    return execute((MocRentalOptionUpdaterTask) task);
	  }

	  private Order execute(MocRentalOptionUpdaterTask task) {
	    ConfigurationInfo configurationInfo = task.getConfigurationInfo();
	    Order order = task.getOrder();
	    var currency = order.getCurrency();
	    updateAddedOptions(order.getAddedOptions(), configurationInfo,currency);
	    VehicleConfigurationEquipmentsPropertiesUpdater updater = getUpdater();
	    try {
	        VehicleConfigDto configuration = vehicleConfigProvider.getConfiguration(order) ;
	        updateOptionsWithVehicleComponents(order.getAddedOptions(), configuration);
	        updater.updateOptionsWithSecondLevelComponents(order.getAddedOptions(), configuration);
	      
	    } catch (Exception e) {
	      log.error("Failed to get ccs configuration. Error: {}", e.getMessage(), e);
	    }
	  
	    updater.setDefaultCategory(order);
	    return order;
	  }

	  private VehicleConfigurationEquipmentsPropertiesUpdater getUpdater() {
	    return new VehicleConfigurationEquipmentsPropertiesUpdater(vehicleConfigProvider);
	  }


	  private void updateAddedOptions(List<VehicleConfigurationEquipmentDto> addedOptions,
	      ConfigurationInfo configurationInfo, String currency) {
	    if (Objects.nonNull(configurationInfo) && Objects.nonNull(addedOptions)
	        && !addedOptions.isEmpty()) {
	      addedOptions.forEach(sourceOption -> configurationInfo
	          .getOptions()
	          .stream()
	          .filter(
	              cesarCode -> StringUtils.equals(cesarCode.getOptionCode(), sourceOption.getCode()))
	          .findFirst()
	          .ifPresent(cesarOption -> updateAddedOption(cesarOption, sourceOption,currency)));
	    }
	  }

	  private void updateAddedOption(Options cesarOption,
	      VehicleConfigurationEquipmentDto sourceOption, String currency) {
	    sourceOption.setPriceInformation(setPricingInfo(cesarOption.getOptionCodePrice(),currency));
	    sourceOption.setName(cesarOption.getOptionDescription());
	    sourceOption.setCodeType(cesarOption.getOptionCodeType());
	  }

	  public void updateOptions(VehicleConfigurationEquipmentDto option,
	      ConfigurationInfo configurationInfo, String currency) {
	    if (Objects.nonNull(configurationInfo)) {
	      configurationInfo.getOptions()
	                       .stream()
	                       .filter(cesarCode -> StringUtils.equals(cesarCode.getOptionCode(),
	                           option.getCode()))
	                       .findFirst()
	                       .ifPresent(cesarOption -> setFieldsInOption(cesarOption, option,currency));
	    }
	  }

	  private void setFieldsInOption(Options cesarOption, VehicleConfigurationEquipmentDto option, String currency) {
	    if (OmConstants.LEGACY_ES_CODE_TYPES.contains(cesarOption.getOptionCodeType()) && OmConstants.ZERO_CODE_TYPE.equals(option.getCodeType() )) {
	      option.setCodeType(OmConstants.ZERO_CODE_TYPE);
	      option.setLegacyCodeType(cesarOption.getOptionCodeType());
	    } else {
	      option.setCodeType(cesarOption.getOptionCodeType());
	    }

	    option.setPriceInformation(setPricingInfo(cesarOption.getOptionCodePrice(),currency));

	  }

	  private PriceInformationDto setPricingInfo(Double optionCodePrice, String currency) {
	    return PriceInformationDto.builder()
	                              .netPrice(optionCodePrice)
	                              .currency(currency)
	                              .build();

	  }

}
