package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.enumeration.MasterDataType.SALES_TYPES;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_MASTER_DATA_PORTFOLIO_FILENAME;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.BAUMUSTER;
import static com.mercedesbenz.om.common.util.OmConstants.BERLIN_TIMEZONE;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.CSV_FILE_NAME_TIMESTAMP;
import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static java.lang.Boolean.TRUE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercedesbenz.om.common.dto.PortfolioOptionalCodesDto;
import com.mercedesbenz.om.common.dto.page.PageDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.page.SortDto;
import com.mercedesbenz.om.common.dto.session.PortfolioCreateOrEditRequest;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.internal.NotificationWebSocketHandler;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.MasterDataController;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class MasterDataControllerTest extends AbstractControllerTest {

  public static final String API_MASTER_DATA_V_1 = "/api/master-data/v1/";
  private static final String CSV_CONTENT = """
      ID,Range,Baumuster,NST,Portfolio Model Name,Type-Restriction,Base Vehicle Price non-disc.,"Base Vehicle Discount, %",Base Vehicle Price disc.,Total Options Price non-disc.,"Option Discount, %",Total Options Price disc.,Total Vehicle Price,Total Vehicle Price disc.,Total Extra's Price,Total Vehicle Price disc. incl Extras,Standard Equipment,Optional Equipment,Mandatory Codes,Invalid Codes,Valid From,Valid To,Test Status,Test Status performed for,Status
      AT4368,VS30,90723523,UD3,315 Crew Cab L3 PROGRESSIVE RWD E6 test,MU3+IG4+IG5+XZ0,,20.29,,"0,00",20.29,"215,22","44.655,00","37.466,00","0,00","37.466,00","",,09.02.2024,20.10.2024,Not Tested,,Activated
      """;

  private static final String JSON_PATCH = """
      [
          {"op":"replace","path":"/comment","value":"some_new_comment"},
          {"op":"replace","path":"/name","value":"some_new_name"}
      ]
      """;


  private static final long ID = 1111_1111L;
  private static final Double DISCOUNT_BASE_VEHICLE = 100.0d;
  private static final Double DISCOUNT_EQUIPMENT = 101.0d;
  private static final Boolean AVAILABLE_TO_ORDER = TRUE;
  private static final LocalDate LOCAL_DATE = LocalDate.of(2023, 3, 22);
  private static final long BRAND_ID = 1L;
  private static final String COLUMN_NAME = "baumuster";
  private static ObjectMapper objectMapper;
  @Mock
  private MasterDataService masterDataService;
  @Mock
  private NotificationWebSocketHandler notificationWebSocketHandler;
  @Mock
  private AuthorityHelper authorityHelper;
  @Autowired
  private final MockData mockData = new MockData();

  @BeforeAll
  static void setUp() {
    objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
  }

  @Override
  public Object getController() {
    return new MasterDataController(authorityHelper, masterDataService, notificationWebSocketHandler);
  }

  @Test
  void yearsTest() throws Exception {
    var mock = Set.of(2023, 2024);
    when(masterDataService.years(BRAND_ID))
        .thenReturn(mock);

    mockMvc.perform(get(API_MASTER_DATA_V_1 + "years")
               .param("brandId", String.valueOf(BRAND_ID))
               .characterEncoding(UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(mock.size()));
  }

  @Test
  void searchTest() throws Exception {
    var mock = mock();
    var response = new PageImpl<>(List.of(mock));

    when(masterDataService.search(anyLong(), any(MasterDataType.class), anyString(), anyBoolean(),
        any()))
        .thenReturn(response);
    var pageableRequest = getPageableRequest();
    mockMvc.perform(post(API_MASTER_DATA_V_1 + "search")
               .param("brandId", String.valueOf(ID))
               .param("current", "true")
               .content(objectMapper.writeValueAsString(pageableRequest))
               .characterEncoding(UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.content.length()").value(response.getTotalElements()))
           .andExpect(jsonPath("$.content.[0].id").value(response.getContent()
                                                                 .get(0)
                                                                 .getId()));
  }

  @Test
  void filterOptionsTest() throws Exception {
    var response = List.of(
        "873678345",
        "878394564");
    when(masterDataService.getFilterOptions(BRAND_ID, SALES_TYPES, ACTIVE, COLUMN_NAME))
        .thenReturn(response);
    mockMvc.perform(get(API_MASTER_DATA_V_1 + "filter-options")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("columnName", COLUMN_NAME)
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.[0]").value(response.get(0)));
  }

  @Test
  void deleteTest() throws Exception {
    var idSetRequest = mockData.getExportIdSetRequest();
    doNothing().when(masterDataService)
               .delete(idSetRequest.getIds(), ACTIVE, BRAND_ID, SALES_TYPES);
    mockMvc.perform(delete("/api/master-data/v1")
               .param("active", String.valueOf(ACTIVE))
               .param("brandId", String.valueOf(BRAND_ID))
               .content(objectMapper.writeValueAsString(idSetRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());

    verify(masterDataService, times(1))
        .delete(idSetRequest.getIds(), ACTIVE, BRAND_ID, SALES_TYPES);
  }

  @Test
  void hideTest() throws Exception {
    var idSetRequest = mockData.getExportIdSetRequest();
    doNothing().when(masterDataService)
               .toggleHidden(BRAND_ID, idSetRequest.getIds());
    mockMvc.perform(delete(API_MASTER_DATA_V_1 + "hide")
    		   .param("brandId", String.valueOf(BRAND_ID))
               .content(objectMapper.writeValueAsString(idSetRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());

    verify(masterDataService, times(1)).toggleHidden(BRAND_ID, idSetRequest.getIds());
  }

  @Test
  void validatePortfoliosTest() throws Exception {
    doNothing().when(masterDataService)
               .validate();
    mockMvc.perform(get(API_MASTER_DATA_V_1 + "validate")
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());

    verify(masterDataService, times(1)).validate();
  }

  @Test
  void validateByIdTest() throws Exception {
    when(masterDataService.validateById(ID))
        .thenReturn(TRUE);

    mockMvc.perform(get(API_MASTER_DATA_V_1 + ID + "/validate")
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());

    verify(masterDataService, times(1))
        .validateById(ID);
  }

  @Test
  void testPatchEndpointWithEmptyRequest() throws Exception {
    var mock = mock();
    when(masterDataService.patch(anyLong(), any()))
        .thenReturn(mock);

    mockMvc.perform(patch(API_MASTER_DATA_V_1 + ID)
               .contentType("application/json-patch+json")
               .content(JSON_PATCH))
           .andExpect(status().isOk());
    verify(masterDataService, times(1)).patch(anyLong(), any());
  }

  @Test
  void portfolioModelNamesTest() throws Exception {
    var mock = Set.of("test-PortfolioModelName1", "test-PortfolioModelName2");
    when(masterDataService.getPortfolioModelNames(BRAND_ID))
        .thenReturn(mock);

    mockMvc.perform(get(API_MASTER_DATA_V_1 + "portfolio-names")
               .param("brandId", String.valueOf(BRAND_ID))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(mock.size()));

    verify(masterDataService, times(1))
        .getPortfolioModelNames(BRAND_ID);
  }

  @Test
  void exportTest() throws Exception {
    var brandName = "TestBrand";
    var language = "en";
    var request = mockData.getExportIdSetRequest(CSV);
    when(masterDataService.export(BRAND_ID, SALES_TYPES, language, ACTIVE, request.getIds(),
        request.getFileType(), brandName)).thenReturn(CSV_CONTENT.getBytes());
    mockMvc.perform(post(API_MASTER_DATA_V_1 + "export")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("brandName", brandName)
               .param("current", String.valueOf(ACTIVE))
               .characterEncoding(UTF8)
               .param("language", language)
               .contentType(MediaType.APPLICATION_JSON)
               .content(objectMapper.writeValueAsString(request)))
           .andExpect(status().isOk())
           .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
               String.format(ATTACHMENT_MASTER_DATA_PORTFOLIO_FILENAME,
                   DateTimeFormatter.ofPattern(CSV_FILE_NAME_TIMESTAMP)
                                    .format(Instant.now()
                                                   .atZone(ZoneId.of(BERLIN_TIMEZONE))),
                   brandName) + CSV.getExtension()))
           .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
               HttpHeaders.CONTENT_DISPOSITION));
    verify(masterDataService, times(1)).export(BRAND_ID, SALES_TYPES, language, ACTIVE,
        request.getIds(), request.getFileType(), brandName);
  }

  @Test
  void testNotify() throws Exception {
    var request = mockData.getExportIdSetRequest();
    var referenceDate = LocalDate.now();
    mockMvc.perform(post(API_MASTER_DATA_V_1 + "/notify")
               .contentType(MediaType.APPLICATION_JSON)
               .content(objectMapper.writeValueAsString(request)))
           .andExpect(status().isOk());
    verify(masterDataService, times(1)).notify(referenceDate, request.getIds());
  }

  @Test
  void editTest() throws Exception {
    var date = LocalDate.now();
    var editRequest = PortfolioCreateOrEditRequest.builder()
                                                  .baseVehicleDiscount(ZERO)
                                                  .specialEquipmentDiscount(ZERO)
                                                  .fixedPrice(BigDecimal.ZERO)
                                                  .validFrom(date)
                                                  .validTo(date)
                                                  .portfolioModelName(BLANK)
                                                  .build();
    when(masterDataService.editPortfolio(ID, editRequest)).thenReturn(ID);
    mockMvc.perform(put(API_MASTER_DATA_V_1 + ID + "/edit")
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .content(objectMapper.writeValueAsString(editRequest)))
           .andExpect(status().isOk())
           .andExpect(content().string(String.valueOf(ID)));

    verify(masterDataService, times(1)).editPortfolio(ID, editRequest);
  }

  @Test
  void getOptionalCodesTest() throws Exception {
    var mock = getPortfolioOptionalCodesDto();
    var response = List.of(mock);
    when(masterDataService.getOptionalCodes(BRAND_ID))
        .thenReturn(response);

    mockMvc.perform(get(API_MASTER_DATA_V_1 + "optionalcodes")
               .param("brandId", String.valueOf(BRAND_ID))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.[0].id").value(mock.getId()));
    verify(masterDataService, times(1)).getOptionalCodes(BRAND_ID);
  }

  @Test
  void updateOptionalCodesTest() throws Exception {
    var mock = getPortfolioOptionalCodesDto();
    var response = List.of(mock);
    when(masterDataService.updateOptionalCodes(response))
        .thenReturn(response);

    mockMvc.perform(put(API_MASTER_DATA_V_1 + "optionalcodes")
               .content(objectMapper.writeValueAsString(response))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isCreated())
           .andExpect(jsonPath("$.[0].id").value(mock.getId()));
    verify(masterDataService, times(1)).updateOptionalCodes(response);
  }

  @Test
  void optionalcodesJobTest() throws Exception {
    doNothing().when(masterDataService)
               .optionalCodeJob();

    mockMvc.perform(get(API_MASTER_DATA_V_1 + "optionalcodes/job")
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").value("Success"));
    verify(masterDataService, times(1)).optionalCodeJob();
  }
  
  
  @Test
  void getOnlineCodeConfigurationTest() throws Exception {
	var onlineCode = "12345678";
	when(masterDataService.getOnlineCodeConfiguration(onlineCode, BRAND_ID)).thenReturn(ID);
    
    mockMvc.perform(get(API_MASTER_DATA_V_1 + "loadOnlineCode")
    		.param("brandId", String.valueOf(BRAND_ID))
    		.param("onlineCode", onlineCode)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(content().string(String.valueOf(ID)));
    verify(masterDataService, times(1)).getOnlineCodeConfiguration(onlineCode, BRAND_ID);
  }

  private PortfolioOptionalCodesDto getPortfolioOptionalCodesDto() {
    return PortfolioOptionalCodesDto.builder()
                                    .baumuster(BAUMUSTER)
                                    .build();
  }

  private MasterData mock() {
    return MasterData.builder()
                     .id(ID)
                     .discountBaseVehicle(DISCOUNT_BASE_VEHICLE)
                     .discountEquipment(DISCOUNT_EQUIPMENT)
                     .availableToOrder(AVAILABLE_TO_ORDER)
                     .active(ACTIVE)
                     .brand(Brand.builder()
                                 .id(BRAND_ID)
                                 .active(ACTIVE)
                                 .build())
                     .validFrom(LOCAL_DATE)
                     .validTo(LOCAL_DATE)
                     .configurationDate(LOCAL_DATE)
                     .configuration(Configuration.builder()
                                                 .active(ACTIVE)
                                                 .build())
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


