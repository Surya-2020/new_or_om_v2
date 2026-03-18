package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.fge.jsonpatch.JsonPatch;
import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.request.LineItems;
import com.mercedesbenz.om.common.dto.session.OnlineCodeRequest;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.SessionService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.SessionController;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired; 
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class SessionControllerTest extends AbstractControllerTest {

  public static final String API_CONFIGURATOR_V_1 = "/api/configurator/v1/";
  private static final long ID = 1L;
  private static final long PORTFOLIO_ID = 1L;
  private static final long BRAND_ID = 1L;
  private static final String TOGGLE = "selected";
  private static final boolean ACTIVATED = true;
  private static final List<String> CODES = new ArrayList<>();
  private static final LocalDate now = LocalDate.now();
  @Mock
  private SessionService sessionService;
  @Mock
  private AuthorityHelper authorityHelper;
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
    return new SessionController(sessionService, authorityHelper);
  }

  @Test
  void initTest() throws Exception {
    var mock = mockData.getSessionRequest();

    when(sessionService.init(BRAND_ID, mock)).thenReturn(100L);
    mockMvc.perform(post(API_CONFIGURATOR_V_1 + "init")
               .contentType(MediaType.APPLICATION_JSON)
               .param("brandId", String.valueOf(BRAND_ID))
               .content(gson.toJson(mock))
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").value(100L));
  }

  @Test
  void retrieveTest() throws Exception {
    var mock = mockData.getSessionView();
    when(sessionService.retrieve(ID, PORTFOLIO_ID, "en",true))
        .thenReturn(mock);

    mockMvc.perform(get(API_CONFIGURATOR_V_1 + ID)
               .contentType(MediaType.APPLICATION_JSON)
               .param("masterDataId", String.valueOf(PORTFOLIO_ID))
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.portfolioId").value(mock.getPortfolioId()))
           .andExpect(jsonPath("$.portfolioName").value(mock.getPortfolioName()));
  }

  @Test
  void retrieveOnlineCodeTest() throws Exception {
    var mock = mockData.getOnlineCode();
    var request = OnlineCodeRequest.builder()
            .sessionId(ID)
            .build();
    when(sessionService.retrieveOnlineCode(ID))
            .thenReturn(mock);

    mockMvc.perform(post(API_CONFIGURATOR_V_1 + "onlineCode")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(gson.toJson(request))
                    .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.onlineCode").value("test-Code"));
  }

  @Test
  void buildabilityCheckTest() throws Exception {
    var mock = mockData.getSessionAlternatives();
    when(sessionService.buildabilityCheck(ID, now))
        .thenReturn(mock);

    mockMvc.perform(get(API_CONFIGURATOR_V_1 + ID + "/buildability-check")
               .contentType(MediaType.APPLICATION_JSON)
               .param("buildabilityDate", now.toString())
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.alternatives.length()").value(mock.getAlternatives()
                                                                    .size()));
  }

  @Test
  void alternativesTest() throws Exception {
    var mock = mockData.getSessionAlternatives();
    var sessionChangeOptions = mockData.getSessionChangeOptions();
    when(sessionService.alternatives(ID, sessionChangeOptions))
        .thenReturn(mock);

    mockMvc.perform(put(API_CONFIGURATOR_V_1 + ID)
               .contentType(MediaType.APPLICATION_JSON)
               .content(gson.toJson(sessionChangeOptions))
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.alternatives.length()").value(mock.getAlternatives()
                                                                    .size()));
  }

  @Test
  void updateConfigurationIdTest() throws Exception {
    var mock = mockData.getSessionAlternative();
    var captor = ArgumentCaptor.forClass(SessionAlternative.class);
    when(sessionService.updateConfigurationId(eq(ID), captor.capture()))
        .thenReturn(100L);

    mockMvc.perform(put(API_CONFIGURATOR_V_1 + ID + "/configuration")
               .contentType(MediaType.APPLICATION_JSON)
               .content(gson.toJson(mock))
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").value(100L));

    assertEquals(mock.getAddedComponents()
                     .get(0)
                     .getCode(),
        captor.getValue()
              .getAddedComponents()
              .get(0)
              .getCode());
  }

  @Test
  void optionTest() throws Exception {
    var mock = mockData.getSelectableOptionCodeDto();
    var captor = ArgumentCaptor.forClass(SelectableOptionCodeDto.class);
    when(sessionService.option(eq(ID), captor.capture()))
        .thenReturn(100L);

    mockMvc.perform(put(API_CONFIGURATOR_V_1 + ID + "/option")
               .contentType(MediaType.APPLICATION_JSON)
               .content(gson.toJson(mock))
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").value(100L));

    assertEquals(mock.getCode(), captor.getValue()
                                       .getCode());
  }

  @Test
  void updatePossibleConfiguratorOptionsTest() throws Exception {
    mockMvc.perform(put(API_CONFIGURATOR_V_1 + ID + "/toggle")
               .contentType(MediaType.APPLICATION_JSON)
               .param("toggle", TOGGLE)
               .param("activated", String.valueOf(ACTIVATED))
               .content(gson.toJson(CODES))
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());
  }

  @Test
  void createPortfolioTest() throws Exception {
    var mock = mockData.getMasterDataDto();
    var portfolioCreateOrEditRequest = mockData.getPortfolioCreateOrEditRequest();
    when(sessionService.createPortfolio(ID, PORTFOLIO_ID, portfolioCreateOrEditRequest))
        .thenReturn(mock);

    mockMvc.perform(post(API_CONFIGURATOR_V_1 + ID + "/portfolio")
               .contentType(MediaType.APPLICATION_JSON)
               .param("masterDataId", String.valueOf(PORTFOLIO_ID))
               .content(gson.toJson(portfolioCreateOrEditRequest))
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.customerModelName").value(mock.getCustomerModelName()));
  }

//  @Test
//  void savePortfolioTest() throws Exception {
//    var mock = mockData.getMasterDataDto();
//    when(sessionService.savePortfolio(ID, PORTFOLIO_ID, lineItemsMock()))
//        .thenReturn(mock);
//
//    mockMvc.perform(put(API_CONFIGURATOR_V_1 + ID + "/save")
//               .contentType(MediaType.APPLICATION_JSON)
//               .param("masterDataId", String.valueOf(PORTFOLIO_ID))
//               .accept(MediaType.APPLICATION_JSON_VALUE))
//           .andExpect(status().isOk())
//           .andExpect(jsonPath("$.customerModelName").value(mock.getCustomerModelName()));
//  }

  @Test
  void testPatch() throws Exception {
    String patchJson = " [{ \"op\": \"replace\", \"path\": \"/deltaWeight/amount\", \"value\": 123321 }]";
    when(sessionService.patch(anyLong(), any(String.class))).thenReturn(100L);
    mockMvc.perform(patch(API_CONFIGURATOR_V_1 + ID).characterEncoding(UTF8)
                                                    .content(patchJson)
                                                    .contentType("application/json-patch+json")
                                                    .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").value(100L));
  }

  @Test
  void testUpdateWeight() throws Exception {
    when(sessionService.updateWeight(eq(ID), any(WeightDto.class)))
        .thenReturn(ID);

    mockMvc.perform(put(API_CONFIGURATOR_V_1 + ID + "/configuration/weight")
               .contentType(MediaType.APPLICATION_JSON)
               .content(gson.toJson(WeightDto.builder()
                                             .build())))
           .andExpect(status().isOk());
  }
  
  private static LineItems lineItemsMock() {
	    return LineItems.builder()
	                .lineItem1("PDI")
	                .lineItem1NonDiscPrice("100")
	                .lineItem2("Additional Costs")
	                .lineItem2NonDiscPrice("100")
	                .build();
	  }
}
