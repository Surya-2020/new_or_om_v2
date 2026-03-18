package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.AbhScopeDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.request.AbhDetailsRequest;
import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.entity.AbhScope;
import com.mercedesbenz.om.common.entity.Order;
import java.util.List;

public interface AbhScopeService {

  void saveABhDetails(AbhDetailsRequest abhDetailsRequest);

  List<AbhOrderCreationDto> getGuAbhScopesByOrderId(Long id);

  boolean create(Order order, List<VehicleConfigurationEquipmentDto> vehicleEquipments);

  boolean update(AbhScopeDto dto);

  List<AbhScope> getScopesByID(Long orderId);
}
