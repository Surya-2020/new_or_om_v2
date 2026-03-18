package com.mercedesbenz.om.common.util.replication.option;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import java.util.List;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;


@Slf4j
class AfabOrderOptionUpdateTask extends OptionUpdateTask {

  public AfabOrderOptionUpdateTask(@NonNull Order order,
      @NonNull List<String> listOfReceivedCodes) {
    super(order, listOfReceivedCodes);
  }

  @Override
  OrderVehicleConfigurationUpdater getOptionUpdater(
      SteeringCodeService steeringCodeService, VehicleConfigProvider vehicleConfigProvider) {
    return OrderVehicleConfigurationUpdater.get(
        new ListOfCodesVerifier(),
        new OrderApprovedOptionsVerifier(),
        new ApprovedConfigurationApplier(),
        new ColorUpdater(),
        new RemovedOptionsDeterminant(steeringCodeService),
        new AddedOptionsDeterminant(steeringCodeService),
        new ChangedOptionsApplier(),
        new VehicleConfigurationEquipmentsPropertiesUpdater(vehicleConfigProvider)
    );
  }

	@Override
	String getColorCode() {
		return null;
	}
}
