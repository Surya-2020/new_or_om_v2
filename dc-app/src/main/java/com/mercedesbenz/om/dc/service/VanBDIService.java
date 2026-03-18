package com.mercedesbenz.om.dc.service;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;


public interface VanBDIService {

  void processResponse(VanDCDataDto responseMessage);

  void processReplication(VanDCDataDto replicationMessage, boolean fromKafka);

}
