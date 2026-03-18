package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_DELIVERY_PLAN_FILENAME;
import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.fge.jsonpatch.JsonPatch;
import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanStatus;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.DeliveryPlanService;
import com.mercedesbenz.om.internal.NotificationWebSocketHandler;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.DeliveryPlanController;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class DeliveryPlanControllerTest extends AbstractControllerTest {

  public static final String API_DELIVERY_PLAN_V_1 = "/api/delivery-plan/v1/";
  private static final String CSV_CONTENT = """
      Month,Vehicle Class,Vehicle Body,Baumuster,NST,Portfolio Model Name,Holding period,Vehicle Net Price,Color,Monthly Planned Volumes,Monthly PDI
      Jan,Sprinter,Tourer,90773313,O5B,Sprinter Tourer PRO 317 CDI standard,0,"36.586,46",arctic white,0,0
      """;
  private static final long BRAND_ID = 1L;
  private static final long ID = 1L;
  private static final int YEAR = LocalDate.now()
                                           .getYear();
  private static final String LANGUAGE = "en";

  @Mock
  private AuthorityHelper authorityHelper;
  @Mock
  private DeliveryPlanService deliveryPlanService;
  @Mock
  private NotificationWebSocketHandler notificationWebSocketHandler;
  @Autowired
  private static ObjectMapper objectMapper;
  @Autowired
  private final MockData mockData = new MockData();
  @Autowired
  private final Gson gson = new Gson();

  @BeforeAll
  static void setUp() {
    objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
  }

  @Override
  public Object getController() {
    return new DeliveryPlanController(authorityHelper, deliveryPlanService, notificationWebSocketHandler);
  }

  @Test
  void searchTest() throws Exception {
    var mock = mockData.getDeliveryPlan();
    when(deliveryPlanService.internalSearch(BRAND_ID, YEAR, LANGUAGE))
        .thenReturn(mock);
    mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "search")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("year", String.valueOf(YEAR))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.vehicleRequest.length()").value(mock.getVehicleRequest()
                                                                      .size()))
           .andExpect(jsonPath("$.newSalesTypesAvailable").value(mock.isNewSalesTypesAvailable()));
  }

  @Test
  void historyTest() throws Exception {
    var mock = mockData.getDeliveryPlan();
    var response = List.of(mock);
    when(deliveryPlanService.history(BRAND_ID, YEAR, LANGUAGE))
        .thenReturn(response);
    mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "history")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("year", String.valueOf(YEAR))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0].id").value(mock.getId()))
           .andExpect(jsonPath("$.[0].vehicleRequest.length()").value(mock.getVehicleRequest()
                                                                          .size()))
           .andExpect(
               jsonPath("$.[0].newSalesTypesAvailable").value(mock.isNewSalesTypesAvailable()));
  }

  @Test
  void saveTest() throws Exception {
    var mock = mockData.getDeliveryPlan();
    when(deliveryPlanService.save(ID, DeliveryPlanStatus.SAVED, mock.getVehicleRequest()))
        .thenReturn(mock);
    doNothing().when(notificationWebSocketHandler).broadcastOnEvent();
    mockMvc.perform(put(API_DELIVERY_PLAN_V_1 + ID + "/SAVED")
               .content(gson.toJson(mock.getVehicleRequest()))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.vehicleRequest.length()").value(mock.getVehicleRequest()
                                                                      .size()))
           .andExpect(jsonPath("$.newSalesTypesAvailable").value(mock.isNewSalesTypesAvailable()));
    verify(notificationWebSocketHandler, times(1)).broadcastOnEvent();
  }

  @Test
  void exportTest() throws Exception {
    var brandId = 2;
    var year = LocalDate.now()
                        .getYear();
    when(deliveryPlanService.export(brandId, year, CSV)).thenReturn(CSV_CONTENT.getBytes());
    mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "export")
               .param("brandId", String.valueOf(brandId))
               .param("year", String.valueOf(year))
               .param("fileType", CSV.name()))
           .andExpect(status().isOk())
           .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
               deliveryPlanService.getFileName(brandId, year,
                   ATTACHMENT_DELIVERY_PLAN_FILENAME + CSV.getExtension())))
           .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
               HttpHeaders.CONTENT_DISPOSITION));
    verify(deliveryPlanService, times(1)).export(brandId, year, CSV);
  }

  @Test
  void testPatch() throws Exception {
    var mock = mockData.getDeliveryPlan();
    var patchJson = "[{\"op\":\"replace\",\"path\":\"/reviewed\",\"value\":true}]";
    var patch = JsonPatch.fromJson(objectMapper.readTree(patchJson));
    when(deliveryPlanService.patch(anyLong(), any(String.class))).thenReturn(mock);
    mockMvc.perform(patch(API_DELIVERY_PLAN_V_1 + ID).characterEncoding(UTF8)
                                                     .content(
                                                         objectMapper.writeValueAsString(patch))
                                                     .contentType("application/json-patch+json")
                                                     .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.newSalesTypesAvailable").value(mock.isNewSalesTypesAvailable()));
  }
}


