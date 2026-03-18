package com.mercedesbenz.om.common.order.option;

import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.LEGACY_CODE_TYPE_NINE;
import static com.mercedesbenz.om.common.util.OmConstants.RETURN_COSTS_OPTION_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.RUCKRUSTUNG_LEGACY_CODE_TYPE;
import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import java.util.List;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;

public class OptionPicker {

  private static final String MERCEDES_SPECIFIC_COLOR_PREFIX = "MB ";
  private static final int OPTION_CODE_LENGTH = 3;
  private static final int CUSTOMER_REQUESTED_OPTION_CODE_LENGTH = 4;
  private static final String CUSTOMER_REQUESTED_CODE_TYPE = "K";

  private OptionPicker() {
  }

  public static List<VehicleConfigurationEquipmentDto> filterTransportationOptions(
      List<VehicleConfigurationEquipmentDto> options) {
    return options
        .stream()
        .filter(OptionPicker::isLegacyTypeNine)
        .toList();
  }

  public static Optional<VehicleConfigurationEquipmentDto> filterReturnOptionCode(
      List<VehicleConfigurationEquipmentDto> options) {
    return options
        .stream()
        .filter(OptionPicker::isReturnOptionCode)
        .findFirst();
  }

  public static String filterColorCode(List<VehicleConfigurationEquipmentDto> options) {
    return filterColor(options)
        .map(VehicleConfigurationEquipmentDto::getCode)
        .map(OptionPicker::removeMercedesSpecificColorPrefix)
        .orElse(BLANK);
  }

  public static Optional<VehicleConfigurationEquipmentDto> filterColor(
      List<VehicleConfigurationEquipmentDto> options) {
    return emptyIfNull(options)
        .stream()
        .filter(OptionPicker::isColour)
        .findFirst();
  }

  public static List<String> filterCustomerOptionCodes(
      List<VehicleConfigurationEquipmentDto> options) {
    return emptyIfNull(options).stream()
                               .filter(OptionPicker::isCustomerRequestedOptionCodeType)
                               .map(VehicleConfigurationEquipmentDto::getCode)
                               .filter(OptionPicker::isCustomerRequestedOptionCode)
                               .toList();
  }

  public static List<VehicleConfigurationEquipmentDto> filterVisibleCodes(
          List<VehicleConfigurationEquipmentDto> options) {
    return emptyIfNull(options).stream()
            .filter(option -> Boolean.FALSE.equals(option.getHidden()))
            .toList();
  }

  public static List<String> filterOptionCodes(List<VehicleConfigurationEquipmentDto> options) {
    return filterOptions(options)
        .stream()
        .map(VehicleConfigurationEquipmentDto::getCode)
        .filter(OptionPicker::isOptionCode)
        .toList();
  }

  public static List<VehicleConfigurationEquipmentDto> filterOptions(
      List<VehicleConfigurationEquipmentDto> options) {
    return emptyIfNull(options).stream()
                               .filter(OptionPicker::isNotColour)
                               .filter(OptionPicker::isNotLegacy)
                               .toList();
  }

  private static boolean isReturnOptionCode(VehicleConfigurationEquipmentDto e) {
    return RUCKRUSTUNG_LEGACY_CODE_TYPE.equals(e.getLegacyCodeType())
        && RETURN_COSTS_OPTION_CODE.equals(e.getCode());
  }

  private static String removeMercedesSpecificColorPrefix(String s) {
    return s.replace(MERCEDES_SPECIFIC_COLOR_PREFIX, StringUtils.EMPTY);
  }

  private static boolean isLegacyTypeNine(VehicleConfigurationEquipmentDto e) {
    return Optional.ofNullable(e.getLegacyCodeType())
                   .orElse(BLANK)
                   .equals(LEGACY_CODE_TYPE_NINE);
  }

  private static boolean isCustomerRequestedOptionCodeType(VehicleConfigurationEquipmentDto e) {
    return CUSTOMER_REQUESTED_CODE_TYPE.equals(e.getCodeType());
  }

  private static boolean isCustomerRequestedOptionCode(String code) {
    return code.length() == CUSTOMER_REQUESTED_OPTION_CODE_LENGTH;
  }

  private static boolean isNotLegacy(VehicleConfigurationEquipmentDto e) {
    return Optional.ofNullable(e.getLegacyCodeType())
                   .isEmpty();
  }

  private static boolean isNotColour(VehicleConfigurationEquipmentDto e) {
    return !isColour(e);
  }

  private static boolean isColour(VehicleConfigurationEquipmentDto e) {
    return isColor(e.getCodeType());
  }

  public static boolean isColor(String codeType) {
    return COLOUR_CODE_TYPE.equals(codeType);
  }

  private static boolean isOptionCode(String code) {
    return code.length() == OPTION_CODE_LENGTH;
  }
}
