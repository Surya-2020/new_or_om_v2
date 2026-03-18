package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.response.AssignResponse;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.DeliveryLocationService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.DeliveryLocationController;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class DeliveryLocationControllerTest extends AbstractControllerTest {

  public static final String API_DELIVERY_LOCATION_V_1 = "/api/delivery-location/v1";
  private static final long BRAND_ID = 1L;
  private static final long ID = 1L;
  private static final long NOT_EXISTING_ID = 2L;
  private static final String ASSIGN_RESPONSE = "test-AssignResponse";
  @Autowired
  private final MockData mockData = new MockData();
  @Autowired
  private final Gson gson = new Gson();
  @Mock
  private DeliveryLocationService deliveryLocationService;
  @Mock
  private AuthorityHelper authorityHelper;

  @Override
  public Object getController() {
    return new DeliveryLocationController(deliveryLocationService, authorityHelper);
  }

  @Test
  void searchTest() throws Exception {
    var mock = mockData.getDeliveryLocation();
    var response = List.of(mock);
    when(deliveryLocationService.search(BRAND_ID, "abc", ACTIVE))
        .thenReturn(response);
    mockMvc.perform(get(API_DELIVERY_LOCATION_V_1 + "/search")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("query", "abc")
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0].id").value(mock.getId()))
           .andExpect(jsonPath("$.[0].tosKey").value(mock.getTosKey()))
           .andExpect(jsonPath("$.[0].baumuster").value(mock.getBaumuster()));
  }

  @Test
  void allTest() throws Exception {
    var mock = mockData.getDeliveryLocation();
    var response = List.of(mock);
    var page = new PageImpl<>(response);
    when(deliveryLocationService.all(BRAND_ID, 0, 25))
        .thenReturn(page);
    mockMvc.perform(get(API_DELIVERY_LOCATION_V_1)
               .param("brandId", String.valueOf(BRAND_ID))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.content.length()").value(response.size()))
           .andExpect(jsonPath("$.content[0].id").value(mock.getId()))
           .andExpect(jsonPath("$.content[0].tosKey").value(mock.getTosKey()))
           .andExpect(jsonPath("$.content[0].baumuster").value(mock.getBaumuster()));
  }

  @Test
  void findByIdTest() throws Exception {
    var mock = mockData.getDeliveryLocation();
    when(deliveryLocationService.findById(ID))
        .thenReturn(mock);
    mockMvc.perform(get(API_DELIVERY_LOCATION_V_1 +"/"+ ID)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.tosKey").value(mock.getTosKey()))
           .andExpect(jsonPath("$.baumuster").value(mock.getBaumuster()));
  }

  @Test
  void createTest() throws Exception {
    var mock = mockData.getDeliveryLocation();
    ArgumentCaptor<DeliveryLocation> captor = ArgumentCaptor.forClass(DeliveryLocation.class);

    when(deliveryLocationService.create(captor.capture()))
        .thenReturn(mock);

    mockMvc.perform(post(API_DELIVERY_LOCATION_V_1)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isCreated())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.tosKey").value(mock.getTosKey()))
           .andExpect(jsonPath("$.baumuster").value(mock.getBaumuster()))
           .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));

    assertEquals(mock.getId(), captor.getValue()
                                     .getId());
    assertEquals(mock.getTosKey(), captor.getValue()
                                         .getTosKey());
    assertEquals(mock.getBaumuster(), captor.getValue()
                                            .getBaumuster());
    assertEquals(mock.isActive(), captor.getValue()
                                        .isActive());
  }

  @Test
  void createOrUpdateTest() throws Exception {
    var mock = mockData.getDeliveryLocation();
    var deliveryLocationCreateRequest = mockData.getDeliveryLocationCreateRequest();
    when(deliveryLocationService.createOrUpdate(deliveryLocationCreateRequest))
        .thenReturn(mock.getId());

    mockMvc.perform(post(API_DELIVERY_LOCATION_V_1 + "/create-or-update")
               .content(gson.toJson(deliveryLocationCreateRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isCreated())
           .andExpect(jsonPath("$").value(mock.getId()));
  }

  @Test
  void updateTest() throws Exception {
    var mock = mockData.getDeliveryLocation();
    var captor = ArgumentCaptor.forClass(DeliveryLocation.class);

    when(deliveryLocationService.update(eq(ID), captor.capture()))
        .thenReturn(mock);

    mockMvc.perform(put(API_DELIVERY_LOCATION_V_1 + "/"+ID)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.tosKey").value(mock.getTosKey()))
           .andExpect(jsonPath("$.baumuster").value(mock.getBaumuster()))
           .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));

    assertEquals(mock.getId(), captor.getValue()
                                     .getId());
    assertEquals(mock.getTosKey(), captor.getValue()
                                         .getTosKey());
    assertEquals(mock.getBaumuster(), captor.getValue()
                                            .getBaumuster());
    assertEquals(mock.isActive(), captor.getValue()
                                        .isActive());

  }

  @Test
  void updateTest_NotFound() throws Exception {
    var mock = mockData.getDeliveryLocation();
    when(deliveryLocationService.update(NOT_EXISTING_ID, mock))
        .thenThrow(EntityNotFoundException.class);

    mockMvc.perform(put(API_DELIVERY_LOCATION_V_1 + "/"+NOT_EXISTING_ID)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isNotFound());
  }

  @Test
  void deleteTest() throws Exception {
    var brandId = 2;
    var idSetRequest = mockData.getExportIdSetRequest();
    when(deliveryLocationService
        .deleteOrUndoByIds(idSetRequest.getIds(), ACTIVE, brandId))
        .thenReturn(new AssignResponse(ASSIGN_RESPONSE));

    mockMvc.perform(delete(API_DELIVERY_LOCATION_V_1)
               .param("active", String.valueOf(ACTIVE))
               .param("brandId", String.valueOf(brandId))
               .content(gson.toJson(idSetRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.message").value(ASSIGN_RESPONSE));

    verify(deliveryLocationService, times(1)).deleteOrUndoByIds(idSetRequest.getIds(), ACTIVE,
        brandId);
  }
}
