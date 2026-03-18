package com.mercedesbenz.om.dc.service.impl;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.dc.enumeration.VanBdiMessageType;
import com.mercedesbenz.om.dc.orchestrate.KafkaMessageOrchestrator;
import com.mercedesbenz.om.dc.service.VanBDIService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

class KafkaMessageOrchestratorTest {

	@Mock
	private VanBDIService vanBDIService;

	@InjectMocks
	private KafkaMessageOrchestrator kafkaMessageOrchestrator;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void testOrchestrateResponseAndReplication_ForReplication() {

		VanBdiMessageType messageType = VanBdiMessageType.REPLICATION;
		VanDCDataDto message = new VanDCDataDto();

		kafkaMessageOrchestrator.orchestrateResponseAndReplication(messageType, message);

		verify(vanBDIService, times(1)).processReplication(message, true);
		verify(vanBDIService, never()).processResponse(message);
	}

	@Test
	void testOrchestrateResponseAndReplication_ForResponse() {

		VanBdiMessageType messageType = VanBdiMessageType.RESPONSE;
		VanDCDataDto message = new VanDCDataDto();

		kafkaMessageOrchestrator.orchestrateResponseAndReplication(messageType, message);

		verify(vanBDIService, times(1)).processResponse(message);
		verify(vanBDIService, never()).processReplication(message, true);
	}
}