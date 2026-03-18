package com.mercedesbenz.om.external.controller;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercedesbenz.om.common.dto.bulkorder.BulkOrderDetailsDto;
import com.mercedesbenz.om.common.dto.bulkorder.BulkOrderDto;
import com.mercedesbenz.om.common.dto.request.ExportIdSetRequest;
import com.mercedesbenz.om.common.entity.BulkOrderDetails;
import com.mercedesbenz.om.common.entity.BulkOrderMaster;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.service.BulkOrderService;
import com.mercedesbenz.om.common.service.SalesOrderService;
import com.mercedesbenz.om.common.service.UserNotificationService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.external.NotificationWebSocketHandler;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.BulkOrderController;


@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class BulkOrderControllerTest extends AbstractControllerTest {

  @Mock
  private BulkOrderService bulkOrderService;
  @Mock
  private SalesOrderService salesOrderService;
  @Mock
  private NotificationWebSocketHandler notificationWebSocketHandler;
  @Mock
  private UserNotificationService userNotificationService;

  public static final String API_BULK_ORDER_V1 = "/api/bulk-order/v1";
  private static ObjectMapper objectMapper;
  private static final String CSV_CONTENT = """
          ID,Range,Baumuster,NST,Portfolio Model Name,Type-Restriction,Base Vehicle Price non-disc.,\"Base Vehicle Discount, %\",Base Vehicle Price disc.,Total Options Price non-disc.,\"Option Discount, %\",Total Options Price disc.,Total Vehicle Price,Total Vehicle Price disc.,Total Extra's Price,Total Vehicle Price disc. incl Extras,Selected Equipment,Optional Equipment,Valid From,Valid To,Status\n
          "100092,VS11,42069513,OEA,eCitan Panel Vanlong,M6E,\"37.740,00\",10,\"33.966,00\",\"0,00\",10,\"0,00\",\"37.740,00\",\"33.966,00\",,,,01.04.2024,30.09.2024,Activated\n""";


  @Override
  public Object getController() {
    return new BulkOrderController(bulkOrderService, salesOrderService, notificationWebSocketHandler, userNotificationService);
  }

  @BeforeAll
  static void setUp() {
    objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());

  }
  
  @Test
  void uploadExcelTest() throws Exception {
    var mockFile = new MockMultipartFile("file", "test.xlsx",
            "application/","test data".getBytes());
    when(bulkOrderService.processExcel(any(), anyLong(), any(), any())).thenReturn(2L);
    mockMvc.perform(multipart(API_BULK_ORDER_V1+"/upload")
                    .file(mockFile)
                    .param("brandId", "5")
                    .param("language", "EN")
                    .param("userId", "test")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value(2L));
  }

  @Test
  void placeBulkOrdersTest() throws Exception {
	when(bulkOrderService.getBulkOrderMaster(anyLong())).thenReturn(Optional.of(BulkOrderMaster.builder().id(2l).build() ));
	when(bulkOrderService.getBulkOrderDetails(anyLong())).thenReturn(List.of(BulkOrderDetails.builder().id(9L).build()));
	when(bulkOrderService.placeBulkOrders(anyLong())).thenReturn(2L);
    mockMvc.perform(post(API_BULK_ORDER_V1+"/place-bulk-orders")
                    .param("brandId", "5")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value(2L));
  }

  @Test
  void statusTest() throws Exception {
    when(bulkOrderService.getUploadStatus(any()))
            .thenReturn(BulkOrderDto.builder().bulkOrderDetailsDto(List.of(BulkOrderDetailsDto.builder().id(9L).build())).build());
    mockMvc.perform(get(API_BULK_ORDER_V1+"/status")
                    .param("brandId", "5")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk());
  }

  @Test
  void deleteDetailTest() throws Exception {
    when(bulkOrderService.deleteDetail(5L)).thenReturn(BulkOrderMaster.builder().id(2l).build());
    mockMvc.perform(delete(API_BULK_ORDER_V1+"/delete-detail")
                    .param("detailId", "5")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value(5L));
  }
  
  @Test
  void downloadBulkOrders() throws Exception {
    long brandId = 2;
    FileType fileType = CSV;
    List<Long> ids = List.of();
    List<String> sheets = List.of("20240728_1920_Overview_Current_Orders",
        "attachment:=filename=20240728_1920_Overview_Current_Orders.csv");
    ExportIdSetRequest<Long> request = new ExportIdSetRequest<Long>(ids, fileType);
    when(salesOrderService.exportGeneral(brandId, request.getIds(), request.getFileType(),
        sheets.get(0))).thenReturn(
        		CSV_CONTENT.getBytes());
    when(salesOrderService.generateGeneralFileName(brandId, request.getIds(),
        request.getFileType())).thenReturn(sheets);
    mockMvc.perform(post(API_BULK_ORDER_V1 + "/export/bulk-orders")
               .param("brandId", String.valueOf(brandId))
               .content(objectMapper.writeValueAsString(request))
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .content(objectMapper.writeValueAsString(request)))
           .andExpect(status().isOk())
           .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, sheets.get(1)));
  }

  @Test
  void deleteSessionTest() throws Exception {
    when(bulkOrderService.disableBulkOrderMasterFromBrandId(anyLong())).thenReturn(5L);
    mockMvc.perform(delete(API_BULK_ORDER_V1+"/delete-session")
                    .param("brandId", "5")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value(5L));
  }

  @Test
  void notificationLinkTest() throws Exception {
    when(bulkOrderService.getOrderStatus(anyLong(), anyLong()))
        .thenReturn(BulkOrderDto.builder().build());
    mockMvc.perform(get(API_BULK_ORDER_V1 + "/notification-link")
            .param("brandId", "5")
            .param("masterId", "10")
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON_VALUE))
        .andExpect(status().isOk());
  }

  @Test
  void refreshBuildabilityCheckNoMasterTest() throws Exception {
    when(bulkOrderService.getBulkOrderMaster(anyLong())).thenReturn(Optional.empty());
    mockMvc.perform(get(API_BULK_ORDER_V1 + "/refresh-buildability-check")
            .param("brandId", "5")
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON_VALUE))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").value(0L));
    verify(bulkOrderService).getBulkOrderMaster(5L);
  }

  @Test
  void refreshBuildabilityCheckBuildableTest() throws Exception {
    var master = BulkOrderMaster.builder().id(2L).build();
    when(bulkOrderService.getBulkOrderMaster(anyLong())).thenReturn(Optional.of(master));
    when(bulkOrderService.isBuildable(master)).thenReturn(true);
    mockMvc.perform(get(API_BULK_ORDER_V1 + "/refresh-buildability-check")
            .param("brandId", "5")
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON_VALUE))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").value(2L));
    verify(bulkOrderService).isBuildable(master);
    verify(bulkOrderService, never()).refreshBuildabilityCheck(any());
  }

  @Test
  void refreshBuildabilityCheckNotBuildableAllGreenTest() throws Exception {
    var master = BulkOrderMaster.builder().id(2L).build();
    var details = List.of(BulkOrderDetails.builder().id(9L).build());
    when(bulkOrderService.getBulkOrderMaster(anyLong())).thenReturn(Optional.of(master));
    when(bulkOrderService.isBuildable(master)).thenReturn(false);
    when(bulkOrderService.getBulkOrderDetails(master.getId())).thenReturn(details);
    when(bulkOrderService.areAllBulkOrderDetailsInGreen(master.getId())).thenReturn(true);

    mockMvc.perform(get(API_BULK_ORDER_V1 + "/refresh-buildability-check")
            .param("brandId", "5")
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON_VALUE))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").value(2L));

    verify(bulkOrderService).refreshBuildabilityCheck(details);
    verify(bulkOrderService).saveLastBuildabilityCheckDate(master);
    verify(bulkOrderService).setBuildabilityNotificationFlag(master);
    verify(userNotificationService).populateNotificationForBuildabilityCheckSuccess(5L, 2);
    verify(notificationWebSocketHandler).broadcastOnEvent();
  }

  @Test
  void applyNotFoundTest() throws Exception {
    when(bulkOrderService.getBulkDetail(anyLong())).thenReturn(Optional.empty());
    mockMvc.perform(post(API_BULK_ORDER_V1 + "/apply")
            .param("detailId", "10")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(new SessionAlternative()))
            .accept(MediaType.APPLICATION_JSON_VALUE))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").value(0L));
    verify(bulkOrderService, never()).updateConfigurationId(any(), any());
  }

  @Test
  void applyAllGreenTest() throws Exception {
    var brand = Brand.builder().id(5L).build();
    var master = BulkOrderMaster.builder().id(2L).brand(brand).build();
    var detail = BulkOrderDetails.builder().id(10L).bulkOrderMaster(master).build();
    when(bulkOrderService.getBulkDetail(anyLong())).thenReturn(Optional.of(detail));
    when(bulkOrderService.updateConfigurationId(detail, new SessionAlternative())).thenReturn(7L);
    when(bulkOrderService.areAllBulkOrderDetailsInGreen(master.getId())).thenReturn(true);

    mockMvc.perform(post(API_BULK_ORDER_V1 + "/apply")
            .param("detailId", "10")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(new SessionAlternative()))
            .accept(MediaType.APPLICATION_JSON_VALUE))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").value(7L));

    verify(bulkOrderService).setBuildabilityNotificationFlag(master);
    verify(userNotificationService).populateNotificationForBuildabilityCheckSuccess(5L, 2);
    verify(notificationWebSocketHandler).broadcastOnEvent();
  }

  @Test
  void buildabilityCheckTest() throws Exception {
    var alternatives = new SessionAlternatives();
    when(bulkOrderService.buildabilityCheck(anyLong())).thenReturn(alternatives);
    mockMvc.perform(get(API_BULK_ORDER_V1 + "/buildability-check")
            .param("detailId", "10")
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON_VALUE))
        .andExpect(status().isOk());
  }

  @Test
  void retrieveTest() throws Exception {
    when(bulkOrderService.retrieve(anyLong())).thenReturn(3L);
    mockMvc.perform(get(API_BULK_ORDER_V1 + "/retrieve")
            .param("detailId", "10")
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON_VALUE))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").value(3L));
  }

  @Test
  void deleteDetailActiveAllGreenTest() throws Exception {
    var brand = Brand.builder().id(5L).build();
    var master = BulkOrderMaster.builder().id(2L).brand(brand).isActive(true).build();
    when(bulkOrderService.deleteDetail(5L)).thenReturn(master);
    when(bulkOrderService.areAllBulkOrderDetailsInGreen(master.getId())).thenReturn(true);

    mockMvc.perform(delete(API_BULK_ORDER_V1 + "/delete-detail")
            .param("detailId", "5")
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON_VALUE))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").value(5L));

    verify(bulkOrderService).setBuildabilityNotificationFlag(master);
    verify(userNotificationService).populateNotificationForBuildabilityCheckSuccess(5L, 2);
    verify(notificationWebSocketHandler).broadcastOnEvent();
  }
}

