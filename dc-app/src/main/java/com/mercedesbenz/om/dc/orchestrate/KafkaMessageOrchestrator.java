package com.mercedesbenz.om.dc.orchestrate;

import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.dc.enumeration.VanBdiMessageType;
import com.mercedesbenz.om.dc.service.VanBDIService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaMessageOrchestrator {

	private final VanBDIService vanBDIService;

	public synchronized void orchestrateResponseAndReplication(VanBdiMessageType messageType, VanDCDataDto message) {
		if (VanBdiMessageType.REPLICATION.equals(messageType)) {
			log.info("VanBdi message redirected for replication process");
			vanBDIService.processReplication(message, true);
		} else {
			log.info("VanBdi message redirected for response process");
			vanBDIService.processResponse(message);
		}
	}

}
