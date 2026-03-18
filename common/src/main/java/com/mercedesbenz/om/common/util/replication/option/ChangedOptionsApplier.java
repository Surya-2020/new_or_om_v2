package com.mercedesbenz.om.common.util.replication.option;

import static com.mercedesbenz.om.common.util.OmConstants.DEALER_FITTED_OPTIONS;
import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.util.OrderConfirmationUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;



import lombok.extern.slf4j.Slf4j;

@Slf4j
class ChangedOptionsApplier extends OrderVehicleConfigurationUpdater {

  private static final String LIST_LOG_DELIMITER = ", ";

  private static String prepareForLogging(List<VehicleConfigurationEquipmentDto> equipments) {
    return equipments.stream()
                     .map(VehicleConfigurationEquipmentDto::getCode)
                     .collect(Collectors.joining(LIST_LOG_DELIMITER));
  }

  @Override
  Order execute(OptionUpdateTask task) {
    Order order = task.getOrder();
    List<VehicleConfigurationEquipmentDto> addedOptions = task.getAddedOptions();
    List<VehicleConfigurationEquipmentDto> removedOptions = task.getRemovedOptions();
    if (isUk(order)) {
      removedOptions = filterRemovedOptionsForUk(removedOptions);
    }
    order.setRemovedOptions(removedOptions);
    order.setAddedOptions(addedOptions);
    log.info("Order added options: {}", prepareForLogging(order.getAddedOptions()));
    log.info("Order removed options: {}", prepareForLogging(order.getRemovedOptions()));
    boolean isOrderConfirmationEnabled= OrderConfirmationUtils.isOrderConfirmationEnabled(order);
    var existingOptions=task.getVehicleConfiguration();
    if (isNotEmpty(removedOptions)) {
    	if(isOrderConfirmationEnabled) {
    		var removedCodes = getCodes(removedOptions);
    		boolean isToRemove=existingOptions.stream().filter(f -> Objects.nonNull(f.getCode()))
    				.map(VehicleConfigurationEquipmentDto::getCode).anyMatch(code -> removedCodes.contains(code));
    		if (isToRemove) {
    			log.info("The order with CommissionNumber {} is eligible for AOC trigger due to removedOptions", order.getNumber());
    			order.setIsAOCTriggerEligible(true);
    		}
    	}
		order.getOptions().removeAll(removedOptions);
	}
   
    if (isNotEmpty(addedOptions)) { 
    	if(isOrderConfirmationEnabled) {
        	var addedCodes= getCodes(addedOptions);
        	var existingCodes=getCodes(existingOptions);
        	var isToAdd=addedCodes.stream().anyMatch(code -> !existingCodes.contains(code));
    		if (isToAdd)
    			task.setNewlyAddedCodesForFirstTime(OmConstants.TRUE);
    	}
      order.getOptions()
           .addAll(addedOptions);
      return executeNextFor(task);
    } else {
      return order;
    }
  }

private List<String> getCodes(List<VehicleConfigurationEquipmentDto> options) {
	  return options.stream().map(VehicleConfigurationEquipmentDto::getCode).collect(Collectors.toList());
}

private static List<VehicleConfigurationEquipmentDto> filterRemovedOptionsForUk(
      List<VehicleConfigurationEquipmentDto> removedOptions) {
    return emptyIfNull(removedOptions)
        .stream()
        .filter(ChangedOptionsApplier::isNotDealerFittedOption)
        .toList();
  }

  private static boolean isNotDealerFittedOption(VehicleConfigurationEquipmentDto f) {
    return !isDealerFittedOption(f);
  }

  private static boolean isDealerFittedOption(VehicleConfigurationEquipmentDto f) {
    return DEALER_FITTED_OPTIONS.equals(f.getComponentType());
  }

  private static boolean isUk(Order order) {
    Brand brand = order.getBrand();
    return Objects.nonNull(brand) && brand.isOrganizationLevelUk();
  }

}
