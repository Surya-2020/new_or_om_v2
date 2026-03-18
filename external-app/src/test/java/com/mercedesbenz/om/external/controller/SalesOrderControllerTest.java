package com.mercedesbenz.om.external.controller;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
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

import java.util.List;

import com.mercedesbenz.om.common.entity.Brand;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercedesbenz.om.common.dto.SalesOrderDetailsDto;
import com.mercedesbenz.om.common.dto.SalesOrderOverviewDto;
import com.mercedesbenz.om.common.dto.page.PageDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.page.SortDto;
import com.mercedesbenz.om.common.dto.request.ExportIdSetRequest;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.enumeration.TimeRange;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.OrderAmendmentSettingsService;
import com.mercedesbenz.om.common.service.SalesOrderService;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockData;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.SalesOrderController;


@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class SalesOrderControllerTest extends AbstractControllerTest {

    public static final String API_SALES_ORDER_V1 = "/api/sales-order/v1/";
    private static ObjectMapper objectMapper;
    private static final long ID = 1111_1111L;
    private static final long BRAND_ID = 3;
    private static final String COMMISSION_NUMBER = "7450730373";
    private static final String EXT_ORDER_NUMBER = "5707cae5-da3e-45d6-9fb6-2fd618c115de";
    private static final String BAUMUSTER = "91004013";
    private static final String NST = "RSC";
    private static final String DESCRIPTION = "description";
    private static final String CSV_CONTENT = """
            ID,Range,Baumuster,NST,Portfolio Model Name,Type-Restriction,Base Vehicle Price non-disc.,\"Base Vehicle Discount, %\",Base Vehicle Price disc.,Total Options Price non-disc.,\"Option Discount, %\",Total Options Price disc.,Total Vehicle Price,Total Vehicle Price disc.,Total Extra's Price,Total Vehicle Price disc. incl Extras,Selected Equipment,Optional Equipment,Valid From,Valid To,Status\n
            "100092,VS11,42069513,OEA,eCitan Panel Vanlong,M6E,\"37.740,00\",10,\"33.966,00\",\"0,00\",10,\"0,00\",\"37.740,00\",\"33.966,00\",,,,01.04.2024,30.09.2024,Activated\n""";

    
  @Mock
  private SalesOrderService salesOrderService;

  @Mock
  private AuthorityHelper authorityHelper;
  @Mock
  private ApplicationContextUtil applicationContextUtil;
  
  @Mock
  private OrderAmendmentSettingsService orderAmendmentSettingsService;
  @Autowired
  private final MockData mockData = new MockData();

  @BeforeAll
  static void setUp() {
    objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());

  }

  @Override
  public Object getController() {
    return new SalesOrderController(authorityHelper, applicationContextUtil, salesOrderService, orderAmendmentSettingsService);
  }

  @Test
  void searchTest() throws Exception {
    var mock = mockOrder();
    var response = new PageImpl<>(List.of(mock));
    var pageableRequest = getPageableRequest();
    when(salesOrderService.search(anyLong(), any(), anyBoolean(), any()))
        .thenReturn(response);
    var dtoResponse = List.of(mockSalesOrderOverview());
    mockMvc.perform(post(API_SALES_ORDER_V1 + "search")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("current", "true")
               .characterEncoding(OmConstants.UTF8)
               .content(objectMapper.writeValueAsString(pageableRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.content.length()").value(response.getTotalElements()))
           .andExpect(jsonPath("$.content[0].id").value(dtoResponse.get(0)
                                                                   .getId()))
           .andExpect(jsonPath("$.content[0].baumuster").value(dtoResponse.get(0)
                                                                          .getBaumuster()))
           .andExpect(jsonPath("$.content[0].externalOrderId").value(dtoResponse.get(0)
                                                                               .getExternalOrderId()));
  }

  @Test
  void filterOptionsTest() throws Exception {
    var response = List.of("046c3dd0-df34-45f6-a4c1-b061097d5853",
        "047cc6bd-57e8-468e-8ba2-264e81f09526");
    when(salesOrderService.getFilterOptions(anyLong(), anyString(), anyBoolean()))
        .thenReturn(response);
    mockMvc.perform(get(API_SALES_ORDER_V1 + "filter-options")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("columnName", "extOrderNumber")
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.[0]").value(response.get(0)));
  }

    @Test
    void getIdsTestSuccess1() throws Exception {
        var response = List.of(101L, 102L);
        when(salesOrderService.ids(anyLong(), anyString()))
            .thenReturn(response);
        mockMvc.perform(get(API_SALES_ORDER_V1 + "/ids")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .param("query", "query")
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getIdsTestFailure1() throws Exception {
        var response = List.of(101L, 102L);
        when(salesOrderService.ids(anyLong(), anyString()))
            .thenReturn(response);
        mockMvc.perform(get(API_SALES_ORDER_V1 + "/ids")
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isBadRequest());
    }

  @Test
  void idDetailsTest() throws Exception {
    var mock = mockSalesOrderDetails();
    when(salesOrderService.details(anyLong()))
        .thenReturn(mock);
    mockMvc.perform(get(API_SALES_ORDER_V1 + "9/details")

               .param("brandId", String.valueOf(BRAND_ID))
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.externalOrderId").value(mock.getExternalOrderId()))
           .andExpect(jsonPath("$.nstOr").value(mock.getNstOr()))
           .andExpect(jsonPath("$.statusDescription").value(mock.getStatusDescription()));
  }

  @Test
  void updateStatusTest() throws Exception {
    mockMvc.perform(put(API_SALES_ORDER_V1 + "status")
               .param("brandId", String.valueOf(BRAND_ID))
               .characterEncoding(OmConstants.UTF8)
               .characterEncoding(OmConstants.UTF8)
               .content(objectMapper.writeValueAsString(mockIdSetRequest()))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());
  }

  @Test
  void exportGeneralTest() throws Exception {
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
    mockMvc.perform(post(API_SALES_ORDER_V1 + "export/general")
               .param("brandId", String.valueOf(brandId))
               .content(objectMapper.writeValueAsString(request))
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .content(objectMapper.writeValueAsString(request)))
           .andExpect(status().isOk())
           .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, sheets.get(1)));
  }
  
  @Test
  void archiveOrRestoreTest() throws Exception {
    var idSetRequest = mockData.getExportIdSetRequest();
    when(salesOrderService.archiveOrRestore(idSetRequest.getIds(), ACTIVE, BRAND_ID))
        .thenReturn(idSetRequest.getIds());

    mockMvc.perform(patch(API_SALES_ORDER_V1 + "archive-or-restore")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("active", String.valueOf(ACTIVE))
               .content(objectMapper.writeValueAsString(idSetRequest))
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.ids.[0]").value(idSetRequest.getIds()
                                                              .get(0)));

    verify(salesOrderService, times(1))
        .archiveOrRestore(idSetRequest.getIds(), ACTIVE, BRAND_ID);
  }
  
  @Test
  void exportCsvTest() throws Exception {
    byte[] csvData = CSV_CONTENT.getBytes();
    when(salesOrderService.exportKpi(any(), anyString()))
        .thenReturn(csvData);
    mockMvc.perform(get(API_SALES_ORDER_V1 + "export")
                    .characterEncoding("UTF-8")
                    .param("timeRange", TimeRange.COMPLETE.toString())
                    .param("fileType", CSV.toString()))
           .andExpect(status().isOk())
           .andExpect(content().contentType("application/csv"))
           .andExpect(content().bytes(csvData));
  }
  
  @Test
  void filterTest() throws Exception {
    var mock = mockOrder();
    when(salesOrderService.filter(anyLong(), any()))
            .thenReturn(mock);
    mockMvc.perform(get(API_SALES_ORDER_V1 + "filter")
                    .param("brandId", String.valueOf(BRAND_ID))
                    .param("query", "query")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(mock.getId()))
            .andExpect(jsonPath("$.baumuster").value(mock.getBaumuster()));
  }
  
  @Test
  void editTest() throws Exception {
    var mock = mockSalesOrderDetails();
    when(salesOrderService.edit(anyLong(), any(), anyBoolean()))
        .thenReturn(mock);
    mockMvc.perform(put(API_SALES_ORDER_V1 + ID)
               .param("brandId", String.valueOf(BRAND_ID))
               .param("sendToAFAB", String.valueOf(true))
               .content(objectMapper.writeValueAsString(mock))
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.externalOrderId").value(mock.getExternalOrderId()))
           .andExpect(jsonPath("$.nstOr").value(mock.getNstOr()))
           .andExpect(jsonPath("$.statusDescription").value(mock.getStatusDescription()));
  }


  private IdSetRequest<Long> mockIdSetRequest() {
    return new IdSetRequest<Long>(List.of(1L, 2L, 3L));
  }

  private SalesOrderDetailsDto mockSalesOrderDetails() {
    return SalesOrderDetailsDto.builder()
                               .externalOrderId("f075b988-8ea7-48e7-af21-398dda18b3b7")
                               .nstOr("T01")
                               .statusDescription("New Order")
                               .build();
  }

  private Order mockOrder() {
    return Order.builder()
                .id(ID)
                .baumuster(BAUMUSTER)
                .active(ACTIVE)
                .visible(true)
                .nst(NST)
                .externalReferenceNumber(EXT_ORDER_NUMBER)
                .externalOrderId(EXT_ORDER_NUMBER)
                .status(OrderStatus.builder()
                                   .description(DESCRIPTION)
                                   .build())
                .brand(Brand.builder().name("Tremonia").build())
                .build();
  }


  private SalesOrderOverviewDto mockSalesOrderOverview() {
    return SalesOrderOverviewDto.builder()
                                .id(ID)
                                .commissionNumber(COMMISSION_NUMBER)
                                .externalOrderId(EXT_ORDER_NUMBER)
                                .baumuster(BAUMUSTER)
                                .active(OmConstants.ACTIVE)
                                .visible(true)
                                .build();
  }

  private PageableRequest getPageableRequest() {
    var sortDto = SortDto.builder()
                         .field("orderDate")
                         .order(false)
                         .build();
    var pageDto = new PageDto();
    pageDto.setPageNumber(0);
    pageDto.setPageSize(50);
    return PageableRequest.builder()
                          .pageable(pageDto)
                          .searchValue("")
                          .sorting(sortDto)
                          .build();
  }

}