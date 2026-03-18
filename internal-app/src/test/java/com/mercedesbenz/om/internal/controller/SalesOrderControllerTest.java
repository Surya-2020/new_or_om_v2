package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.enumeration.FileType.XLSX;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_CAR_LIST_FILENAME;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_LEASING_FAKTOR_FILENAME;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.BERLIN_TIMEZONE;
import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static com.mercedesbenz.om.common.util.OmConstants.YYYYMMDD_HHMM;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.AbhScopeDto;
import com.mercedesbenz.om.common.dto.SalesOrderDetailsDto;
import com.mercedesbenz.om.common.dto.SalesOrderOverviewDto;
import com.mercedesbenz.om.common.dto.page.PageDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.page.SortDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.enumeration.TimeRange;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.OrderAmendmentSettingsService;
import com.mercedesbenz.om.common.service.SalesOrderService;
import com.mercedesbenz.om.common.service.StockVehicleCommissionNumberService;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.SalesOrderController;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class SalesOrderControllerTest extends AbstractControllerTest {

  public static final String API_SALES_ORDER_V1 = "/api/sales-order/v1/";
  private static final long ID = 1111_1111L;
  private static final long BRAND_ID = 3;
  private static final long ORDER_ID = 746;
  private static final String COMMISSION_NUMBER = "7450730373";
  private static final String EXT_ORDER_NUMBER = "5707cae5-da3e-45d6-9fb6-2fd618c115de";
  private static final String BAUMUSTER = "91004013";
  private static final String NST = "RSC";
  private static final String DESCRIPTION = "description";
  private static final String CSV_CONTENT = """
      ID,Range,Baumuster,NST,Portfolio Model Name,Type-Restriction,Base Vehicle Price non-disc.,"Base Vehicle Discount, %",Base Vehicle Price disc.,Total Options Price non-disc.,"Option Discount, %",Total Options Price disc.,Total Vehicle Price,Total Vehicle Price disc.,Total Extra's Price,Total Vehicle Price disc. incl Extras,Selected Equipment,Optional Equipment,Valid From,Valid To,Status
      100092,VS11,42069513,OEA,eCitan Panel Vanlong,M6E,"37.740,00",10,"33.966,00","0,00",10,"0,00","37.740,00","33.966,00",,,,01.04.2024,30.09.2024,Activated
      """;
  private static final LocalDate dateFrom = LocalDate.of(2023, Month.JANUARY, 1);
  private static final LocalDate dateTo = LocalDate.of(2023, Month.JANUARY, 31);
  private static ObjectMapper objectMapper;
  @Autowired
  private final Gson gson = new Gson();
  @Mock
  private AuthorityHelper authorityHelper;
  @Autowired
  private final MockData mockData = new MockData();
  @Mock
  private ApplicationContextUtil applicationContextUtil;
  @Mock
  private SalesOrderService salesOrderService;
  @Mock
  private StockVehicleCommissionNumberService stockVehicleService;
  @Mock
  private OrderAmendmentSettingsService orderAmendmentSettingsService;

  @BeforeAll
  static void setUp() {
    objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
  }

  @Override
  public Object getController() {
    return new SalesOrderController(authorityHelper, salesOrderService, applicationContextUtil,
        null,stockVehicleService, orderAmendmentSettingsService);
  }

  @Test
  void searchTest() throws Exception {
    var mock = mockOrder();
    var response = new PageImpl<>(List.of(mock));
    var pageableRequest = getPageableRequest();
    when(salesOrderService.search(anyLong(), any(), anyBoolean(),any()))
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
    var response = List.of(
        "b061097d5853",
        "264e81f09526");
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
  void searchIdsTest() throws Exception {
    var response = List.of(1L, 2L);
    when(salesOrderService.ids(BRAND_ID, "abc"))
        .thenReturn(response);
    mockMvc.perform(get(API_SALES_ORDER_V1 + "ids")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("query", "abc")
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0]").value(response.get(0)));
  }

  @Test
  void idDetailsTest() throws Exception {
    var mock = mockSalesOrderDetails();
    when(salesOrderService.details(anyLong()))
        .thenReturn(mock);
    mockMvc.perform(get(API_SALES_ORDER_V1 + ID + "/details")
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
  void editTest() throws Exception {
    var mock = mockSalesOrderDetails();
    when(salesOrderService.edit(anyLong(), any(), anyBoolean()))
        .thenReturn(mock);
    mockMvc.perform(put(API_SALES_ORDER_V1 + ID)
               .param("brandId", String.valueOf(BRAND_ID))
               .param("sendToAFAB", String.valueOf(true))
               .content(gson.toJson(mock))
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.externalOrderId").value(mock.getExternalOrderId()))
           .andExpect(jsonPath("$.nstOr").value(mock.getNstOr()))
           .andExpect(jsonPath("$.statusDescription").value(mock.getStatusDescription()));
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
  void archiveOrRestoreTest() throws Exception {
    var idSetRequest = mockData.getExportIdSetRequest();
    when(salesOrderService.archiveOrRestore(idSetRequest.getIds(), ACTIVE, BRAND_ID))
        .thenReturn(idSetRequest.getIds());

    mockMvc.perform(patch(API_SALES_ORDER_V1 + "archive-or-restore")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("active", String.valueOf(ACTIVE))
               .content(gson.toJson(idSetRequest))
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
  void sendTest() throws Exception {
    doNothing().when(salesOrderService)
               .send(ID);

    mockMvc.perform(get(API_SALES_ORDER_V1 + ID + "/afab")
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());

    verify(salesOrderService, times(1)).send(ID);
  }

  @Test
  void updateStatusTest() throws Exception {
    var idSetRequest = mockData.getExportIdSetRequest();
    mockMvc.perform(put(API_SALES_ORDER_V1 + "status")
               .param("brandId", String.valueOf(BRAND_ID))
               .characterEncoding(OmConstants.UTF8)
               .characterEncoding(OmConstants.UTF8)
               .content(objectMapper.writeValueAsString(idSetRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());
  }

  @Test
  void exportGeneralTest_CSV() throws Exception {
    var sheets = List.of("20240728_1920_Overview_Current_Orders",
        "attachment:=filename=20240728_1920_Overview_Current_Orders.csv");
    var request = mockData.getExportIdSetRequest(CSV);
    when(salesOrderService.exportGeneral(BRAND_ID, request.getIds(), request.getFileType(),
        sheets.get(0)))
        .thenReturn(CSV_CONTENT.getBytes());
    when(salesOrderService.generateGeneralFileName(BRAND_ID, request.getIds(),
        request.getFileType()))
        .thenReturn(sheets);
    mockMvc.perform(post(API_SALES_ORDER_V1 + "export/general")
               .param("brandId", String.valueOf(BRAND_ID))
               .content(objectMapper.writeValueAsString(request))
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .content(objectMapper.writeValueAsString(request)))
           .andExpect(status().isOk())
           .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, sheets.get(1)));
  }

  @Test
  void exportGeneralTest_XLSX() throws Exception {
    var sheets = List.of("20240728_1920_Overview_Current_Orders",
        "attachment:=filename=20240728_1920_Overview_Current_Orders.xlsx");
    var request = mockData.getExportIdSetRequest(XLSX);
    when(salesOrderService.exportGeneral(BRAND_ID, request.getIds(), request.getFileType(),
        sheets.get(0)))
        .thenReturn(CSV_CONTENT.getBytes());
    when(salesOrderService.generateGeneralFileName(BRAND_ID, request.getIds(),
        request.getFileType()))
        .thenReturn(sheets);
    mockMvc.perform(post(API_SALES_ORDER_V1 + "export/general")
               .param("brandId", String.valueOf(BRAND_ID))
               .content(objectMapper.writeValueAsString(request))
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .content(objectMapper.writeValueAsString(request)))
           .andExpect(status().isOk())
           .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, sheets.get(1)));
  }

  @Test
  void switchVisibilityTest() throws Exception {
    var mock = mockData.getExportIdSetRequest();
    mockMvc.perform(patch("/api/sales-order/v1")
               .contentType(MediaType.APPLICATION_JSON)
               .param("value", String.valueOf(true))
               .param("brandId", String.valueOf(BRAND_ID))
               .content(gson.toJson(mock)))
           .andExpect(status().isNoContent());
  }

  @Test
  void uploadExcelTest() throws Exception {
    var multipartFile = new MockMultipartFile(
        "file",
        "filename.txt",
        "text/plain",
        CSV_CONTENT.getBytes()
    );
    when(stockVehicleService.uploadExcel(multipartFile, BRAND_ID))
        .thenReturn(HttpStatus.CREATED);

    mockMvc.perform(multipart(API_SALES_ORDER_V1 + "upload")
               .file(multipartFile)
               .param("brandId", String.valueOf(BRAND_ID))
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isCreated());

    verify(stockVehicleService, times(1))
        .uploadExcel(multipartFile, BRAND_ID);
  }

  @Test
  void exportLeasingListTest() throws Exception {
    var idSetRequest = mockData.getExportIdSetRequest(XLSX);
    when(salesOrderService.exportLeasingList(BRAND_ID, idSetRequest)).thenReturn(
        CSV_CONTENT.getBytes());

    mockMvc.perform(post(API_SALES_ORDER_V1 + "/export/leasing-list")
               .param("brandId", String.valueOf(BRAND_ID))
               .content(gson.toJson(idSetRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(OmConstants.UTF8))
           .andExpect(status().isOk())
           .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
               ATTACHMENT_LEASING_FAKTOR_FILENAME.formatted(
                   DateTimeFormatter.ofPattern(YYYYMMDD_HHMM)
                                    .format(Instant.now(Clock.systemUTC())
                                                   .atZone(
                                                       ZoneId.of(BERLIN_TIMEZONE))))
               + XLSX.getExtension()))
           .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
               HttpHeaders.CONTENT_DISPOSITION));
    verify(salesOrderService, times(1)).exportLeasingList(BRAND_ID, idSetRequest);
  }

  @Test
  void exportCarListTest_CSV() throws Exception {
    when(salesOrderService.exportCarList(BRAND_ID, dateFrom, dateTo, CSV)).thenReturn(
        CSV_CONTENT.getBytes());
    mockMvc.perform(get(API_SALES_ORDER_V1 + "/export/car-list")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("dateFrom", dateFrom.toString())
               .param("dateTo", dateTo.toString())
               .param("fileType", CSV.name()))
           .andExpect(status().isOk())
           .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
               String.format(ATTACHMENT_CAR_LIST_FILENAME,
                   DateTimeFormatter.ofPattern(OmConstants.CSV_FILE_NAME_TIMESTAMP)
                                    .format(Instant.now()
                                                   .atZone(
                                                       ZoneId.of(OmConstants.BERLIN_TIMEZONE))))
               + CSV.getExtension()))
           .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
               HttpHeaders.CONTENT_DISPOSITION));
    verify(salesOrderService, times(1)).exportCarList(BRAND_ID, dateFrom, dateTo, CSV);
  }

  @Test
  void exportCarListTest_XLSX() throws Exception {
    when(salesOrderService.exportCarList(BRAND_ID, dateFrom, dateTo, XLSX)).thenReturn(
        CSV_CONTENT.getBytes());
    mockMvc.perform(get(API_SALES_ORDER_V1 + "/export/car-list")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("dateFrom", dateFrom.toString())
               .param("dateTo", dateTo.toString())
               .param("fileType", XLSX.name()))
           .andExpect(status().isOk())
           .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
               String.format(ATTACHMENT_CAR_LIST_FILENAME,
                   DateTimeFormatter.ofPattern(OmConstants.CSV_FILE_NAME_TIMESTAMP)
                                    .format(Instant.now()
                                                   .atZone(
                                                       ZoneId.of(OmConstants.BERLIN_TIMEZONE))))
               + XLSX.getExtension()))
           .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
               HttpHeaders.CONTENT_DISPOSITION));
    verify(salesOrderService, times(1)).exportCarList(BRAND_ID, dateFrom, dateTo, XLSX);
  }

  @Test
  void exportPDFTest() throws Exception {
    byte[] pdfData = CSV_CONTENT.getBytes();
    when(salesOrderService.exportBwfpsPDF(ID))
        .thenReturn(pdfData);

    mockMvc.perform(get(API_SALES_ORDER_V1 + "export/pdf")
               .characterEncoding(UTF8)
               .param("id", String.valueOf(ID))
               .param("brandId", String.valueOf(BRAND_ID))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(content().contentType(MediaType.APPLICATION_PDF))
           .andExpect(content().bytes(pdfData));
  }

  @Test
  void editAbhScopesTest() throws Exception {
    var mock = mockAbhScope();
    var response = List.of(mock);
    when(salesOrderService.editAbhScopes(any()))
        .thenReturn(response);

    mockMvc.perform(put(API_SALES_ORDER_V1 + "abh")
               .characterEncoding(UTF8)
               .content(gson.toJson(response))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.[0].orderId").value(ORDER_ID));
  }
  
    @Test
	void updateOrder() throws Exception {
		// Given
		long orderId = 123L;
		Long expectedOrderId = 123L;

		// Mock the service method
		when(salesOrderService.updateOrder(orderId)).thenReturn(expectedOrderId);

		// When & Then
		mockMvc.perform(put(API_SALES_ORDER_V1+"{id}/update", orderId) 
				  .characterEncoding(UTF8)
	               .content(gson.toJson(expectedOrderId))
	               .contentType(MediaType.APPLICATION_JSON)
	               .accept(MediaType.APPLICATION_JSON_VALUE))
	           .andExpect(status().isOk())
               .andExpect(content().string(expectedOrderId.toString()));

		// Verify service method was called
		verify(salesOrderService, times(1)).updateOrder(orderId);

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
  void updateOrderTest() throws Exception {
    var mock = mockSalesOrderDetails();
    when(salesOrderService.updateOrder(anyLong(), any()))
            .thenReturn(1l);
    mockMvc.perform(put(API_SALES_ORDER_V1 + "/update-order/"+ID)
                    .param("brandId", String.valueOf(BRAND_ID))
                    .content(gson.toJson(mock))
                    .characterEncoding(OmConstants.UTF8)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk());            
  }

  private AbhScopeDto mockAbhScope() {
    return AbhScopeDto.builder()
                      .orderId(ORDER_ID)
                      .build();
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
                .brand(Brand.builder().id(1L).name("Tremonia").build())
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
