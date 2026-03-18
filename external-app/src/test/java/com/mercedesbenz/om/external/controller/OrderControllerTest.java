package com.mercedesbenz.om.external.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercedesbenz.om.common.dto.MasterDataOrderRequest;
import com.mercedesbenz.om.common.dto.SessionOrderRequest;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockData;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.OrderController;

@SpringBootTest
@ContextConfiguration(classes =MockedDataSource.class)
class OrderControllerTest extends AbstractControllerTest {

	@Mock
	private OrderService orderService;

	@Autowired
	private MockData mockData;

	private static final String API_URL = "/api/order/v1";
	private static ObjectMapper objectMapper;

	@BeforeAll
	static void setUp() {
		objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());
	}

	@Override
	public Object getController() {
		return new OrderController(orderService);
	}

	@Test
	void testSuccessOrderFromMasterData() throws Exception {
		var orderList = mockData.getOrder();
		var orderResponseList = mockData.getApiV1OrderDto();
		var req = new MasterDataOrderRequest();
		req.setLanguage("EN");
		req.setMasterDataId(2l);
		req.setRequestedDeliveryDate(LocalDate.now());
		req.setTargetCountry("DE");
		req.setVehiclesToOrder(2);

		when(orderService.createFromMasterData(req)).thenReturn(orderList);
		mockMvc.perform(post(API_URL).characterEncoding(OmConstants.UTF8).content(objectMapper.writeValueAsString(req))
				.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$[0].baseVehiclePrice").value(orderResponseList.get(0).getBaseVehiclePrice()))
				.andExpect(jsonPath("$[0].consumingMarket").value(orderResponseList.get(0).getConsumingMarket()))
				.andExpect(jsonPath("$[0].vehicleConfiguration.modelName")
						.value(orderResponseList.get(0).getVehicleConfiguration().getModelName()));
	}

	@Test
	void testSuccessOrderFromSession() throws Exception {
		var orderList = mockData.getOrder();
		var orderResponseList = mockData.getApiV1OrderDto();
		var req = new SessionOrderRequest();
		req.setLanguage("EN");
		req.setId(2l);
		req.setComment("Test comment");
		req.setVehiclesToOrder(2);

		when(orderService.create(req)).thenReturn(orderList);
		mockMvc.perform(post(API_URL + "/configuration").characterEncoding(OmConstants.UTF8)
				.content(objectMapper.writeValueAsString(req)).contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON_VALUE)).andExpect(status().isCreated())
				.andExpect(jsonPath("$[0].baseVehiclePrice").value(orderResponseList.get(0).getBaseVehiclePrice()))
				.andExpect(jsonPath("$[0].consumingMarket").value(orderResponseList.get(0).getConsumingMarket()))
				.andExpect(jsonPath("$[0].vehicleConfiguration.modelName")
						.value(orderResponseList.get(0).getVehicleConfiguration().getModelName()));

	}

	@Test
	void testFailureOrder() throws Exception {
		var orderList = mockData.getOrder();
		when(orderService.create(null)).thenReturn(orderList);
		mockMvc.perform(post(API_URL + "configuration").characterEncoding(OmConstants.UTF8)
				.content(objectMapper.writeValueAsString(null)).contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON_VALUE)).andExpect(status().is4xxClientError());
	}

	@Test
	void testDiscrepancy_Success() throws Exception {
		var ids = List.of("ORDER-001", "ORDER-002", "ORDER-003");
		var request = new IdSetRequest<>(ids);

		doNothing().when(orderService).reconcileOrderConfigs(ids);

		mockMvc.perform(post(API_URL + "/reconcile-order-config")
				.characterEncoding(OmConstants.UTF8)
				.content(objectMapper.writeValueAsString(request))
				.contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk())
				.andExpect(content().string("Success"));

		verify(orderService).reconcileOrderConfigs(ids);
	}

	@Test
	void testDiscrepancy_EmptyIds() throws Exception {
		var request = new IdSetRequest<>(List.of());

		doNothing().when(orderService).reconcileOrderConfigs(anyList());

		mockMvc.perform(post(API_URL + "/reconcile-order-config")
				.characterEncoding(OmConstants.UTF8)
				.content(objectMapper.writeValueAsString(request))
				.contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk())
				.andExpect(content().string("Success"));

		verify(orderService).reconcileOrderConfigs(List.of());
	}

	@Test
	void testDiscrepancy_MissingRequestBody() throws Exception {
		mockMvc.perform(post(API_URL + "/reconcile-order-config")
				.characterEncoding(OmConstants.UTF8)
				.contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().is4xxClientError());
	}
}
