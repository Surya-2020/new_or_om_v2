package com.mercedesbenz.om.external.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercedesbenz.om.common.dto.SessionOrderRequest;
import com.mercedesbenz.om.common.dto.amend.OrderRequestId;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.response.ApiV1OrderResponse;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.OrderTransferService;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.CreateOrderController;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class CreateOrderControllerTest extends AbstractControllerTest {

    private static final String API_CREATE_ORDER_V1 = "/api/create-order/v1";
    private static ObjectMapper objectMapper;

    @Mock
    private OrderService orderService;

    @Mock
    private OrderTransferService orderTransferService;

    @Mock
    private OrderRepository repository;

    @BeforeAll
    static void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Override
    public Object getController() {
        return new CreateOrderController(orderService, orderTransferService, repository);
    }

    @Test
    void createBySession_shouldReturnCreatedAndOrderResponses() throws Exception {
        var request = SessionOrderRequest.builder()
                .id(1L)
                .vehiclesToOrder(1)
                .language("EN")
                .comment("test")
                .build();

        var order = Order.builder()
                .id(99L)
                .vehicleConfiguration(VehicleConfiguration.builder().configurationId("cfg-1").build())
                .vehicleContracts(VehicleContracts.builder().build())
                .baseVehiclePrice(BigDecimal.valueOf(1000))
                .additionalOptionsPrice(0d)
                .totalVehiclePrice(1000d)
                .build();

        when(orderService.createClone(any(SessionOrderRequest.class))).thenReturn(List.of(order));

        mockMvc.perform(post(API_CREATE_ORDER_V1 + "/session-request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].orderNumber").doesNotExist());
    }

    @Test
    void transferToAfab_whenOrderFound_shouldTransferAndReturnSuccess() throws Exception {
        long orderId = 5L;
        var order = Order.builder()
                .id(orderId)
                .vehicleConfiguration(VehicleConfiguration.builder().configurationId("cfg").build())
                .vehicleContracts(VehicleContracts.builder().build())
                .baseVehiclePrice(BigDecimal.valueOf(1))
                .additionalOptionsPrice(0d)
                .totalVehiclePrice(1d)
                .build();

        when(repository.findById(orderId)).thenReturn(Optional.of(order));

        mockMvc.perform(post(API_CREATE_ORDER_V1 + "/transfer-request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(OrderRequestId.builder().orderId(orderId).build()))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("Success"));

        verify(orderTransferService).transfer(order);
    }

    @Test
    void transferToAfab_whenOrderNotFound_shouldNotTransferAndReturnSuccess() throws Exception {
        long orderId = 6L;
        when(repository.findById(orderId)).thenReturn(Optional.empty());

        mockMvc.perform(post(API_CREATE_ORDER_V1 + "/transfer-request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(OrderRequestId.builder().orderId(orderId).build()))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("Success"));

        verify(orderTransferService, never()).transfer(any());
    }
}

