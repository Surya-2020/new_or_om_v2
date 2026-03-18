package com.mercedesbenz.om.common.util.replication.option;

import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NonNull;

@Getter
abstract class OptionUpdateTask implements OrderOptionUpdateTask {

  @NonNull
  private final Order order;

  @NonNull
  private final List<String> listOfReceivedCodes;
  private final List<VehicleConfigurationEquipmentDto> addedOptions = new ArrayList<>();

  private final List<VehicleConfigurationEquipmentDto> removedOptions = new ArrayList<>();
  private final List<VehicleConfigurationEquipmentDto> vehicleConfig=new ArrayList<>();
  private String name="";

  OptionUpdateTask(@NonNull Order order, @NonNull List<String> listOfReceivedCodes) {
    this.order = order;
    this.listOfReceivedCodes = listOfReceivedCodes;
  }

  boolean isListOfReceivedCodesEmpty() {
    return isEmpty(listOfReceivedCodes);
  }

  String getCommissionNumber() {
    return order.getNumber();
  }

  boolean areOrderApprovedOptionsEmpty() {
    return isEmpty(order.getApprovedOptions());
  }

  void addAdded(VehicleConfigurationEquipmentDto option) {
    addedOptions.add(option);
  }

  void addRemoved(VehicleConfigurationEquipmentDto option) {
    removedOptions.add(option);
  }

  void addAdded(List<VehicleConfigurationEquipmentDto> options) {
    addedOptions.addAll(options);
  }

  void addRemoved(List<VehicleConfigurationEquipmentDto> options) {
    removedOptions.addAll(options);
  }

  @Override
  public void executeWith(SteeringCodeService steeringCodeService, CcsService ccsService) {
    getOptionUpdater(steeringCodeService, new VehicleConfigProvider(ccsService))
        .execute(this);
  }

  abstract OrderVehicleConfigurationUpdater getOptionUpdater(
      SteeringCodeService steeringCodeService, VehicleConfigProvider vehicleConfigProvider);

  public boolean doesNotHaveAddedColor() {
    return addedOptions.stream()
                       .map(VehicleConfigurationEquipmentDto::getCodeType)
                       .noneMatch(COLOUR_CODE_TYPE::equals);
  }
  
 public void setNewlyAddedCodesForFirstTime(String flag){
	   this.name=flag;
  }
 
 public String getNewlyAddedCodesForFirstTime() {
	 return this.name;
 }
 
 public void setVehicleConfiguration(List<VehicleConfigurationEquipmentDto> options) {
	 vehicleConfig.addAll(options);
 }
 
 public List<VehicleConfigurationEquipmentDto> getVehicleConfiguration() {
	return vehicleConfig;
 }
  
  abstract String  getColorCode();

}
