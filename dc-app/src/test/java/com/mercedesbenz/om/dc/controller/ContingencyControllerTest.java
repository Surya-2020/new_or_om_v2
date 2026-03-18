package com.mercedesbenz.om.dc.controller;

import com.mercedesbenz.om.common.dto.contingency.ContingencyDto;
import com.mercedesbenz.om.dc.service.ContingencyDCService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ContingencyControllerTest {

	@Mock
	private ContingencyDCService contingencyDCService;

	@InjectMocks
	private ContingencyController contingencyController;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void testProcess() {

		List<ContingencyDto> inputList = getMockData();
		List<ContingencyDto> expectedList = getMockData();

		when(contingencyDCService.process(inputList)).thenReturn(expectedList);
		ResponseEntity<List<ContingencyDto>> response = contingencyController.process(inputList);
		assertEquals(expectedList, response.getBody());
		verify(contingencyDCService, times(1)).process(inputList);
	}

	private List<ContingencyDto> getMockData() {
		ContingencyDto dto1 = new ContingencyDto();
		dto1.setDealNumber("test");
		dto1.setBaumuster("90763452");
		dto1.setModel("test-model");
		dto1.setValidFrom("2025-02-23");
		dto1.setValidTo("2025-03-25");

		ContingencyDto dto2 = new ContingencyDto();
		dto2.setDealNumber("test");
		dto2.setBaumuster("90763443");
		dto2.setModel("test-model-2");
		dto2.setValidFrom("2025-02-25");
		dto2.setValidTo("2025-03-27");
		return List.of(dto1, dto2);

	}

}