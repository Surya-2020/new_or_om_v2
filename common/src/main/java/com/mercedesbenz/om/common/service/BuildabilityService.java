package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.bbc.BuildabilityRequestDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.MasterData;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public interface BuildabilityService {

  void check(List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments,
      double totalVehiclePrice, double baseVehiclePrice, double contractPrice,
      LocalDate requestedDeliveryDateFrom, String language,
      MasterData portfolio, double discountEquipment, double discountBaseVehicle, Brand brand,
      LocalDate pricingDate, boolean fallsInto, boolean ignoreRequestedDeliveryDate,
      String consumingMarket);

  void checkWithCustomerValidation(String customerNumber, BuildabilityRequestDto dto);

  void validateRequestedDeliveryDate(long brandId, String range, LocalDate requestedDeliveryDate);

  void validateAgainstPortfolioCodes(List<VehicleConfigurationEquipmentDto> requestOptions,
      Set<String> portfolioMandatoryCodes, Set<String> portfolioInvalidCodes);
}
