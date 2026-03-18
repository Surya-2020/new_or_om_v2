package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.cesar.OrderResponse;

public interface CesarFailureService {

	void handleCesarReplicationFailure(OrderReplication cesarReplicationData, String message);

	void handleCesarResponseFailure(OrderResponse cesarResponseDto, String message);
}
