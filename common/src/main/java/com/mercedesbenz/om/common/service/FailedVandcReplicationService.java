package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;

public interface FailedVandcReplicationService {

  void handleMessageProcessingError(VanDCDataDto vanDCData, Long orderId, String description);

  void deleteOldEntries();
}
