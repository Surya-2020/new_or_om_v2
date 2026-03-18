package com.mercedesbenz.om.common.util.replication.option;

import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_CURRENCY;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO_CODE_TYPE;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
class AddedOptionsDeterminant extends OrderVehicleConfigurationUpdater {

  private static final String LOG_DELIMITER = ", ";
  private final SteeringCodeService steeringCodeService;

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipmentFor(String code) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .code(code)
                                           .codeType(ZERO_CODE_TYPE)
                                           .priceInformation(getDefaultPriceInformation())
                                           .build();
  }

  private static PriceInformationDto getDefaultPriceInformation() {
    return PriceInformationDto.builder()
                              .netPrice(ZERO)
                              .price(ZERO)
                              .currency(DEFAULT_CURRENCY)
                              .build();
  }

  private static List<String> extractApprovedOptionsCodes(Order order) {
    return order.getApprovedOptions()
                .stream()
                .map(VehicleConfigurationEquipmentDto::getCode)
                .toList();
  }

  private static String getCodesForLog(List<VehicleConfigurationEquipmentDto> added) {
    return added.stream()
                .map(VehicleConfigurationEquipmentDto::getCode)
                .collect(Collectors.joining(LOG_DELIMITER));
  }

  @Override
  Order execute(OptionUpdateTask task) {
    Order order = task.getOrder();
    List<VehicleConfigurationEquipmentDto> added =
        determineAddedOptions(task.getListOfReceivedCodes(), order);
    task.addAdded(added);
    if (isNotEmpty(added)) {
      log.info("{} Changed options - amount of added options {}, codes: {}", order.getNumber(),
          added.size(), getCodesForLog(added));
    } else {
      log.info("{} Changed options - no options were added", order.getNumber());
    }
    return executeNextFor(task);
  }

  private List<VehicleConfigurationEquipmentDto> determineAddedOptions(List<String> listOfAfabCodes,
      Order order) {

    // filling added options that are in afab but not in current options
    // and not blacklisted (not steuercodes/steeringcodes)

    return determineAddedOptions(listOfAfabCodes, extractApprovedOptionsCodes(order));
  }

  private List<VehicleConfigurationEquipmentDto> determineAddedOptions(List<String> listOfAfabCodes,
      List<String> currentOrderOptions) {
    return listOfAfabCodes.stream()
                          .filter(code -> !currentOrderOptions.contains(code))
                          .filter(this::isNotSteeringCode)
                          .map(AddedOptionsDeterminant::getVehicleConfigurationEquipmentFor)
                          .toList();
  }

  private boolean isNotSteeringCode(String code) {
    return !steeringCodeService.isSteeringCode(code);
  }
}
