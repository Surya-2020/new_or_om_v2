package com.mercedesbenz.om.external.controller;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.enumeration.MasterDataType.SALES_TYPES;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_MASTER_DATA_PORTFOLIO_FILENAME;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercedesbenz.om.common.dto.page.PageDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.request.ExportIdSetRequest;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockData;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.MasterDataController;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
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

  public static final String API_MASTER_DATA_V_1 = "/api/master-data/v1";
  private static final String CSV_CONTENT = """
  ID,Range,Baumuster,NST,Portfolio Model Name,Type-Restriction,Base Vehicle Price non-disc.,\"Base Vehicle Discount, %\",Base Vehicle Price disc.,
  Total Options Price non-disc.,\"Option Discount, %\",Total Options Price disc.,Total Vehicle Price,Total Vehicle Price disc.,
  Total Extra's Price,Total Vehicle Price disc. incl Extras,Selected Equipment,Optional Equipment,Valid From,Valid To,Status\n100092,VS11,
  42069513,OEA,eCitan Panel Vanlong,M6E,\"37.740,00\",10,\"33.966,00\",\"0,00\",10,\"0,00\",\"37.740,00\",\"33.966,00\",,,,01.04.2024,30.09.2024,Activated\n""";
  private static final long ID = 1111_1111L;
  private static final LocalDate LOCAL_DATE = LocalDate.of(2023, 3, 22);
  private static final long BRAND_ID = 1L;
  private static final String COLUMN_NAME = "baumuster";
  private static final String JSON_PATCH = """
	      [
	          {"op":"replace","path":"/comment","value":"some_new_comment"},
	          {"op":"replace","path":"/name","value":"some_new_name"}
	      ]
	      """;
 
  private static final Double DISCOUNT_BASE_VEHICLE = 100.0d;
  private static final Double DISCOUNT_EQUIPMENT = 101.0d;
  private static final Boolean AVAILABLE_TO_ORDER = TRUE;
  private static ObjectMapper objectMapper;

  @Mock
  private MasterDataService masterDataService;

  @Mock
  private AuthorityHelper authorityHelper;

  @Autowired
  private MockData mockData;

  @BeforeAll
  static void setUp() {
    objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
  }

  @Override
  public Object getController() {
    return new MasterDataController(authorityHelper, masterDataService);
  }

  @Test
  void searchTest() throws Exception {
    var mock = mockData.getMasterData();
    mock.setValidFrom(LOCAL_DATE);
    mock.setValidTo(LOCAL_DATE);
    mock.setLastModifiedDate(ZonedDateTime.now());
    mock.setConfigurationDate(LOCAL_DATE);
    mock.setConfiguration(Configuration.builder()
                                       .active(OmConstants.ACTIVE)
                                       .build());
    var response = new PageImpl<>(List.of(mock));

    when(masterDataService.search(anyLong(), any(MasterDataType.class), anyString(), anyBoolean(),
        any()))
        .thenReturn(response);
    var pageableRequest = new PageableRequest();
    var pageDto = new PageDto();
    pageDto.setPageNumber(1);
    pageDto.setPageSize(10);
    pageableRequest.setPageable(pageDto);
    mockMvc.perform(post(API_MASTER_DATA_V_1 + "/search")
               .param("brandId", String.valueOf(ID))
               .param("type", MasterDataType.SALES_TYPES.name())
               .characterEncoding(OmConstants.UTF8)
               .content(objectMapper.writeValueAsString(pageableRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.content.length()").value(response.getTotalElements()));
  }

  @Test
  void deleteTest() throws Exception {
    long brandId = BRAND_ID;
    MasterDataType type = MasterDataType.TEMPLATES;
    doNothing().when(masterDataService)
               .delete(List.of(ID), OmConstants.ACTIVE, brandId, type);
    mockMvc.perform(delete(API_MASTER_DATA_V_1)
               .param("active", String.valueOf(OmConstants.ACTIVE))
               .param("brandId", String.valueOf(BRAND_ID))
               .content(objectMapper.writeValueAsString(new IdSetRequest<Long>(List.of(ID))))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());
  }

  @Test
  void exportTest() throws Exception {
    long brandId = 2;
    String brandName = "TestBrand";
    MasterDataType type = MasterDataType.SALES_TYPES;
    String language = "en";
    FileType fileType = CSV;
    List<Long> ids = List.of(294L);
    ExportIdSetRequest<Long> request = new ExportIdSetRequest<Long>(ids, fileType);
    when(masterDataService.export(brandId, type, language, true, request.getIds(),
        request.getFileType(),
        brandName)).thenReturn(
        CSV_CONTENT.getBytes());
    mockMvc.perform(post(API_MASTER_DATA_V_1 + "/export")
               .param("brandId", String.valueOf(brandId))
               .param("brandName", brandName)
               .param("type", type.toString())
               .characterEncoding(OmConstants.UTF8)
               .param("language", language)
               .contentType(MediaType.APPLICATION_JSON)
               .content(objectMapper.writeValueAsString(request)))
           .andExpect(status().isOk())
           .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
               String.format(ATTACHMENT_MASTER_DATA_PORTFOLIO_FILENAME,
                   DateTimeFormatter.ofPattern(OmConstants.CSV_FILE_NAME_TIMESTAMP)
                                    .format(Instant.now()
                                                   .atZone(ZoneId.of(OmConstants.BERLIN_TIMEZONE))),
                   brandName) + fileType.getExtension()))
           .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
               HttpHeaders.CONTENT_DISPOSITION));
    verify(masterDataService, times(1)).export(brandId, type, language, true, request.getIds(),
        request.getFileType(), brandName);
  }

    @Test
    void getYearsSuccess() throws Exception {
        var response = Set.of(101, 102);
        when(masterDataService.years(anyLong()))
            .thenReturn(response);
        mockMvc.perform(get( API_MASTER_DATA_V_1 +"/years")
                   .param("brandId", String.valueOf(BRAND_ID))
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getYearsFailure() throws Exception {
        var response = Set.of(101, 102);
        when(masterDataService.years(anyLong()))
            .thenReturn(response);
        mockMvc.perform(get( API_MASTER_DATA_V_1 +"/years")
                   .characterEncoding(OmConstants.UTF8)
                   .contentType(MediaType.APPLICATION_JSON)
                   .accept(MediaType.APPLICATION_JSON_VALUE))
               .andExpect(status().isBadRequest());
    }
    
    @Test
    void filterOptionsTest() throws Exception {
      var response = List.of(
          "873678345",
          "878394564");
      when(masterDataService.getFilterOptions(BRAND_ID, MasterDataType.TEMPLATES, ACTIVE, COLUMN_NAME))
          .thenReturn(response);
      mockMvc.perform(get(API_MASTER_DATA_V_1 + "/filter-options")
                 .param("brandId", String.valueOf(BRAND_ID))
                 .param("type", String.valueOf(MasterDataType.TEMPLATES))
                 .param("current", String.valueOf(ACTIVE))
                 .param("columnName", COLUMN_NAME)
                 .characterEncoding(OmConstants.UTF8)
                 .contentType(MediaType.APPLICATION_JSON)
                 .accept(MediaType.APPLICATION_JSON_VALUE))
             .andExpect(status().isOk())
             .andExpect(jsonPath("$.[0]").value(response.get(0)));
    }
    
    @Test
    void testPatchEndpointWithEmptyRequest() throws Exception {
      var mock = mock();
      when(masterDataService.patch(anyLong(), any()))
          .thenReturn(mock);

      mockMvc.perform(patch(API_MASTER_DATA_V_1 + "/"+ID)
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

      mockMvc.perform(get(API_MASTER_DATA_V_1 + "/portfolio-names")
                 .param("brandId", String.valueOf(BRAND_ID))
                 .contentType(MediaType.APPLICATION_JSON)
                 .accept(MediaType.APPLICATION_JSON_VALUE))
             .andExpect(status().isOk())
             .andExpect(jsonPath("$.length()").value(mock.size()));

      verify(masterDataService, times(1))
          .getPortfolioModelNames(BRAND_ID);
    }
    
    @Test
    void templateNamesTest() throws Exception {
      var mock = Set.of("test-template1", "test-template2");
      when(masterDataService.getTemplateNames(BRAND_ID))
          .thenReturn(mock);

      mockMvc.perform(get(API_MASTER_DATA_V_1 + "/names")
                 .param("brandId", String.valueOf(BRAND_ID))
                 .contentType(MediaType.APPLICATION_JSON)
                 .accept(MediaType.APPLICATION_JSON_VALUE))
             .andExpect(status().isOk())
             .andExpect(jsonPath("$.length()").value(mock.size()));

      verify(masterDataService, times(1))
          .getTemplateNames(BRAND_ID);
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
}