package com.mercedesbenz.om.dc.controller;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.dc.enumeration.VanBdiMessageType;
import com.mercedesbenz.om.dc.orchestrate.KafkaMessageOrchestrator;
import com.mercedesbenz.om.dc.service.CesarService;
import com.mercedesbenz.om.dc.service.OrderReplicationService;
import com.mercedesbenz.om.dc.service.VandcReplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class VanDCControllerTest {

	@Mock
	private OrderService orderService;

	@Mock
	private OrderReplicationService orderReplicationService;

	@Mock
	private CesarService cesarService;

	@Mock
	private KafkaMessageOrchestrator kafkaMessageOrchestrator;

	@Mock
	private VandcReplicationService replicationService;

	@Mock
	private Gson gson;
	
	@InjectMocks
	private VanDCController vanDCController;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void testTriggerVanDC() {
		long brandId = 1L;
		String commissionNumberFrom = "123";
		String commissionNumberTo = "456";

		ResponseEntity<String> response = vanDCController.triggerVanDC(brandId, commissionNumberFrom,
				commissionNumberTo);

		assertEquals("vandc trigger done", response.getBody());
		verify(orderReplicationService, times(1)).triggerVanDCReplication(brandId, commissionNumberFrom,
				commissionNumberTo);
	}

	@Test
	void testCopyConfigurationForSixtOrders() {
		String commissionNumberFrom = "123";
		String commissionNumberTo = "456";

		ResponseEntity<String> response = vanDCController.copyConfigurationForSixtOrders(commissionNumberFrom,
				commissionNumberTo);

		assertEquals("copy-configuration-sixt-orders done", response.getBody());
		verify(orderService, times(1)).copyConfigurationForSixtOrders(commissionNumberFrom, commissionNumberTo);
	}

	@Test
	void testToggleAddedOptions() {
		long brandId = 1L;
		String commissionNumberFrom = "123";
		String commissionNumberTo = "456";

		ResponseEntity<String> response = vanDCController.toggleAddedOptions(brandId, commissionNumberFrom,
				commissionNumberTo);

		assertEquals("added-options done", response.getBody());
		verify(orderService, times(1)).toggleAddedOptions(brandId, commissionNumberFrom, commissionNumberTo);
	}

	@Test
	void testPostCesarData() {
		String cesarReplicationDto = "<xml></xml>";
		OrderReplication orderReplication = new OrderReplication();
		String response = vanDCController.postCesarData(cesarReplicationDto);
		assertEquals("Success", response);
		verify(cesarService, times(1)).processReplication(orderReplication);
	}
	
	@Test
	void testFailPostCesarData() {
		String cesarReplicationDto = "<xml<TestData>test</TestData></xml>";
		String response = vanDCController.postCesarData(cesarReplicationDto);
		assertEquals("Failed", response);
	}

	@Test
	void testPostVanBdiReplicationData() {
		String replication = "{}";
		VanDCDataDto dto = new VanDCDataDto();

		when(gson.fromJson(replication, VanDCDataDto.class)).thenReturn(dto);

		String response = vanDCController.postVanBdiReplicationData(replication);

		assertEquals("Success", response);
		verify(kafkaMessageOrchestrator, times(1)).orchestrateResponseAndReplication(VanBdiMessageType.REPLICATION,
				dto);
	}
	
	@Test
	void testPostVanBdiResponseData() {
		String response = "{}";
		VanDCDataDto dto = new VanDCDataDto();

		when(gson.fromJson(response, VanDCDataDto.class)).thenReturn(dto);

		String result = vanDCController.postVanBdiResponseData(response);

		assertEquals("Success", result);
		verify(kafkaMessageOrchestrator, times(1)).orchestrateResponseAndReplication(VanBdiMessageType.RESPONSE, dto);
	}

	@Test
	void testPostVandcReplication() {
		String response = "{}";
		VanDCDataDto dto = new VanDCDataDto();

		when(gson.fromJson(response, VanDCDataDto.class)).thenReturn(dto);

		String result = vanDCController.postVandcReplication(response);

		assertEquals("Success", result);
		verify(replicationService, times(1)).replicate(List.of(dto));
	}

	@Test
	void testPostCesarDataXml() {
		OrderReplication cesarReplicationDto = new OrderReplication();

		ResponseEntity<String> response = vanDCController.postCesarDataXml(cesarReplicationDto);

		assertEquals("Success", response.getBody());
		verify(cesarService, times(1)).processReplication(cesarReplicationDto);
	}
}