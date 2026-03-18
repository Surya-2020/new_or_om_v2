package com.mercedesbenz.om.common.util.replication.option;

import com.mercedesbenz.om.common.entity.Order;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
public class UpdateOptionPriceInfo extends OrderVehicleConfigurationUpdater {

	private final VehicleConfigProvider vehicleConfigProvider;

	@Override
	Order execute(OptionUpdateTask task) {
		return executeTask((MocRentalOptionUpdaterTask) task);
	}

	private Order executeTask(MocRentalOptionUpdaterTask task) {
		var cesarConfigInfo = task.getConfigurationInfo();
		var order = task.getOrder();
		var esOptionUpdater = getESVehicleOptionUpdater();
		var currency = order.getCurrency();
		order.getOptions().stream().forEach(option -> esOptionUpdater.updateOptions(option, cesarConfigInfo, currency));
		if (isNotEmpty(task.getAddedOptions())) {
			return executeNextFor(task);
		}
		return order;
	}

	private MocRentalVehicleConfigPropertiesUpdater getESVehicleOptionUpdater() {
		return new MocRentalVehicleConfigPropertiesUpdater(vehicleConfigProvider);

	}

}
