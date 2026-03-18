package com.mercedesbenz.om.common.util.replication.option;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import java.util.List;
import lombok.Getter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;


@Slf4j
@Getter
class VandcOrderOptionUpdateTask extends OptionUpdateTask {

  @NonNull
  private final String color;

  public VandcOrderOptionUpdateTask(@NonNull Order order, @NonNull List<String> listOfReceivedCodes,
      @NonNull String color) {
    super(order, listOfReceivedCodes);
    this.color = color;
  }
  
   @Override
	String getColorCode() {	
		return color;
	}
 
 

  @Override
  public boolean isListOfReceivedCodesEmpty() {
    return super.isListOfReceivedCodesEmpty() || StringUtils.isBlank(color);
  }

  public OrderVehicleConfigurationUpdater getOptionUpdater(
      SteeringCodeService steeringCodeService,
      VehicleConfigProvider vehicleConfigProvider) {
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


}
