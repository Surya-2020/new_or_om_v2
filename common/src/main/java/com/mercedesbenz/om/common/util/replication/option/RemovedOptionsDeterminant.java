package com.mercedesbenz.om.common.util.replication.option;

import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
class RemovedOptionsDeterminant extends OrderVehicleConfigurationUpdater {

  private static final int OPTION_CODE_LENGTH = 3;
  private static final String LOG_DELIMITER = ", ";
  private final SteeringCodeService steeringCodeService;

  private static boolean isNotOnObtainedCodeList(List<String> listOfAfabCodes,
      VehicleConfigurationEquipmentDto approvedConfig) {
    return !listOfAfabCodes.contains(approvedConfig.getCode());
  }

  private static boolean isNotColorCode(VehicleConfigurationEquipmentDto approvedConfig) {
    return !COLOUR_CODE_TYPE.equals(approvedConfig.getCodeType());
  }

  private static boolean isOptionCode(VehicleConfigurationEquipmentDto approvedConfig) {
    return approvedConfig.getCode()
                         .length() == OPTION_CODE_LENGTH;
  }

  private static String getCodesForLog(List<VehicleConfigurationEquipmentDto> removed) {
    return removed.stream()
                  .map(VehicleConfigurationEquipmentDto::getCode)
                  .collect(Collectors.joining(LOG_DELIMITER));
  }

  private List<VehicleConfigurationEquipmentDto> determineRemovedOptions(
      List<String> listOfAfabCodes,
      List<VehicleConfigurationEquipmentDto> approvedOptions) {
    return approvedOptions
        .stream()
        .filter(approvedConfig -> isNotOnObtainedCodeList(listOfAfabCodes, approvedConfig))
        .filter(this::isNotSteeringCode)
        .filter(RemovedOptionsDeterminant::isNotColorCode)
        .filter(RemovedOptionsDeterminant::isOptionCode)
        .toList();
  }

  @Override
  Order execute(OptionUpdateTask task) {
    Order order = task.getOrder();
    List<VehicleConfigurationEquipmentDto> approvedOptions = order.getApprovedOptions();
    List<VehicleConfigurationEquipmentDto> removed =  determineRemovedOptions(task.getListOfReceivedCodes(), approvedOptions);
    // filling removed options that are in current option codes but not in afab
    task.addRemoved(removed);
    if (isNotEmpty(removed)) {
      log.info("{} Changed options - amount of removed options {}, codes: {}", order.getNumber(),
          removed.size(), getCodesForLog(removed));
    } else {
      log.info("{} Changed options - no options were removed", order.getNumber());
    }
    return executeNextFor(task);

  }


  private boolean isNotSteeringCode(VehicleConfigurationEquipmentDto approvedOption) {
    return !steeringCodeService.isSteeringCode(approvedOption.getCode());
  }

}
