package com.mercedesbenz.om.external.controller;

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
import com.mercedesbenz.om.common.service.TypeChangeService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockData;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.MasterDataController;
import com.mercedesbenz.om.external.contoller.TypeChangeController;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_MASTER_DATA_PORTFOLIO_FILENAME;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static java.lang.Boolean.TRUE;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class TypeChangeControllerTest extends AbstractControllerTest {

  public static final String API_TYPE_CHANGE_V_1 = "/api/type-change/v1/";
  private static final long ID = 1111_1111L;
  private static final LocalDate LOCAL_DATE = LocalDate.of(2023, 3, 22);
  private static final long BRAND_ID = 1L;
  private static final String COLUMN_NAME = "baumuster";

  private static ObjectMapper objectMapper;

  @Mock
  private TypeChangeService typeChangeService;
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
    return new TypeChangeController(typeChangeService, masterDataService, authorityHelper);
  }

  @Test
  void typeChangeSearchTest() throws Exception {
    var mock = mockData.getMasterData();
    mock.setValidFrom(LOCAL_DATE);
    mock.setValidTo(LOCAL_DATE);
    mock.setLastModifiedDate(ZonedDateTime.now());
    mock.setConfigurationDate(LOCAL_DATE);
    mock.setConfiguration(Configuration.builder()
            .active(OmConstants.ACTIVE)
            .build());
    Page<MasterData> response = new PageImpl<>(List.of(mock));
    when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(anyLong(),anyLong())).thenReturn(mock);
    when(typeChangeService.getTypeChangePortfolios(any(MasterData.class), anyLong(), any(MasterDataType.class),anyBoolean(),
            any()))
            .thenReturn(response);
    var pageableRequest = new PageableRequest();
    var pageDto = new PageDto();
    pageDto.setPageNumber(1);
    pageDto.setPageSize(10);
    pageableRequest.setPageable(pageDto);
    pageableRequest.setSearchValue("");
    mockMvc.perform(post(API_TYPE_CHANGE_V_1 + "search")
                    .param("portfolioId", String.valueOf(ID))
                    .param("brandId", String.valueOf(ID))
                    .param("type", MasterDataType.SALES_TYPES.name())
                    .characterEncoding(OmConstants.UTF8)
                    .content(objectMapper.writeValueAsString(pageableRequest))
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.currentPortfolio.id").value(1L))
            .andExpect(jsonPath("$.typeChangePortfolios.content.length()").value(1));
  }

    
    @Test
    void filterOptionsTest() throws Exception {
      var response = List.of(
          "873678345",
          "878394564");
      when(typeChangeService.getTypeChangeFilters(ID, COLUMN_NAME, MasterDataType.SALES_TYPES, ACTIVE, BRAND_ID))
              .thenReturn(response);
      mockMvc.perform(get(API_TYPE_CHANGE_V_1 + "filter-options")
                  .param("portfolioId", String.valueOf(ID))
                 .param("brandId", String.valueOf(BRAND_ID))
                 .param("current", String.valueOf(ACTIVE))
                 .param("columnName", COLUMN_NAME)
                 .characterEncoding(OmConstants.UTF8)
                 .contentType(MediaType.APPLICATION_JSON)
                 .accept(MediaType.APPLICATION_JSON_VALUE))
             .andExpect(status().isOk())
             .andExpect(jsonPath("$.[0]").value(response.get(0)));
    }
}