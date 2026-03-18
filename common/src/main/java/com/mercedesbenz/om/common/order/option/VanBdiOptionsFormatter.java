package com.mercedesbenz.om.common.order.option;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.exception.DataValidationException;
import java.util.ArrayList;
import java.util.List;

public class VanBdiOptionsFormatter {

  private VanBdiOptionsFormatter() {
  }

  public static List<VehicleConfigurationEquipmentDto> format(Order order) {
    List<VehicleConfigurationEquipmentDto> options = order.getOptions();
    List<VehicleConfigurationEquipmentDto> result = getOptions(options);

    OptionPicker.filterColor(options)
                .ifPresentOrElse(
                    color -> result.add(getIndexForColor(result), color),
                    () -> {
                      throw new DataValidationException(
                          "Color is missing for order with id " + order.getId());
                    }
                );
    return result;
  }

  private static ArrayList<VehicleConfigurationEquipmentDto> getOptions(
      List<VehicleConfigurationEquipmentDto> options) {
    return new ArrayList<>(OptionPicker.filterOptions(options));
  }

  private static int getIndexForColor(List<VehicleConfigurationEquipmentDto> result) {
    return result.size() / 2;
  }
}
