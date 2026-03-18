package com.mercedesbenz.om.dc.service;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.cesar.OrderResponse;

public interface CesarService {

  void processReplication(OrderReplication cesarReplicationDto);

  void processResponse(OrderResponse orderResponseDto);

}
