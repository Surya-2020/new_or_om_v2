package com.mercedesbenz.om.common.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ctc.wstx.util.StringUtil;
import com.mercedesbenz.om.common.client.CcsClient;
import com.mercedesbenz.om.common.dto.ApiV1ConstraintsResponse;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.ComponentCategoryDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.OnlineCode;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SalesRefConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.TechnicalConfigurationDto;
import com.mercedesbenz.om.common.dto.response.ApiV1AlternativesResponseElem;
import com.mercedesbenz.om.common.dto.response.CcsHealthResponse;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.property.CcsProperty;
import com.mercedesbenz.om.common.property.CcsProperty.OnlineCodeConfig;
import com.mercedesbenz.om.common.service.impl.CcsServiceImpl;

import lombok.SneakyThrows;

@ExtendWith(MockitoExtension.class)
class CcsServiceTest {

  @Mock
  private CcsClient ccsClient;

  @Mock
  private CcsProperty ccsProperty;

  @InjectMocks
  private CcsServiceImpl ccsService;


  private static final String MODEL = "90763513_O5A";
  private static final String MARKET = "de_DE-OR";
  private static final String SCHEMA = "http";
  private static final String BASE_URL = "production.ccs.cloudengine.mercedes-benz.com/ccs-gw/api";
  private static final String VIEWS = "TECH";
  private static final LocalDate LOCAL_DATE_NOW = LocalDate.now();
  private static final String CONFIGURATION_DATE = LOCAL_DATE_NOW.toString();
  private static final String PRICING_DATE = LOCAL_DATE_NOW.toString();


  @Test
  void should_getOnlineCode() {
    // given
    when(ccsProperty.onlineCodeConfig()).thenReturn(new OnlineCodeConfig("url", "url-configuration"));
    OnlineCode onlineCode = new OnlineCode();
    when(ccsClient.postRequest(anyString(), any(), eq(OnlineCode.class)))
        .thenReturn(new ResponseEntity<>(onlineCode, HttpStatus.OK));

    // when
    OnlineCode result = ccsService.getOnlineCode("12345");

    // then
    assertEquals(onlineCode, result);
    verify(ccsProperty).onlineCodeConfig();
    verify(ccsClient).postRequest(
        "url?views&configurationDate&pricingDate&salesLevel",
        Map.of("vehicleId", "12345"),
        OnlineCode.class);
  }

  @Test
  void testGetVehicleConfig() {
    String configuration = "vehicles/"+String.join("__", MARKET, MODEL,"0-546");
    VehicleConfigurationDto mockVehicleConfigurationDto = new VehicleConfigurationDto();
    VehicleConfigDto mockVehicleConfigDto = new VehicleConfigDto();
    mockVehicleConfigurationDto.setVehicleConfiguration(mockVehicleConfigDto);
    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn(BASE_URL);
//    when(ccsProperty.buildabilityConfig())
//        .thenReturn(new CcsProperty.BuildabilityConfig("vehicle-config"));
    when(ccsProperty.buildabilityVehicle())
    .thenReturn(new CcsProperty.BuildabilityVehicle(configuration));
    when(ccsProperty.views()).thenReturn(VIEWS);
    when(ccsProperty.salesLevel()).thenReturn("salesLevel");
    when(ccsClient.sendRequest(anyString(), eq(VehicleConfigurationDto.class)))
        .thenReturn(new ResponseEntity<>(mockVehicleConfigurationDto, HttpStatus.OK));

//    VehicleConfigDto result = ccsService.getVehicleConfig(MODEL, configuration, CONFIGURATION_DATE,
//        PRICING_DATE, MARKET);
    VehicleConfigDto result = ccsService.getVehicleConfig(configuration, CONFIGURATION_DATE,
            PRICING_DATE);

    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequest(anyString(), eq(VehicleConfigurationDto.class));
  }

  @Test
  void testGetSalesRefConfiguration() {
    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn(BASE_URL);
    when(ccsProperty.masterDataConfig()).thenReturn(
        new CcsProperty.MasterDataConfig("urlSalesRefName", "urlSelectables", "urlBaseConfig",
            "urlConstraints"));
    when(ccsProperty.views()).thenReturn(VIEWS);
    when(ccsClient.sendRequest(anyString(), eq(SalesRefConfigurationDto.class)))
        .thenReturn(new ResponseEntity<>(new SalesRefConfigurationDto(), HttpStatus.OK));

    SalesRefConfigurationDto result = ccsService.getSalesRefConfiguration(CONFIGURATION_DATE,
        PRICING_DATE, MODEL, MARKET);

    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequest(anyString(), eq(SalesRefConfigurationDto.class));
  }

  @Test
  void testGetBaseVehicleInformation() {
    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn(BASE_URL);
    when(ccsProperty.masterDataConfig()).thenReturn(
        new CcsProperty.MasterDataConfig("urlSalesRefName", "urlSelectables", "urlBaseConfig",
            "urlConstraints"));
    when(ccsProperty.views()).thenReturn(VIEWS);
    when(ccsClient.sendRequest(anyString(), eq(SalesRefConfigurationDto.class)))
        .thenReturn(new ResponseEntity<>(new SalesRefConfigurationDto(), HttpStatus.OK));

    SalesRefConfigurationDto result = ccsService.getBaseVehicleInformation(CONFIGURATION_DATE,
        PRICING_DATE, MODEL, MARKET);

    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequest(anyString(), eq(SalesRefConfigurationDto.class));
  }

  @Test
  void testGetSelectablesConfig() {
    String configuration = "config1";

    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn(BASE_URL);
    when(ccsProperty.masterDataConfig()).thenReturn(
        new CcsProperty.MasterDataConfig("urlSalesRefName", "urlSelectables", "urlBaseConfig",
            "urlConstraints"));
    when(ccsProperty.views()).thenReturn(VIEWS);
    when(ccsClient.sendRequest(anyString(), eq(SelectableConfigurationDto.class)))
        .thenReturn(new ResponseEntity<>(new SelectableConfigurationDto(), HttpStatus.OK));

    SelectableConfigurationDto result = ccsService.getSelectablesConfig(MODEL, configuration,
        CONFIGURATION_DATE, PRICING_DATE, MARKET);

    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequest(anyString(), eq(SelectableConfigurationDto.class));
  }

  @Test
  void testGetSelectablesConfigLongDescription() {
    String configuration = "config1";

    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn(BASE_URL);
    when(ccsProperty.masterDataConfig()).thenReturn(
        new CcsProperty.MasterDataConfig("urlSalesRefName", "urlSelectables", "urlBaseConfig",
            "urlConstraints"));
    when(ccsProperty.configuratorViews()).thenReturn("configuratorViews");
    when(ccsClient.sendRequest(anyString(), eq(SelectableConfigurationDto.class)))
        .thenReturn(new ResponseEntity<>(new SelectableConfigurationDto(), HttpStatus.OK));

    SelectableConfigurationDto result = ccsService.getSelectablesConfigLongDescription(MODEL,
        configuration, CONFIGURATION_DATE, PRICING_DATE, MARKET);

    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequest(anyString(), eq(SelectableConfigurationDto.class));
  }

  @Test
  void testGetTechnicalConfig() {
    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn(BASE_URL);
    when(ccsProperty.masterDataConfig()).thenReturn(
        new CcsProperty.MasterDataConfig("urlSalesRefName", "urlSelectables", "urlBaseConfig",
            "urlConstraints"));
    when(ccsProperty.views()).thenReturn(VIEWS);
    when(ccsClient.sendRequest(anyString(), eq(TechnicalConfigurationDto.class)))
        .thenReturn(new ResponseEntity<>(new TechnicalConfigurationDto(), HttpStatus.OK));

    TechnicalConfigurationDto result = ccsService.getTechnicalConfig(MODEL, CONFIGURATION_DATE,
        PRICING_DATE, MARKET);

    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequest(anyString(), eq(TechnicalConfigurationDto.class));
  }

  @Test
  void testGetConstraints() {
    LocalDate configurationDate = LocalDate.of(2023, 1, 1);
    LocalDate pricingDate = LocalDate.of(2023, 1, 2);
    String salesLevel = "salesLevel1";

    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn("example.com");
    when(ccsProperty.masterDataConfig()).thenReturn(
        new CcsProperty.MasterDataConfig("urlSalesRefName", "urlSelectables", "urlBaseConfig",
            "urlConstraints"));
    when(ccsClient.sendRequest(anyString(), eq(ApiV1ConstraintsResponse.class)))
        .thenReturn(new ResponseEntity<>(new ApiV1ConstraintsResponse(), HttpStatus.OK));

    ApiV1ConstraintsResponse result = ccsService.getConstraints(MARKET, MODEL, configurationDate, pricingDate,
        salesLevel,null,null);

    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequest(anyString(), eq(ApiV1ConstraintsResponse.class));
  }

  @Test
  void testGetModels() {
    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn("example.com");
    when(ccsProperty.modelsConfig()).thenReturn(new CcsProperty.ModelsConfig("modelsConfigUrl"));
    when(ccsProperty.views()).thenReturn(VIEWS);
    when(ccsClient.sendRequest(anyString(), any(ParameterizedTypeReference.class)))
        .thenReturn(new ResponseEntity<>(List.of(new SalesRefConfigurationDto()), HttpStatus.OK));

    List<SalesRefConfigurationDto> result = ccsService.getModels(MARKET, CONFIGURATION_DATE,
        PRICING_DATE);

    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequest(anyString(), any(ParameterizedTypeReference.class));
  }

  @Test
  void testGetAlternatives() {
    String configuration = "config1";
    String option = "option1";

    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn(BASE_URL);
    when(ccsProperty.alternatives()).thenReturn(
        new CcsProperty.Alternatives("alternativesUrl", 10));
    when(ccsProperty.views()).thenReturn(VIEWS);
    when(ccsClient.sendRequest(anyString(), any(ParameterizedTypeReference.class)))
        .thenReturn(new ResponseEntity<>(List.of(new SessionAlternative()), HttpStatus.OK));

    List<SessionAlternative> result = ccsService.getAlternatives(MODEL, configuration,
        CONFIGURATION_DATE, PRICING_DATE, MARKET, option);

    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequest(anyString(), any(ParameterizedTypeReference.class));
  }

  @Test
  void testGetOptionsFromTechnicalConfig() {
    String requestDeliveryDate = "2023-01-01";

    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn(BASE_URL);
    when(ccsProperty.masterDataConfig()).thenReturn(
        new CcsProperty.MasterDataConfig("urlSalesRefName", "urlSelectables", "urlBaseConfig",
            "urlConstraints"));
    when(ccsProperty.configuratorViews()).thenReturn("configuratorViews");

    TechnicalConfigurationDto technicalConfigurationDto = TechnicalConfigurationDto.builder()
                                                                                   .configurationId(
                                                                                       "configId1")
                                                                                   .vehicleComponents(
                                                                                       Collections.emptyList())
                                                                                   .componentCategories(
                                                                                       Collections.emptyList())
                                                                                   .build();

    SelectableConfigurationDto selectableConfigurationDto = SelectableConfigurationDto.builder()
                                                                                      .componentCategories(
                                                                                          Collections.emptyList())
                                                                                      .vehicleComponents(
                                                                                          Map.of())
                                                                                      .build();

    when(ccsClient.sendRequest(anyString(), eq(TechnicalConfigurationDto.class)))
        .thenReturn(new ResponseEntity<>(technicalConfigurationDto, HttpStatus.OK));
    when(ccsClient.sendRequest(anyString(), eq(SelectableConfigurationDto.class)))
        .thenReturn(new ResponseEntity<>(selectableConfigurationDto, HttpStatus.OK));

    List<SelectableOptionCodeDto> result = ccsService.getOptionsFromTechnicalConfig(MODEL,
        MARKET, requestDeliveryDate);

    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequest(anyString(), eq(TechnicalConfigurationDto.class));
    verify(ccsClient, times(1)).sendRequest(anyString(), eq(SelectableConfigurationDto.class));
  }

  @Test
  void testGetAlternativesPublicApi() {
    String configuration = "config1";
    String alternativesId = "altId1";

    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn(BASE_URL);
    when(ccsProperty.alternatives())
        .thenReturn(
            new CcsProperty.Alternatives("alternativesUrl", 5));
    when(ccsProperty.views()).thenReturn(VIEWS);
    when(ccsClient.sendRequest(anyString(), any(ParameterizedTypeReference.class)))
        .thenReturn(
            new ResponseEntity<>(List.of(new ApiV1AlternativesResponseElem()), HttpStatus.OK));

    List<ApiV1AlternativesResponseElem> result = ccsService.getAlternativesPublicApi(MODEL,
        configuration, CONFIGURATION_DATE, PRICING_DATE, MARKET, alternativesId);

    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequest(anyString(), any(ParameterizedTypeReference.class));
  }

  @Test
  void testGetHealth() {
    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn(BASE_URL);
    when(ccsProperty.healthUrl()).thenReturn("healthUrl");
    when(ccsClient.sendRequest(anyString(), eq(CcsHealthResponse.class)))
        .thenReturn(new ResponseEntity<>(new CcsHealthResponse(), HttpStatus.OK));

    CcsHealthResponse result = ccsService.getHealth();

    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequest(anyString(), eq(CcsHealthResponse.class));
  }

  @Test
  @SneakyThrows
  void testGetOptionsWithSecondLevelAttr() {
    SelectableOptionCodeDto optionCodeDto = SelectableOptionCodeDto
        .builder()
        .id("key1")
        .build();
    ComponentCategoryDto secondLevelNode = ComponentCategoryDto
        .builder()
        .categoryName("Second Level")
        .categorySortId(1)
        .componentIds(List.of("key1"))
        .build();

    ComponentCategoryDto parentNode = ComponentCategoryDto
        .builder()
        .subcategories(List.of(secondLevelNode))
        .build();

    SelectableConfigurationDto config = SelectableConfigurationDto
        .builder()
        .vehicleComponents(Map.of("key1", optionCodeDto))
        .componentCategories(List.of(parentNode))
        .build();

    Method getOptionsWithSecondLevelAttrMethod = CcsServiceImpl.class.getDeclaredMethod(
        "getOptionsWithSecondLevelAttr", SelectableConfigurationDto.class);
    getOptionsWithSecondLevelAttrMethod.setAccessible(true);

    List<SelectableOptionCodeDto> result = (List<SelectableOptionCodeDto>) getOptionsWithSecondLevelAttrMethod
        .invoke(ccsService, config);

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals("Second Level", result.get(0)
                                       .getSecondLevelCategoryName());
    assertEquals(1, result.get(0)
                          .getSecondLevelCategorySortId());
  }

  @Test
  @SneakyThrows
  void testFindContainedOptionsAndSetSecondLevelAttr() {
    List<SelectableOptionCodeDto> options = new ArrayList<>();
    SelectableOptionCodeDto optionCodeDto = new SelectableOptionCodeDto();
    optionCodeDto.setId("key1");
    options.add(optionCodeDto);

    ComponentCategoryDto secondComponent = ComponentCategoryDto.builder()
                                                               .categoryName("Second Level")
                                                               .categorySortId(1)
                                                               .componentIds(List.of("key1"))
                                                               .build();

    Method findContainedOptionsAndSetSecondLevelAttrMethod = CcsServiceImpl.class.getDeclaredMethod(
        "findContainedOptionsAndSetSecondLevelAttr", List.class, ComponentCategoryDto.class);
    findContainedOptionsAndSetSecondLevelAttrMethod.setAccessible(true);

    findContainedOptionsAndSetSecondLevelAttrMethod.invoke(ccsService, options, secondComponent);

    assertEquals("Second Level", options.get(0)
                                        .getSecondLevelCategoryName());
    assertEquals(1, options.get(0)
                           .getSecondLevelCategorySortId());
  }
  
  @Test
  void test_GetVehicleConfig_WithConfigCall() {
    String configuration = "0-546";
    VehicleConfigDto mockVehicleConfigDto = new VehicleConfigDto();
    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn(BASE_URL);
    when(ccsProperty.buildabilityConfig())
        .thenReturn(new CcsProperty.BuildabilityConfig("vehicle-config"));
    when(ccsProperty.views()).thenReturn(VIEWS);
    when(ccsProperty.salesLevel()).thenReturn("salesLevel");
    when(ccsClient.sendRequest(anyString(), eq(VehicleConfigDto.class)))
        .thenReturn(new ResponseEntity<>(mockVehicleConfigDto, HttpStatus.OK));
    VehicleConfigDto result = ccsService.getVehicleConfig(MODEL, configuration, CONFIGURATION_DATE,
        PRICING_DATE, MARKET);
    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequest(anyString(), eq(VehicleConfigDto.class));
  }
  
  
  @Test
  void test_GetgetOnlineCodeConfiguration() {
    var onlineCode = "12345678";
    when(ccsProperty.scheme()).thenReturn(SCHEMA);
    when(ccsProperty.baseUrl()).thenReturn(BASE_URL);
    when(ccsProperty.onlineCodeConfig()).thenReturn(
        new CcsProperty.OnlineCodeConfig("url", "url-configuration"));
    when(ccsClient.sendRequestForOnlineCode(anyString(), eq(VehicleConfigDto.class)))
        .thenReturn(new ResponseEntity<>(new VehicleConfigDto(), HttpStatus.OK));
    VehicleConfigDto result = ccsService.getOnlineCodeConfiguration(onlineCode);
    assertNotNull(result);
    verify(ccsClient, times(1)).sendRequestForOnlineCode(anyString(), eq(VehicleConfigDto.class));
  }
}
