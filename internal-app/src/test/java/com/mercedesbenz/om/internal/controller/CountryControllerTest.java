package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.mockito.Mockito.doNothing;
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
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.CountryController;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class CountryControllerTest extends AbstractControllerTest {

  public static final String API_COUNTRY_V_1 = "/api/country/v1";
  private static final long COUNTRY_ID = 1L;
  private static final String COUNTRY_NAME = "test-CountryName";
  private static final String EN_COUNTRY_NAME = "test-EnCountryName";
  private static final String COUNTRY_CODE = "test-CountryCode";
  private static final String ISO_COUNTRY_CODE = "test-isoCountryCode";
  @Autowired
  private final MockData mockData = new MockData();
  @Autowired
  private final Gson gson = new Gson();
  @Mock
  private CountryService countryService;
  @Mock
  private AuthorityHelper authorityHelper;

  @Override
  public Object getController() {
    return new CountryController(countryService, authorityHelper);
  }

  @Test
  void allTest() throws Exception {
    var mock = mockData.getCountry();
    var response = new PageImpl<>(List.of(mock));
    when(countryService.all(0, 25))
        .thenReturn(response);

    mockMvc.perform(get(API_COUNTRY_V_1)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.content.length()").value(response.getTotalElements()))
           .andExpect(jsonPath("$.content.[0].id").value(COUNTRY_ID))
           .andExpect(jsonPath("$.content.[0].countryName").value(COUNTRY_NAME))
           .andExpect(jsonPath("$.content.[0].enCountryName").value(EN_COUNTRY_NAME))
           .andExpect(jsonPath("$.content.[0].countryCode").value(COUNTRY_CODE))
           .andExpect(jsonPath("$.content.[0].isoCountryCode").value(ISO_COUNTRY_CODE))
           .andExpect(jsonPath("$.content.[0].active").value(ACTIVE));

    verify(countryService, times(1)).all(0, 25);
  }

  @Test
  void findByIdTest() throws Exception {
    var mock = mockData.getCountry();
    when(countryService.findById(COUNTRY_ID))
        .thenReturn(mock);

    mockMvc.perform(get(API_COUNTRY_V_1 +"/"+ COUNTRY_ID)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(COUNTRY_ID))
           .andExpect(jsonPath("$.countryName").value(COUNTRY_NAME))
           .andExpect(jsonPath("$.enCountryName").value(EN_COUNTRY_NAME))
           .andExpect(jsonPath("$.countryCode").value(COUNTRY_CODE))
           .andExpect(jsonPath("$.isoCountryCode").value(ISO_COUNTRY_CODE))
           .andExpect(jsonPath("$.active").value(ACTIVE));

    verify(countryService, times(1)).findById(COUNTRY_ID);
  }

  @Test
  void createTest() throws Exception {
    var mock = mockData.getCountry();
    when(countryService.create(mock))
        .thenReturn(mock);

    mockMvc.perform(post(API_COUNTRY_V_1)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isCreated())
           .andExpect(jsonPath("$.id").value(COUNTRY_ID))
           .andExpect(jsonPath("$.countryName").value(COUNTRY_NAME))
           .andExpect(jsonPath("$.enCountryName").value(EN_COUNTRY_NAME))
           .andExpect(jsonPath("$.countryCode").value(COUNTRY_CODE))
           .andExpect(jsonPath("$.isoCountryCode").value(ISO_COUNTRY_CODE))
           .andExpect(jsonPath("$.active").value(ACTIVE));
  }

  @Test
  void createOrUpdateTest() throws Exception {
    var mock = mockData.getCountry();
    var response = List.of(mock);
    when(countryService.createOrUpdate(response))
        .thenReturn(response);

    mockMvc.perform(post(API_COUNTRY_V_1 + "/create-or-update")
               .content(gson.toJson(response))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0].id").value(COUNTRY_ID))
           .andExpect(jsonPath("$.[0].countryName").value(COUNTRY_NAME))
           .andExpect(jsonPath("$.[0].enCountryName").value(EN_COUNTRY_NAME))
           .andExpect(jsonPath("$.[0].countryCode").value(COUNTRY_CODE))
           .andExpect(jsonPath("$.[0].isoCountryCode").value(ISO_COUNTRY_CODE))
           .andExpect(jsonPath("$.[0].active").value(ACTIVE));
  }

  @Test
  void updateTest() throws Exception {
    var mock = mockData.getCountry();
    var countryDtoMock = mockData.getCountryDto();
    when(countryService.update(COUNTRY_ID, mock))
        .thenReturn(mock);

    mockMvc.perform(put(API_COUNTRY_V_1 + "/"+COUNTRY_ID)
               .content(gson.toJson(countryDtoMock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(COUNTRY_ID))
           .andExpect(jsonPath("$.countryName").value(COUNTRY_NAME))
           .andExpect(jsonPath("$.enCountryName").value(EN_COUNTRY_NAME))
           .andExpect(jsonPath("$.countryCode").value(COUNTRY_CODE))
           .andExpect(jsonPath("$.isoCountryCode").value(ISO_COUNTRY_CODE))
           .andExpect(jsonPath("$.active").value(ACTIVE));
  }

  @Test
  void deleteOrUndoByIdsTest() throws Exception {
    var mock = mockData.getExportIdSetRequest();

    doNothing().when(countryService)
               .deleteOrUndoByIds(mock.getIds(), ACTIVE);

    mockMvc.perform(delete(API_COUNTRY_V_1)
               .param("active", String.valueOf(ACTIVE))
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());

    verify(countryService, times(1)).deleteOrUndoByIds(mock.getIds(), ACTIVE);
  }
}
