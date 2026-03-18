package com.mercedesbenz.om.common.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.request.ApiV1AlternativesRequest;
import com.mercedesbenz.om.common.dto.request.ApiV1AlternativesRequest.VehicleContracts;
import com.mercedesbenz.om.common.dto.response.ApiV1AlternativesResponseElem;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.exception.ConfigurationNotFoundException;
import com.mercedesbenz.om.common.exception.RegularBadRequestException;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.BuildabilityService;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.MasterDataService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AlternativesServiceImplTest {

  private static final String CUSTOMER_NUMBER = "C-001";
  private static final Long PORTFOLIO_ID = 1L;
  private static final String BRAND_NAME = "TestBrand";
  private static final String ISO_COUNTRY_CODE = "DE";
  private static final String COUNTRY_CODE = "080";
  private static final LocalDate DELIVERY_DATE = LocalDate.of(2026, 3, 5);
  private static final String CONFIGURATION_DATE = DELIVERY_DATE.toString();

  @Mock private CcsService ccsService;
  @Mock private BrandService brandService;
  @Mock private MasterDataService masterDataService;
  @Mock private BuildabilityService buildabilityService;
  @Mock private CountryService countryService;

  @InjectMocks
  private AlternativesServiceImpl service;

  @Test
  void alternatives_whenPortfolioIdIsNull_shouldThrowIllegalArgumentException() {
    // given
    var request = buildValidRequest();
    request.setPortfolioId(null);
    stubCountry();
    assertThrows(IllegalArgumentException.class,
        () -> service.alternatives(CUSTOMER_NUMBER, request));
    verify(brandService, never()).findByCustomerNumber(anyString());
  }

  @Test
  void alternatives_whenVehicleContractsIsNull_shouldThrowIllegalArgumentException() {
    // given
    var request = buildValidRequest();
    request.setVehicleContracts(null);
    stubCountry();
    assertThrows(IllegalArgumentException.class,
        () -> service.alternatives(CUSTOMER_NUMBER, request));
  }

  @Test
  void alternatives_whenRequestedDeliveryDateIsNull_shouldThrowIllegalArgumentException() {
    // given
    var request = buildValidRequest();
    request.setVehicleContracts(VehicleContracts.builder().requestedDeliveryDateFrom(null).build());
    stubCountry();
    // when / then
    assertThrows(IllegalArgumentException.class,
        () -> service.alternatives(CUSTOMER_NUMBER, request));
  }

  @Test
  void alternatives_whenVehicleConfigurationIsNull_shouldThrowIllegalArgumentException() {
    // given
    var request = buildValidRequest();
    request.setVehicleConfiguration(null);
    stubCountry();
    assertThrows(IllegalArgumentException.class,
        () -> service.alternatives(CUSTOMER_NUMBER, request));
  }

  @Test
  void alternatives_whenVehicleConfigurationEquipmentsIsEmpty_shouldThrowIllegalArgumentException() {
    // given
    var request = buildValidRequest();
    request.setVehicleConfiguration(
        ApiV1AlternativesRequest.VehicleConfiguration.builder()
            .vehicleConfigurationEquipments(Collections.emptyList())
            .build());
    stubCountry();
    assertThrows(IllegalArgumentException.class,
        () -> service.alternatives(CUSTOMER_NUMBER, request));
  }

  @Test
  void alternatives_whenAddedCodesIsNull_shouldThrowIllegalArgumentException() {
    // given
    var request = buildValidRequest();
    request.setAddedCodes(null);
    stubCountry();
    assertThrows(IllegalArgumentException.class,
        () -> service.alternatives(CUSTOMER_NUMBER, request));
  }

  @Test
  void alternatives_whenAddedCodesIsEmpty_shouldThrowIllegalArgumentException() {
    // given
    var request = buildValidRequest();
    request.setAddedCodes(Collections.emptyList());
    stubCountry();
    assertThrows(IllegalArgumentException.class,
        () -> service.alternatives(CUSTOMER_NUMBER, request));
  }

  @Test
  void alternatives_whenPortfolioBrandDoesNotMatchCallerBrand_shouldThrowRegularBadRequestException() {
    // given
    var request = buildValidRequest();
    var brand = buildBrand(BRAND_NAME);
    var portfolio = buildPortfolio("DifferentBrand");
    stubCountry();
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER)).thenReturn(brand);
    when(masterDataService.findPortfolioByPortfolioId(PORTFOLIO_ID)).thenReturn(portfolio);
    var ex = assertThrows(RegularBadRequestException.class,
        () -> service.alternatives(CUSTOMER_NUMBER, request));
    assertEquals("Provided Portfolio id is not authorized for the calling client", ex.getMessage());
  }

  @Test
  void alternatives_whenAllValidAndCcsReturnsAlternatives_shouldReturnFilteredList() {
    // given
    var request = buildValidRequest();
    var brand = buildBrand(BRAND_NAME);
    var portfolio = buildPortfolio(BRAND_NAME);
    var ccsElem = buildResponseElem(
        List.of(SelectableOptionCodeDto.builder().codeType("1").code("A00").build()),
        List.of(SelectableOptionCodeDto.builder().codeType("1").code("B11").build())
    );
    stubCountry();
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER)).thenReturn(brand);
    when(masterDataService.findPortfolioByPortfolioId(PORTFOLIO_ID)).thenReturn(portfolio);
    doNothing().when(buildabilityService).validateAgainstPortfolioCodes(any(), any(), any());
    when(ccsService.getAlternativesPublicApi(anyString(), anyString(), anyString(), anyString(),
        anyString(), anyString())).thenReturn(List.of(ccsElem));
    // when
    var result = service.alternatives(CUSTOMER_NUMBER, request);
    // then
    assertNotNull(result);
    assertEquals(1, result.size());
    verify(ccsService).getAlternativesPublicApi(anyString(), anyString(), anyString(),
        anyString(), anyString(), anyString());
  }

  @Test
  void alternatives_whenConsumingMarketIsNull_shouldDefaultToDeMarketCode() {
    var request = buildValidRequest();
    request.setConsumingMarket(null);
    var brand = buildBrand(BRAND_NAME);
    var portfolio = buildPortfolio(BRAND_NAME);
    var ccsElem = buildResponseElem(Collections.emptyList(), Collections.emptyList());
    when(countryService.findByCountryCode("080"))
        .thenReturn(Country.builder().isoCountryCode(ISO_COUNTRY_CODE).build());
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER)).thenReturn(brand);
    when(masterDataService.findPortfolioByPortfolioId(PORTFOLIO_ID)).thenReturn(portfolio);
    doNothing().when(buildabilityService).validateAgainstPortfolioCodes(any(), any(), any());
    when(ccsService.getAlternativesPublicApi(anyString(), anyString(), anyString(), anyString(),
        anyString(), anyString())).thenReturn(List.of(ccsElem));
    // when
    var result = service.alternatives(CUSTOMER_NUMBER, request);
    // then
    assertNotNull(result);
    verify(countryService).findByCountryCode("080");
  }

  @Test
  void alternatives_whenCcsReturnsEmptyList_shouldThrowRegularBadRequestException() {
    // given
    var request = buildValidRequest();
    var brand = buildBrand(BRAND_NAME);
    var portfolio = buildPortfolio(BRAND_NAME);
    stubCountry();
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER)).thenReturn(brand);
    when(masterDataService.findPortfolioByPortfolioId(PORTFOLIO_ID)).thenReturn(portfolio);
    doNothing().when(buildabilityService).validateAgainstPortfolioCodes(any(), any(), any());
    when(ccsService.getAlternativesPublicApi(anyString(), anyString(), anyString(), anyString(),
        anyString(), anyString())).thenReturn(Collections.emptyList());
    var ex = assertThrows(RegularBadRequestException.class,
        () -> service.alternatives(CUSTOMER_NUMBER, request));
    assertEquals("CCS Response is empty. No alternatives found.", ex.getMessage());
  }

  @Test
  void alternatives_whenAllAlternativesContainInvalidCode_shouldThrowRegularBadRequestException() {
    var request = buildValidRequest();
    var brand = buildBrand(BRAND_NAME);
    var portfolio = buildPortfolio(BRAND_NAME);
    portfolio.getConfiguration().getOptions()
        .add(SelectableOptionCodeDto.builder().codeType("1").code("INVALID_CODE").locked(false).valid(false).build());
    var ccsElem = buildResponseElem(
        List.of(SelectableOptionCodeDto.builder().codeType("1").code("INVALID_CODE").build()),
        Collections.emptyList()
    );
    stubCountry();
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER)).thenReturn(brand);
    when(masterDataService.findPortfolioByPortfolioId(PORTFOLIO_ID)).thenReturn(portfolio);
    doNothing().when(buildabilityService).validateAgainstPortfolioCodes(any(), any(), any());
    when(ccsService.getAlternativesPublicApi(anyString(), anyString(), anyString(), anyString(),
        anyString(), anyString())).thenReturn(List.of(ccsElem));
    var ex = assertThrows(RegularBadRequestException.class,
        () -> service.alternatives(CUSTOMER_NUMBER, request));
    assertEquals(
        "Alternative(s) are not compatible with portfolio. Please contact your key account manager",
        ex.getMessage());
  }

  @Test
  void alternatives_whenAllAlternativesRemoveMandatoryCode_shouldThrowRegularBadRequestException() {
    var request = buildValidRequest();
    var brand = buildBrand(BRAND_NAME);
    var portfolio = buildPortfolio(BRAND_NAME);
    portfolio.getConfiguration().getOptions()
        .add(SelectableOptionCodeDto.builder().codeType("1").code("MANDATORY_CODE").locked(true).valid(true).build());
    var ccsElem = buildResponseElem(
        Collections.emptyList(),
        List.of(SelectableOptionCodeDto.builder().codeType("1").code("MANDATORY_CODE").build())
    );
    stubCountry();
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER)).thenReturn(brand);
    when(masterDataService.findPortfolioByPortfolioId(PORTFOLIO_ID)).thenReturn(portfolio);
    doNothing().when(buildabilityService).validateAgainstPortfolioCodes(any(), any(), any());
    when(ccsService.getAlternativesPublicApi(anyString(), anyString(), anyString(), anyString(),
        anyString(), anyString())).thenReturn(List.of(ccsElem));
    var ex = assertThrows(RegularBadRequestException.class,
        () -> service.alternatives(CUSTOMER_NUMBER, request));
    assertEquals(
        "Alternative(s) are not compatible with portfolio. Please contact your key account manager",
        ex.getMessage());
  }

  @Test
  void alternatives_whenSomeAlternativesValidAndSomeNot_shouldReturnOnlyValidOnes() {
    // given
    var request = buildValidRequest();
    var brand = buildBrand(BRAND_NAME);
    var portfolio = buildPortfolio(BRAND_NAME);
    portfolio.getConfiguration().getOptions()
        .add(SelectableOptionCodeDto.builder().codeType("1").code("BAD_CODE").locked(false).valid(false).build());
    var validElem  = buildResponseElem(
        List.of(SelectableOptionCodeDto.builder().codeType("1").code("GOOD_CODE").build()),
        Collections.emptyList());
    var invalidElem = buildResponseElem(
        List.of(SelectableOptionCodeDto.builder().codeType("1").code("BAD_CODE").build()),
        Collections.emptyList());
    stubCountry();
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER)).thenReturn(brand);
    when(masterDataService.findPortfolioByPortfolioId(PORTFOLIO_ID)).thenReturn(portfolio);
    doNothing().when(buildabilityService).validateAgainstPortfolioCodes(any(), any(), any());
    when(ccsService.getAlternativesPublicApi(anyString(), anyString(), anyString(), anyString(),
        anyString(), anyString())).thenReturn(List.of(validElem, invalidElem));
    // when
    var result = service.alternatives(CUSTOMER_NUMBER, request);
    // then
    assertEquals(1, result.size());
  }

  @Test
  void alternatives_whenCcsThrowsConfigurationNotFoundException_shouldThrowRegularBadRequestExceptionWithDate() {
    // given
    var request = buildValidRequest();
    var brand = buildBrand(BRAND_NAME);
    var portfolio = buildPortfolio(BRAND_NAME);
    stubCountry();
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER)).thenReturn(brand);
    when(masterDataService.findPortfolioByPortfolioId(PORTFOLIO_ID)).thenReturn(portfolio);
    doNothing().when(buildabilityService).validateAgainstPortfolioCodes(any(), any(), any());
    when(ccsService.getAlternativesPublicApi(anyString(), anyString(), anyString(), anyString(),
        anyString(), anyString()))
        .thenThrow(new ConfigurationNotFoundException());
    var ex = assertThrows(RegularBadRequestException.class,
        () -> service.alternatives(CUSTOMER_NUMBER, request));
    assertEquals(
        "This portfolio model is not available on " + CONFIGURATION_DATE,
        ex.getMessage());
  }

  @Test
  void alternatives_whenBuildabilityServiceThrows_shouldPropagateExceptionBeforeCcsCall() {
    // given
    var request = buildValidRequest();
    var brand = buildBrand(BRAND_NAME);
    var portfolio = buildPortfolio(BRAND_NAME);
    stubCountry();
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER)).thenReturn(brand);
    when(masterDataService.findPortfolioByPortfolioId(PORTFOLIO_ID)).thenReturn(portfolio);
    doThrow(new RegularBadRequestException("invalid codes"))
        .when(buildabilityService)
        .validateAgainstPortfolioCodes(any(), any(), any());
    assertThrows(RegularBadRequestException.class,
        () -> service.alternatives(CUSTOMER_NUMBER, request));
    verify(ccsService, never()).getAlternativesPublicApi(anyString(), anyString(), anyString(),
        anyString(), anyString(), anyString());
  }

  private static ApiV1AlternativesRequest buildValidRequest() {
    return ApiV1AlternativesRequest.builder()
        .portfolioId(PORTFOLIO_ID)
        .consumingMarket(COUNTRY_CODE)
        .vehicleContracts(VehicleContracts.builder()
            .requestedDeliveryDateFrom(DELIVERY_DATE)
            .build())
        .vehicleConfiguration(ApiV1AlternativesRequest.VehicleConfiguration.builder()
            .vehicleConfigurationEquipments(
                List.of(VehicleConfigurationEquipmentDto.builder().codeType("1").code("A00").build()))
            .build())
        .addedCodes(List.of(SelectableOptionCodeDto.builder().codeType("1").code("Z01").build()))
        .build();
  }

  private void stubCountry() {
    when(countryService.findByCountryCode(COUNTRY_CODE))
        .thenReturn(Country.builder().isoCountryCode(ISO_COUNTRY_CODE).build());
  }

  private static Brand buildBrand(String name) {
    return Brand.builder()
        .id(1L)
        .name(name)
        .targetMarket("de_DE-080")
        .organization(Organization.builder()
            .organizationLevel(OrganizationLevel.DE)
            .build())
        .build();
  }

  private static MasterData buildPortfolio(String brandName) {
    var config = new Configuration();
    config.setOptions(new ArrayList<>());

    var portfolio = new MasterData();
    portfolio.setId(10L);
    portfolio.setBrand(buildBrand(brandName));
    portfolio.setConfiguration(config);
    portfolio.setActive(true);
    portfolio.setHidden(false);
    portfolio.setAvailableToOrder(true);
    return portfolio;
  }

  private static ApiV1AlternativesResponseElem buildResponseElem(
      List<SelectableOptionCodeDto> added,
      List<SelectableOptionCodeDto> removed) {
    return ApiV1AlternativesResponseElem.builder()
        .vehicleId("vehicle-001")
        .addedComponents(added)
        .removedComponents(removed)
        .updatedComponents(Collections.emptyList())
        .build();
  }
}

