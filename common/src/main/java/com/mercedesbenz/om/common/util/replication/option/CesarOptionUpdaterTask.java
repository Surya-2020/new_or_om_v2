package com.mercedesbenz.om.common.util.replication.option;

import com.mercedesbenz.om.common.dto.ConfigurationInfo;
import com.mercedesbenz.om.common.dto.PricingData;
import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import java.util.List;
import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static java.util.Objects.nonNull;
import lombok.Getter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
class CesarOptionUpdaterTask extends OptionUpdateTask {

  @NonNull
  private final OrderReplication orderReplication;
  private final MasterDataService masterDataService;

  CesarOptionUpdaterTask(
      @NonNull Order order,
      @NonNull List<String> listOfReceivedCodes,
      @NonNull OrderReplication orderReplication,
      MasterDataService masterDataService
  ) {
    super(order, listOfReceivedCodes);
    this.orderReplication = orderReplication;
    this.masterDataService = masterDataService;
  }

  OrderVehicleConfigurationUpdater getOptionUpdater(
      SteeringCodeService steeringCodeService,
      VehicleConfigProvider vehicleConfigProvider
  ) {
    return OrderVehicleConfigurationUpdater.get(
        new ListOfCodesVerifier(),
        new OrderApprovedOptionsVerifier(),
        new ApprovedConfigurationApplier(),
        new ColorUpdater(),
        new RemovedOptionsDeterminant(steeringCodeService),
        new AddedOptionsDeterminant(steeringCodeService),
        new ChangedOptionsApplier(),
        new CesarVehicleConfigPropertiesUpdater(vehicleConfigProvider));
  }

  ConfigurationInfo getConfigurationInfo() {
    return orderReplication.getConfigurationInfo();
  }
  
	@Override
	String getColorCode() {
		return getConfigurationInfo().getOptions().stream()
				.filter(code -> nonNull(code) && COLOUR_CODE_TYPE.equals(code.getOptionCodeType())).findFirst().get()
				.getOptionCode();
	}

  PricingData getPricingData() {
    return orderReplication.getPricingData();
  }
}
