package com.mercedesbenz.om.common.service;


import com.mercedesbenz.om.common.dto.bbc.*;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.exception.*;
import com.mercedesbenz.om.common.service.impl.BuildabilityServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.mercedesbenz.om.common.util.OmConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuildabilityServiceTest {

  @Mock
  private BrandService brandService;
  @Mock
  private MasterDataService masterDataService;
  @Mock
  private OrderRequestValidationService orderRequestValidationService;
  @Mock
  private CcsService ccsService;
  @Mock
  private CountryService countryService;
  @Mock
  private PriceProtectionService priceProtectionService;

  private BuildabilityService buildabilityService;

  private static final Long ID = 1L;
  private static final Long BRAND_ID = 3L;
  private static final String RANGE = "VS10";
  private static final String CODE_VALIDATION_FAILURE_MESSAGE = "Invalid code format for code: ";
  private static final String DUPLICATE_CODES_MESSAGE = "Following codes aren't unique: ";

  @BeforeEach
  void setup() {
    buildabilityService = new BuildabilityServiceImpl(brandService, masterDataService,
        orderRequestValidationService, ccsService, countryService, priceProtectionService);
  }

  @Test
  void AvailabilityCheckTest_Case1() {
    var masterData = masterDataMock();
    masterData.setHidden(ACTIVE);

    var exception = assertThrows(PortfolioHiddenValidationException.class,
            () -> buildabilityService.check(null, 0d, 0d, 0d,
                    null, "", masterData, 0d, 0d, null,
                    null, false, false, ""));
      assertEquals(PORTFOLIO_DEACTIVATED, exception.getMessage());
  }

  @Test
  void AvailabilityCheckTest_Case2() {
    var masterData = masterDataMock();
    masterData.setActive(false);

    var exception = assertThrows(PortfolioNotActiveValidationException.class,
            () -> buildabilityService.check(null, 0d, 0d, 0d,
                    null, "", masterData, 0d, 0d, null,
                    null, false, false, ""));
    assertEquals(PORTFOLIO_ARCHIVED, exception.getMessage());
  }

  @Test
  void RequestedDeliveryDateValidationTest_Case1() {
    /*
     *  requested delivery date is valid and after the earliest possible date not falling *
     *  requested delivery date is not within portfolio validity
     *  earlier possible data is within portfolio validity
     * */
    var masterData = masterDataMock();
    var brand = brandMock();

    var today = LocalDate.now();
    var yesterday = LocalDate.now().minusDays(1L);
    var tomorrow = LocalDate.now().plusDays(1L);
    var tenDaysFromNow = LocalDate.now().plusDays(10L);
    masterData.setValidFrom(yesterday);
    masterData.setValidTo(tomorrow);

    when(orderRequestValidationService.getTimeSpan(BRAND_ID, RANGE))
            .thenReturn(0L);

    var exception = assertThrows(RequestedDeliveryDateValidationException.class,
            () -> buildabilityService.check(null, 0d, 0d, 0d,
                    tenDaysFromNow, "", masterData, 0d, 0d, brand,
                    null, false, false, ""));
    var expectedErrorMsg = String.format(
            "Requested Deliv. Date should be within %s - %s",
            DD_MM_YYYY_DTF.format(today),
            DD_MM_YYYY_DTF.format(tomorrow)
    );
    assertEquals(expectedErrorMsg, exception.getMessage());
  }

  @Test
  void RequestedDeliveryDateValidationTest_Case2() {
    /*
     *  requested delivery date is valid and after the earliest possible date not falling *
     *  requested delivery date is not within portfolio validity
     *  earlier possible data is not within portfolio validity
     * */
    var masterData = masterDataMock();
    var brand = brandMock();

    var yesterday = LocalDate.now().minusDays(1L);
    var tomorrow = LocalDate.now().plusDays(1L);
    var tenDaysFromNow = LocalDate.now().plusDays(10L);
    masterData.setValidFrom(yesterday);
    masterData.setValidTo(tomorrow);

    when(orderRequestValidationService.getTimeSpan(BRAND_ID, RANGE))
            .thenReturn(10L);

    var exception = assertThrows(RequestedDeliveryDateValidationException.class,
            () -> buildabilityService.check(null, 0d, 0d, 0d,
                    tenDaysFromNow, "", masterData, 0d, 0d, brand,
                    null, false, false, ""));
    var expectedErrorMsg = String.format(
            "Requested Deliv. Date should be within %s - %s",
            DD_MM_YYYY_DTF.format(yesterday),
            DD_MM_YYYY_DTF.format(tomorrow)
    );
    assertEquals(expectedErrorMsg, exception.getMessage());
  }

  @Test
  void RequestedDeliveryDateValidationTest_Case3() {
    /*
     *  requested delivery date is before the earliest possible date not falling *
     *  earlier possible data is within portfolio validity
     * */
    var masterData = masterDataMock();
    var brand = brandMock();

    var today = LocalDate.now();
    var yesterday = LocalDate.now().minusDays(1L);
    var tomorrow = LocalDate.now().plusDays(1L);
    var dayAfterTomorrow = LocalDate.now().plusDays(2L);
    masterData.setValidFrom(yesterday);
    masterData.setValidTo(dayAfterTomorrow);

    when(orderRequestValidationService.getTimeSpan(BRAND_ID, RANGE))
            .thenReturn(1L);

    var exception = assertThrows(RequestedDeliveryDateValidationException.class,
            () -> buildabilityService.check(null, 0d, 0d, 0d,
                    today, "", masterData, 0d, 0d, brand,
                    null, false, false, ""));
    var expectedErrorMsg = String.format(
            "Requested Deliv. Date should be within %s - %s",
            DD_MM_YYYY_DTF.format(tomorrow),
            DD_MM_YYYY_DTF.format(dayAfterTomorrow)
    );
    assertEquals(expectedErrorMsg, exception.getMessage());
  }

  @Test
  void RequestedDeliveryDateValidationTest_Case4() {
    /*
     *  requested delivery date is before the earliest possible date not falling *
     *  earlier possible data is not within portfolio validity
     * */
    var masterData = masterDataMock();
    var brand = brandMock();

    var today = LocalDate.now();
    var yesterday = LocalDate.now().minusDays(1L);
    var tomorrow = LocalDate.now().plusDays(1L);
    masterData.setValidFrom(yesterday);
    masterData.setValidTo(tomorrow);

    when(orderRequestValidationService.getTimeSpan(BRAND_ID, RANGE))
            .thenReturn(10L);

    var exception = assertThrows(RequestedDeliveryDateValidationException.class,
            () -> buildabilityService.check(null, 0d, 0d, 0d,
                    today, "", masterData, 0d, 0d, brand,
                    null, false, false, ""));
    var expectedErrorMsg = String.format(
            "Requested Deliv. Date should be within %s - %s",
            DD_MM_YYYY_DTF.format(yesterday),
            DD_MM_YYYY_DTF.format(tomorrow)
    );
    assertEquals(expectedErrorMsg, exception.getMessage());
  }

  @Test
  void ColorCodeNotFoundTest() {
    var masterData = masterDataMock();
    List<VehicleConfigurationEquipmentDto> codes = new ArrayList<>();

    var exception = assertThrows(ColourCodeNotFoundValidationException.class,
            () -> buildabilityService.check(codes, 0d, 0d, 0d,
                    null, "", masterData, 0d, 0d, null,
                    null, false, true, ""));
    var expectedErrorMsg = CHECK_FAILURE + REQUEST_MISSING_COLOR_CODE;
    assertEquals(expectedErrorMsg, exception.getMessage());
  }

  @Test
  void CodeValidationFailureTest() {
    var masterData = masterDataMock();
    List<VehicleConfigurationEquipmentDto> codes = new ArrayList<>();
    codes.add(getEquipment("$%", COLOUR_CODE_TYPE));

    var exception = assertThrows(InvalidCodeFormatValidationException.class,
            () -> buildabilityService.check(codes, 0d, 0d, 0d,
                    null, "", masterData, 0d, 0d, null,
                    null, false, true, ""));
    var expectedErrorMsg = CHECK_FAILURE + CODE_VALIDATION_FAILURE_MESSAGE + "$%";
    assertEquals(expectedErrorMsg, exception.getMessage());
  }

  @Test
  void DuplicateCodesTest() {
    var masterData = masterDataMock();
    List<VehicleConfigurationEquipmentDto> codes = new ArrayList<>();
    codes.add(getEquipment("B40R", COLOUR_CODE_TYPE));
    codes.add(getEquipment("B40R", ZERO_CODE_TYPE));

    var exception = assertThrows(DuplicateCodeValidationException.class,
            () -> buildabilityService.check(codes, 0d, 0d, 0d,
                    null, "", masterData, 0d, 0d, null,
                    null, false, true, ""));
    var expectedErrorMsg = CHECK_FAILURE + DUPLICATE_CODES_MESSAGE + "B40R";
    assertEquals(expectedErrorMsg, exception.getMessage());
  }

  @Test
  void MandatoryCodesValidationTest() {
    var masterData = masterDataMock();
    var configuration = masterData.getConfiguration();
    configuration.setOptions(
            List.of(
                    SelectableOptionCodeDto.builder()
                            .code("MD1")
                            .valid(true)
                            .locked(true)
                            .build()
            )
    );
    masterData.setConfiguration(configuration);
    List<VehicleConfigurationEquipmentDto> codes = new ArrayList<>();
    codes.add(getEquipment("B40R", COLOUR_CODE_TYPE));

    var exception = assertThrows(MissingMandatoryCodeValidationException.class,
            () -> buildabilityService.check(codes, 0d, 0d, 0d,
                    null, "", masterData, 0d, 0d, null,
                    null, false, true, ""));
    var expectedErrorMsg = "Missing mandatory codes: [MD1]";
    assertEquals(expectedErrorMsg, exception.getMessage());
  }

  @Test
  void InvalidCodesValidationTest() {
    var masterData = masterDataMock();
    var configuration = masterData.getConfiguration();
    configuration.setOptions(
            List.of(
                    SelectableOptionCodeDto.builder()
                            .code("IV1")
                            .valid(false)
                            .locked(false)
                            .build()
            )
    );
    masterData.setConfiguration(configuration);
    List<VehicleConfigurationEquipmentDto> codes = new ArrayList<>();
    codes.add(getEquipment("B40R", COLOUR_CODE_TYPE));
    codes.add(getEquipment("IV1", ZERO_CODE_TYPE));

    var exception = assertThrows(PresentInvalidCodeValidationException.class,
            () -> buildabilityService.check(codes, 0d, 0d, 0d,
                    null, "", masterData, 0d, 0d, null,
                    null, false, true, ""));
    var expectedErrorMsg = "The action is not possible due to invalid codes: [IV1]";
    assertEquals(expectedErrorMsg, exception.getMessage());
  }

  @Test
  void ConflictCodesExceptionTest() {
    var masterData = masterDataMock();
    var brand = brandMock();
    var configuration = masterData.getConfiguration();
    var yesterday = LocalDate.now().minusDays(1L);
    var tomorrow = LocalDate.now().plusDays(1L);
    var dayAfterTomorrow = LocalDate.now().plusDays(2L);

    configuration.setOptions(
            List.of(
                    SelectableOptionCodeDto.builder()
                            .code("MD1")
                            .valid(true)
                            .locked(true)
                            .build()
            )
    );
    masterData.setConfiguration(configuration);
    masterData.setValidFrom(yesterday);
    masterData.setValidTo(dayAfterTomorrow);
    List<VehicleConfigurationEquipmentDto> codes = new ArrayList<>();
    codes.add(getEquipment("B40R", COLOUR_CODE_TYPE));
    codes.add(getEquipment("MD1", ZERO_CODE_TYPE));

    when(orderRequestValidationService.getTimeSpan(BRAND_ID, RANGE))
            .thenReturn(0L);
    when(ccsService.getVehicleConfig(anyString(), anyString(), anyString()))
        .thenReturn(baseCCSResponseMock());

    var exception = assertThrows(ConflictedCodeValidationException.class,
            () -> buildabilityService.check(codes, 0d, 0d, 0d,
                    tomorrow, "", masterData, 0d, 0d, brand,
                    tomorrow, false, false, ""));
    var expectedErrorMsg = "Check Failure: [-MD1] not compatible with portfolio. Contact KAM.";
    assertEquals(expectedErrorMsg, exception.getMessage());
  }

  @Test
  void HealingInfoExceptionTest() {
    var masterData = masterDataMock();
    var brand = brandMock();
    var configuration = masterData.getConfiguration();
    var yesterday = LocalDate.now().minusDays(1L);
    var tomorrow = LocalDate.now().plusDays(1L);
    var dayAfterTomorrow = LocalDate.now().plusDays(2L);

    configuration.setOptions(new ArrayList<>());
    masterData.setConfiguration(configuration);
    masterData.setValidFrom(yesterday);
    masterData.setValidTo(dayAfterTomorrow);
    List<VehicleConfigurationEquipmentDto> codes = new ArrayList<>();
    codes.add(getEquipment("B40R", COLOUR_CODE_TYPE));

    when(orderRequestValidationService.getTimeSpan(BRAND_ID, RANGE))
            .thenReturn(0L);
    when(ccsService.getVehicleConfig(anyString(), anyString(), anyString()))
            .thenReturn(baseCCSResponseMock());

    var exception = assertThrows(RemovedAddedCodeValidationException.class,
            () -> buildabilityService.check(codes, 0d, 0d, 0d,
                    tomorrow, "", masterData, 0d, 0d, brand,
                    tomorrow, false, false, ""));
    var expectedErrorMsg = "Buildability Check Failure: -MD1";
    assertEquals(expectedErrorMsg, exception.getMessage());
  }

  @Test
  void ComparePricesExceptionTest() {
    var masterData = masterDataMock();
    var brand = brandMock();
    var configuration = masterData.getConfiguration();
    var baseCCSResponse = baseCCSResponseMock();
    var yesterday = LocalDate.now().minusDays(1L);
    var tomorrow = LocalDate.now().plusDays(1L);
    var dayAfterTomorrow = LocalDate.now().plusDays(2L);

    configuration.setOptions(new ArrayList<>());
    masterData.setConfiguration(configuration);
    masterData.setValidFrom(yesterday);
    masterData.setValidTo(dayAfterTomorrow);
    List<VehicleConfigurationEquipmentDto> codes = new ArrayList<>();
    codes.add(getEquipment("B40R", COLOUR_CODE_TYPE));
    baseCCSResponse.setHealingInformation(HealingInformationDto.builder().build());

    when(orderRequestValidationService.getTimeSpan(BRAND_ID, RANGE))
            .thenReturn(0L);
    when(ccsService.getVehicleConfig(anyString(), anyString(), anyString()))
            .thenReturn(baseCCSResponse);

    var exception = assertThrows(PriceInformationValidationException.class,
            () -> buildabilityService.check(codes, 0d, 0d, 0d,
                    tomorrow, "", masterData, 0d, 50d, brand,
                    tomorrow, false, false, ""));
    var expectedErrorMsg = "Price incorrect: Base Price (100,00), Total Price (250,00), Total Price disc (200,00)";
    assertEquals(expectedErrorMsg, exception.getMessage());
  }

  @Test
  void checkTest() {
    var masterData = masterDataMock();
    var brand = brandMock();
    var configuration = masterData.getConfiguration();
    var baseCCSResponse = baseCCSResponseMock();
    var yesterday = LocalDate.now().minusDays(1L);
    var tomorrow = LocalDate.now().plusDays(1L);
    var dayAfterTomorrow = LocalDate.now().plusDays(2L);

    configuration.setOptions(new ArrayList<>());
    masterData.setConfiguration(configuration);
    masterData.setValidFrom(yesterday);
    masterData.setValidTo(dayAfterTomorrow);
    List<VehicleConfigurationEquipmentDto> codes = new ArrayList<>();
    codes.add(getEquipment("B40R", COLOUR_CODE_TYPE));
    baseCCSResponse.setHealingInformation(HealingInformationDto.builder().build());

    when(orderRequestValidationService.getTimeSpan(BRAND_ID, RANGE))
            .thenReturn(0L);
    when(ccsService.getVehicleConfig(anyString(), anyString(), anyString()))
            .thenReturn(baseCCSResponse);

    buildabilityService.check(codes, 250d, 100d, 200d,
                    tomorrow, "", masterData, 0d, 50d, brand,
                    tomorrow, false, false, "");
    var configurationDateCaptor = ArgumentCaptor.forClass(String.class);
    var pricingDateCaptor = ArgumentCaptor.forClass(String.class);
    verify(ccsService, times(1))
            .getVehicleConfig(anyString(), configurationDateCaptor.capture(), pricingDateCaptor.capture());
    assertEquals(tomorrow.toString(), configurationDateCaptor.getValue());
    assertEquals(tomorrow.toString(), pricingDateCaptor.getValue());
  }

  @Test
  void CheckWithCustomerValidationTest_RuntimeException() {
    var buildabilityRequest = BuildabilityRequestDto.builder()
            .vehicleContracts(VehicleContracts.builder()
                    .contractParty(ContractPartyDto.builder()
                            .contractPartyId(null)
                            .build())
                    .build())
            .build();
    assertThrows(RuntimeException.class, () -> buildabilityService.checkWithCustomerValidation(
            CUSTOMER_NUMBER, buildabilityRequest
    ));
  }


  @Test
  void CheckWithCustomerValidationTest_UserUnauthorizedException() {
    var buildabilityRequest = BuildabilityRequestDto.builder()
            .vehicleContracts(VehicleContracts.builder()
                    .contractParty(ContractPartyDto.builder()
                            .contractPartyId("")
                            .build())
                    .build())
            .build();
    var exception = assertThrows(UserUnauthorizedException.class, () -> buildabilityService.checkWithCustomerValidation(
            CUSTOMER_NUMBER, buildabilityRequest
    ));

    assertEquals("Access forbidden", exception.getMessage());
  }

  @Test
  void checkWithCustomerValidationTest_Success() {
    var today = LocalDate.now();
    var buildabilityRequest = BuildabilityRequestDto.builder()
            .portfolioId(ID)
            .vehicleContracts(VehicleContracts.builder()
                    .requestedDeliveryDateFrom(today)
                    .contractParty(ContractPartyDto.builder()
                            .contractPartyId(CUSTOMER_NUMBER)
                            .build())
                    .contractPrice(0d)
                    .build())
            .vehicleConfiguration(VehicleConfiguration.builder()
                    .vehicleConfigurationEquipments(null)
                    .build())
            .build();
    var brand = brandMock();
    var masterData = masterDataMock();
    masterData.setHidden(ACTIVE);
    masterData.setDiscountEquipment(0d);
    masterData.setDiscountBaseVehicle(0d);
    when(countryService.findByCountryCode(DE_MARKET_CODE))
            .thenReturn(new Country());
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER))
            .thenReturn(brand);
    when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(ID, BRAND_ID))
            .thenReturn(masterData);
    when(priceProtectionService.getPricingDate(brand, today, today))
            .thenReturn(today);


    var exception = assertThrows(PortfolioHiddenValidationException.class,
            () -> buildabilityService.checkWithCustomerValidation(
                    CUSTOMER_NUMBER, buildabilityRequest
            ));
    assertEquals(PORTFOLIO_DEACTIVATED, exception.getMessage());

    verify(countryService, times(1))
            .findByCountryCode(DE_MARKET_CODE);
    verify(brandService, times(1))
            .findByCustomerNumber(CUSTOMER_NUMBER);
    verify(masterDataService, times(1))
            .fetchPortfolioByPortfolioIdAndBrandId(ID, BRAND_ID);
    verify(priceProtectionService, times(1))
            .getPricingDate(brand, today, today);
  }

  @Test
  void validateRequestedDeliveryDateTest_RequestedDeliveryDate_BeforeLeadTime() {
    var beforeLeadTime = LocalDate.now();
    when(orderRequestValidationService.getTimeSpan(BRAND_ID, RANGE))
            .thenReturn(5L);

    assertThrows(ChangeRequestedDeliveryDateValidationException.class, () -> buildabilityService.validateRequestedDeliveryDate(
                    BRAND_ID, RANGE, beforeLeadTime
    ));
  }

  @Test
  void validateRequestedDeliveryDateTest_RequestedDeliveryDate_AfterLeadTime() {
    var afterLeadTime = LocalDate.now().plusDays(10L);
    when(orderRequestValidationService.getTimeSpan(BRAND_ID, RANGE))
            .thenReturn(5L);

    assertDoesNotThrow(() -> buildabilityService.validateRequestedDeliveryDate(
            BRAND_ID, RANGE, afterLeadTime
    ));
  }

  private VehicleConfigDto baseCCSResponseMock() {
    return VehicleConfigDto
            .builder()
            .basePrice(BasePriceDto.builder()
                    .netPrice(100d)
                    .build())
            .vehicleComponents(List.of(
                    getSelectableOptionCode(150d)
            ))
            .healingInformation(HealingInformationDto.builder()
                    .removedComponents(List.of(HealingComponentDto.builder()
                                    .code("MD1")
                                    .codeType(ZERO_CODE_TYPE)
                            .build()))
                    .build())
            .build();
  }

  private MasterData masterDataMock() {
    return MasterData.builder()
            .id(ID)
            .configuration(Configuration.builder()
                    .options(new ArrayList<>())
                    .build())
            .active(true)
            .hidden(false)
            .isValid(true)
            .range(RANGE)
            .build();
  }

  private Brand brandMock() {
    return Brand.builder()
            .id(BRAND_ID)
            .active(ACTIVE)
            .targetMarket("")
            .build();
  }

  private SelectableOptionCodeDto getSelectableOptionCode(Double netPrice) {
    return SelectableOptionCodeDto.builder()
            .code("B41R")
            .componentType("PAINTS")
            .selected(true)
            .rebatable(true)
            .priceInformation(PriceInformationDto.builder()
                    .netPrice(netPrice)
                    .build())
            .build();
  }

  private VehicleConfigurationEquipmentDto getEquipment(String code, String codeType) {
    return VehicleConfigurationEquipmentDto.builder()
            .code(code)
            .codeType(codeType)
            .build();
  }
}
