package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.OrderRequestValidation;
import com.mercedesbenz.om.common.service.OrderRequestValidationService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.OrderRequestValidationController;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class OrderRequestValidationControllerTest extends AbstractControllerTest {

  public static final String API_ORDER_REQUEST_VALIDATION_V_1 = "/api/order-request-validation/v1";
  private static final long ID = 1111_1111L;
  private static final long BRAND_ID = 1L;
  private static final String RANGE = "VS01";
  private static final long REQUESTED_DELIVERY_LEAD_TIME = 80L;
  private static final long BUILDABILITY_CHECK_LEAD_TIME = 100L;
  @Autowired
  private final Gson gson = new Gson();
  @Autowired
  private final MockData mockData = new MockData();
  @Mock
  private OrderRequestValidationService orderRequestValidationService;

  @Override
  public Object getController() {
    return new OrderRequestValidationController(orderRequestValidationService);
  }

  @Test
  void allTest() throws Exception {
    var response = List.of(orderRequestValidationMock());
    when(orderRequestValidationService.all(anyLong(), anyString()))
        .thenReturn(response);
    mockMvc.perform(get(API_ORDER_REQUEST_VALIDATION_V_1)
               .param("brandId", String.valueOf(ID))
               .param("query", "")
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").isArray())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0].id").value(ID))
           .andExpect(jsonPath("$.[0].range").value(RANGE))
           .andExpect(
               jsonPath("$.[0].requestedDeliveryLeadTime").value(REQUESTED_DELIVERY_LEAD_TIME))
           .andExpect(
               jsonPath("$.[0].buildabilityCheckLeadTime").value(BUILDABILITY_CHECK_LEAD_TIME))
           .andExpect(jsonPath("$.[0].active").value(String.valueOf(ACTIVE)));
  }

  @Test
  void deleteByIdTest() throws Exception {
    var idSetRequest = mockData.getExportIdSetRequest();
    doNothing().when(orderRequestValidationService)
               .deleteByIds(idSetRequest.getIds());

    mockMvc.perform(delete(API_ORDER_REQUEST_VALIDATION_V_1)
               .content(gson.toJson(idSetRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());
  }

  @Test
  void createOrUpdateTest() throws Exception {
    var response = orderRequestValidationMock();
    when(orderRequestValidationService.createOrUpdate(response))
        .thenReturn(orderRequestValidationMock());

    mockMvc.perform(post(API_ORDER_REQUEST_VALIDATION_V_1 + "/create-or-update")
               .content(gsonMock())
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(ID))
           .andExpect(jsonPath("$.range").value(RANGE))
           .andExpect(jsonPath("$.requestedDeliveryLeadTime").value(REQUESTED_DELIVERY_LEAD_TIME))
           .andExpect(jsonPath("$.buildabilityCheckLeadTime").value(BUILDABILITY_CHECK_LEAD_TIME))
           .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));
  }

  @Test
  void getTimeSpanTest() throws Exception {
    when(orderRequestValidationService.getTimeSpan(BRAND_ID, RANGE))
        .thenReturn(REQUESTED_DELIVERY_LEAD_TIME);
    mockMvc.perform(get(API_ORDER_REQUEST_VALIDATION_V_1 + "/time-span")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("range", RANGE)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").value(REQUESTED_DELIVERY_LEAD_TIME));
  }

  OrderRequestValidation orderRequestValidationMock() {
    return OrderRequestValidation.builder()
                                 .id(ID)
                                 .range(RANGE)
                                 .requestedDeliveryLeadTime(REQUESTED_DELIVERY_LEAD_TIME)
                                 .buildabilityCheckLeadTime(BUILDABILITY_CHECK_LEAD_TIME)
                                 .brand(Brand.builder()
                                             .id(BRAND_ID)
                                             .build())
                                 .active(ACTIVE)
                                 .build();
  }

  String gsonMock() {
    return gson.toJson(orderRequestValidationMock());
  }
}
