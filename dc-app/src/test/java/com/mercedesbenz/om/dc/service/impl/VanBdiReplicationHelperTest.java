package com.mercedesbenz.om.dc.service.impl;

import com.mercedesbenz.om.common.dto.vandc.Afab;
import com.mercedesbenz.om.common.dto.vandc.OrderConfigEquipment;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.dc.replication.VanBdiReplicationHelper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VanBdiReplicationHelperTest {

	private VanDCDataDto vanDCData;
	private VanBdiReplicationHelper vanBdiReplicationHelper;

	@BeforeEach
	void setUp() {
		vanDCData = mock(VanDCDataDto.class);
		vanBdiReplicationHelper = VanBdiReplicationHelper.of(vanDCData);
	}

	@Test
	void testGetOptionCodes() {

		OrderConfigEquipment equipment1 = new OrderConfigEquipment("CODE1", "TYPE1");
		OrderConfigEquipment equipment2 = new OrderConfigEquipment("CODE2", "2");
		when(vanDCData.getOrderConfigEquipments()).thenReturn(List.of(equipment1, equipment2));

		List<String> optionCodes = vanBdiReplicationHelper.getOptionCodes();

		assertNotNull(optionCodes);
		assertEquals(1, optionCodes.size());
		assertTrue(optionCodes.contains("CODE1"));
	}

	@Test
	void testGetConsumingMarket() {

		when(vanDCData.getConsumingMarket()).thenReturn("EU");

		String consumingMarket = vanBdiReplicationHelper.getConsumingMarket();

		assertNotNull(consumingMarket);
		assertEquals("EU", consumingMarket);
	}

	@Test
	void testGetColor() {

		OrderConfigEquipment equipment1 = new OrderConfigEquipment("CODE1", "TYPE1");
		OrderConfigEquipment equipment2 = new OrderConfigEquipment("test-color", "2");
		when(vanDCData.getOrderConfigEquipments()).thenReturn(List.of(equipment1, equipment2));

		Optional<String> color = vanBdiReplicationHelper.getColor();

		assertTrue(color.isPresent());
		assertEquals("test-color", color.get());
	}
	
	@Test
	void testFailures() {
		when(vanDCData.getAfab()).thenReturn(null);
		LocalDate deliveryPeriod = vanBdiReplicationHelper.getDeliveryPeriod();
		LocalDate factoryDelvStartDate =vanBdiReplicationHelper.getFactoryDeliveryStartDate();
		LocalDate productionDate =vanBdiReplicationHelper.getProductionCompleteDate();
		String invoice=vanBdiReplicationHelper.getInvoiceNo();
		assertNull(deliveryPeriod);
		assertNull(factoryDelvStartDate);
		assertNull(productionDate);
		assertNull(invoice);
	}
	
	

	@Test
	void testGetDeliveryPeriod() {

		Afab afab = new Afab();
		afab.setDeliveryPeriodVanbdi("2025-07-21");
		when(vanDCData.getAfab()).thenReturn(afab);

		LocalDate deliveryPeriod = vanBdiReplicationHelper.getDeliveryPeriod();

		assertNotNull(deliveryPeriod);
		assertEquals(LocalDate.of(2025, 07, 21), deliveryPeriod);
	}
	
	@Test
	void testGetTakeOverDate() {

		Afab afab = new Afab();
		afab.setTakeoverDateVanbdi("2025-07-21");
		when(vanDCData.getAfab()).thenReturn(afab);

		LocalDate takeoverDate = vanBdiReplicationHelper.getPdi();

		assertNotNull(takeoverDate);
		assertEquals(LocalDate.of(2025, 07, 21), takeoverDate);
	}
}