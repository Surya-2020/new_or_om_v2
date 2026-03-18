package com.mercedesbenz.om.common.util;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.exception.OrderValidationException;
import com.mercedesbenz.om.common.mapper.OrderOptionMapper;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class OrderCreationUtils {

  public static List<VehicleConfigurationEquipmentDto> selectableToOrderOptions(
      List<SelectableOptionCodeDto> options) {
    return options.stream()
                  .filter(option -> Optional.ofNullable(option.getSelected())
                                            .orElse(false))
                  .map(OrderOptionMapper.INSTANCE::fromCcsOption)
                  .collect(Collectors.toList());
  }

  public static double calculateAdditionalOptionPrice(
      List<VehicleConfigurationEquipmentDto> options) {
    return options.stream()
                  .mapToDouble(e -> e.getPriceInformation()
                                     .getNetPrice())
                  .sum();
  }

  public static Double calculateContractPrice(List<VehicleConfigurationEquipmentDto> options, Double
      basePrice, Double discountEquipment, Double discountBaseVehicle) {
	  
	  var baseVechiclePriceDiscount = SalesOrderUtils.calculateBaseVehiclePriceDiscount(options, basePrice, discountBaseVehicle);
	    
	  var totalOptionsPriceDiscount = SalesOrderUtils.calculateTotalOptionPriceDiscount(options,discountEquipment);
	    
	  return SalesOrderUtils.calculateTotalVehiclePriceDiscount(baseVechiclePriceDiscount , totalOptionsPriceDiscount);  
//    return Double.sum(basePrice * (1 - discountBaseVehicle / 100),
//        options.stream()
//               .mapToDouble(e -> {
//                 if (Optional.ofNullable(e.getRebatable()).orElse(false)) {
//                   return e.getPriceInformation()
//                           .getNetPrice() * (1 - discountEquipment / 100);
//                 } else {
//                   return e.getPriceInformation()
//                           .getNetPrice();
//                 }
//               })
//               .sum());
  }

  public static Double calculateContractPrice(List<VehicleConfigurationEquipmentDto> options, Double
      basePrice) {
    return Double.sum(basePrice,
        options.stream()
               .mapToDouble(e -> {
                 if (Optional.ofNullable(e.getRebatable())
                             .orElse(false)) {
                   return e.getPriceInformation()
                           .getPrice();
                 } else {
                   return e.getPriceInformation()
                           .getNetPrice();
                 }
               })
               .sum());
  }

  public static void validateDeltaWeight(Double deltaWeight) {
    if (deltaWeight == null || deltaWeight < 0.0) {
      throw new OrderValidationException("Please provide a valid delta weight.");
    }
  }
}
