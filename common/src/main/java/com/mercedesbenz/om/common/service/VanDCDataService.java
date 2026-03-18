package com.mercedesbenz.om.common.service;


import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.VanDCData;
import java.util.List;
import java.util.Optional;

public interface VanDCDataService {

  List<VanDCDataDto> saveRelevantVanDCReplicationData(List<VanDCDataDto> message);

  Optional<VanDCDataDto> saveRelevantVanBDIReplicationData(VanDCDataDto replicationData, Order order);

  Optional<VanDCDataDto> saveRelevantVanBDIResponseData(VanDCDataDto responseData, Order order);

  Optional<VanDCDataDto> getFor(String number);
  
  VanDCData save(VanDCData vanDCData);

  void deleteEntries();

  void updatePreBookingIfDeleted(VanDCDataDto responseData);

  VanDCData findById(Long id);
}
