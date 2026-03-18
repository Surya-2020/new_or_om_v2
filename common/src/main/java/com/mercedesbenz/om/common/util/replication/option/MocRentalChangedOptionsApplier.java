package com.mercedesbenz.om.common.util.replication.option;

import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import java.util.List;
import java.util.stream.Collectors;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Order;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MocRentalChangedOptionsApplier extends OrderVehicleConfigurationUpdater {

	private static final String LIST_LOG_DELIMITER = ", ";

	private static String prepareForLogging(List<VehicleConfigurationEquipmentDto> equipments) {
		return equipments.stream().map(VehicleConfigurationEquipmentDto::getCode)
				.collect(Collectors.joining(LIST_LOG_DELIMITER));
	}

	@Override
	Order execute(OptionUpdateTask task) {
		Order order = task.getOrder();
		List<VehicleConfigurationEquipmentDto> addedOptions = task.getAddedOptions();
		List<VehicleConfigurationEquipmentDto> removedOptions = task.getRemovedOptions();

		order.setRemovedOptions(removedOptions);
		order.setAddedOptions(addedOptions);
		log.info("Order added options: {}", prepareForLogging(order.getAddedOptions()));
		log.info("Order removed options: {}", prepareForLogging(order.getRemovedOptions()));
		if (isNotEmpty(removedOptions)) {
			order.getOptions().removeAll(removedOptions);
		}
		if (isNotEmpty(addedOptions)) {
			order.getOptions().addAll(addedOptions);
		}
		return executeNextFor(task);
	}

}
