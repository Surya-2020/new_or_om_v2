package com.mercedesbenz.om.external.controller;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_DELIVERY_PLAN_FILENAME;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercedesbenz.om.common.dto.response.ApiV1OrderResponse;
import com.mercedesbenz.om.common.entity.DeliveryPlan;
import com.mercedesbenz.om.common.entity.json.VehicleRequest;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.DeliveryPlanService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.external.NotificationWebSocketHandler;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.DeliveryPlanController;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class DeliveryPlanControllerTest extends AbstractControllerTest {

  public static final String API_DELIVERY_PLAN_V_1 = "/api/delivery-plan/v1";
  private static final String CSV_CONTENT = """
      Month,Vehicle Class,Vehicle Body,Baumuster,NST,Portfolio Model Name,Holding period,Vehicle Net Price,Color,Monthly Planned Volumes,Monthly PDI
      Jan,Sprinter,Tourer,90773313,O5B,Sprinter Tourer PRO 317 CDI standard,0,"36.586,46",arctic white,0,0
      """;
    private static final String BRAND_ID = "1";
    private static final String LANG = "EN";
    private static final int YEAR = 2023;
    private static ObjectMapper objectMapper;
    private static final long ID = 101;

  @Mock
  private AuthorityHelper authorityHelper;
  @Mock
  private DeliveryPlanService deliveryPlanService;
  @Mock
  private NotificationWebSocketHandler notificationWebSocketHandler;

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
  void exportTest() throws Exception {
    long brandId = 2;
    int year = LocalDate.now()
                        .getYear();
    FileType fileType = CSV;
    when(deliveryPlanService.export(brandId, year, fileType)).thenReturn(CSV_CONTENT.getBytes());
    mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/export")
               .param("brandId", String.valueOf(brandId))
               .param("year", String.valueOf(year))
               .param("fileType", fileType.name()))
           .andExpect(status().isOk())
           .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
               deliveryPlanService.getFileName(brandId, year,
                   ATTACHMENT_DELIVERY_PLAN_FILENAME + fileType
                       .getExtension())))
           .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
               HttpHeaders.CONTENT_DISPOSITION));
    verify(deliveryPlanService, times(1)).export(brandId, year, fileType);
  }

    @Test
    void searchTestSuccess1() throws Exception {
        var mock = getMock();
        when(deliveryPlanService.externalSearch(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/search")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("year", String.valueOf(YEAR))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isOk())
               .andExpect(jsonPath("id").value(mock.getId()));
    }
    @Test
    void searchTestSuccess2() throws Exception {
        var mock = getMock();
        when(deliveryPlanService.externalSearch(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/search")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("year", String.valueOf(1900))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isOk())
               .andExpect(jsonPath("id").value(mock.getId()));
    }
    @Test
    void searchTestSuccess3() throws Exception {
        var mock = getMock();
        when(deliveryPlanService.externalSearch(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/search")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("year", String.valueOf(2100))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isOk())
               .andExpect(jsonPath("id").value(mock.getId()));
    }
    @Test
    void searchTestFailure1() throws Exception {
        var mock = getMock();
        when(deliveryPlanService.externalSearch(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/search")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("year", String.valueOf(2101))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isBadRequest());
    }
    @Test
    void searchTestFailure2() throws Exception {
        var mock = getMock();
        when(deliveryPlanService.externalSearch(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/search")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("year", String.valueOf(1899))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isBadRequest());
    }
    @Test
    void searchTestFailure3() throws Exception {
        var mock = getMock();
        when(deliveryPlanService.externalSearch(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/search")
                   .param("year", String.valueOf(ID))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isBadRequest());
    }
    @Test
    void searchTestFailure4() throws Exception {
        var mock = getMock();
        when(deliveryPlanService.externalSearch(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/search")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isBadRequest());
    }
    @Test
    void searchTestFailure5() throws Exception {
        var mock = getMock();
        when(deliveryPlanService.externalSearch(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/search")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("year", String.valueOf(ID))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isBadRequest());
    }


    @Test
    void historyTestSuccess1() throws Exception {
        var mock = List.of(getMock(),getMock());
        when(deliveryPlanService.history(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/history")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("year", String.valueOf(YEAR))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.length()").value(mock.size()));
    }
    @Test
    void historyTestSuccess2() throws Exception {
        var mock = List.of(getMock(),getMock());
        when(deliveryPlanService.history(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/history")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("year", String.valueOf(1900))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.length()").value(mock.size()));
    }
    @Test
    void historyTestSuccess3() throws Exception {
        var mock = List.of(getMock(),getMock());
        when(deliveryPlanService.history(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/history")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("year", String.valueOf(2100))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.length()").value(mock.size()));
    }

    @Test
    void historyTestFailure1() throws Exception {
        var mock = List.of(getMock(),getMock());
        when(deliveryPlanService.history(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/history")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("year", String.valueOf(1899))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isBadRequest());
    }

    @Test
    void historyTestFailure2() throws Exception {
        var mock = List.of(getMock(),getMock());
        when(deliveryPlanService.history(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/history")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("year", String.valueOf(2101))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isBadRequest());
    }
    @Test
    void historyTestFailure3() throws Exception {
        var mock = List.of(getMock(),getMock());
        when(deliveryPlanService.history(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/history")
                   .param("year", String.valueOf(2023))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isBadRequest());
    }
    @Test
    void historyTestFailure4() throws Exception {
        var mock = List.of(getMock(),getMock());
        when(deliveryPlanService.history(anyLong(),anyInt(),anyString())).thenReturn(mock);
        mockMvc.perform(get(API_DELIVERY_PLAN_V_1 + "/history")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("language", String.valueOf(LANG))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isBadRequest());
    }

    @Test
    void saveSuccess1() throws Exception {
        var mock = getMock();
        var vehicleRequest = List.of(VehicleRequest.builder().baumuster("123").build());
        when(deliveryPlanService.save(anyLong(),any(),any())).thenReturn(mock);
        doNothing().when(notificationWebSocketHandler).broadcastOnEvent();
        mockMvc.perform(put(API_DELIVERY_PLAN_V_1 + "/1/APPROVED")
                   .content(objectMapper.writeValueAsString(vehicleRequest))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isOk());
        verify(notificationWebSocketHandler, times(1)).broadcastOnEvent();
    }
    @Test
    void saveSuccess2() throws Exception {
        var mock = getMock();
        var vehicleRequest = List.of(VehicleRequest.builder().baumuster("123").build());
        when(deliveryPlanService.save(anyLong(),any(),any())).thenReturn(mock);
        doNothing().when(notificationWebSocketHandler).broadcastOnEvent();
        mockMvc.perform(put(API_DELIVERY_PLAN_V_1 + "/1/SAVED")
                   .content(objectMapper.writeValueAsString(vehicleRequest))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isOk());
        verify(notificationWebSocketHandler, times(1)).broadcastOnEvent();
    }

    @Test
    void saveFailure1() throws Exception {
        var mock = getMock();
        var vehicleRequest = List.of(VehicleRequest.builder().build());
        when(deliveryPlanService.save(anyLong(),any(),any())).thenReturn(mock);
        doNothing().when(notificationWebSocketHandler).broadcastOnEvent();
        mockMvc.perform(put(API_DELIVERY_PLAN_V_1 + "/1/UNSAVED")
                   .content(objectMapper.writeValueAsString(vehicleRequest))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isBadRequest());
    }

    @Test
    void updateCommentSuccess1() throws Exception {
        when(deliveryPlanService.updateComment(anyLong(),any())).thenReturn(ID);
        doNothing().when(notificationWebSocketHandler).broadcastOnEvent();
        mockMvc.perform(patch(API_DELIVERY_PLAN_V_1 + "/"+ID)
                   .param("comment", "new comment")
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isOk())
               .andExpect(content().json(String.valueOf(ID)));
        verify(notificationWebSocketHandler, times(1)).broadcastOnEvent();
    }
    @Test
    void updateCommentFailure1() throws Exception {
        when(deliveryPlanService.updateComment(anyLong(),any())).thenReturn(ID);
        doNothing().when(notificationWebSocketHandler).broadcastOnEvent();
        mockMvc.perform(patch(API_DELIVERY_PLAN_V_1 + "/"+ID)
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isBadRequest());
    }
    
    @Test
    void createByDeliveryPlanTest() throws Exception {  
    	 mockMvc.perform(post(API_DELIVERY_PLAN_V_1 + "/orders")
    			 .param("deliveryPlanId", String.valueOf(ID))
                 .characterEncoding(OmConstants.UTF8)
                 .contentType(MediaType.APPLICATION_JSON)
                 .accept(MediaType.APPLICATION_JSON_VALUE))
             .andExpect(status().isCreated());
      verify(deliveryPlanService, times(1)).createOrdersFromDeliveryPlan(ID);
            
    }

    DeliveryPlan getMock(){
        return DeliveryPlan.builder().id(1L)
                           .build();
    }
}


