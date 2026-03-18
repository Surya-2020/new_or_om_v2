package com.mercedesbenz.om.dc.orchestrate;

import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.cesar.OrderResponse;
import com.mercedesbenz.om.dc.enumeration.CesarMessageType;
import com.mercedesbenz.om.dc.service.CesarService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
@Service
public class CesarMessageOrchestrator {

	private final CesarService cesarService;
	
	public synchronized void orchestrateResponseAndReplication(CesarMessageType messageType, OrderReplication replication, OrderResponse response) {
		if (CesarMessageType.REPLICATION.equals(messageType)) {
			log.info("Cesar message redirected for replication process");
			cesarService.processReplication(replication);
		} else {
			log.info("Cesar message redirected for response process");
			cesarService.processResponse(response);
		}
	}
}
