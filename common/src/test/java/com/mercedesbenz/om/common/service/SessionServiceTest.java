package com.mercedesbenz.om.common.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.key.ZonedDateTimeKeyDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.ZonedDateTimeSerializer;
import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.dto.SessionPriceProtectionDto;
import com.mercedesbenz.om.common.dto.bbc.HealingComponentDto;
import com.mercedesbenz.om.common.dto.bbc.HealingInformationDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.*;
import com.mercedesbenz.om.common.dto.request.LineItems;
import com.mercedesbenz.om.common.dto.session.*;
import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import com.mercedesbenz.om.common.enumeration.SessionOrigin;
import com.mercedesbenz.om.common.exception.BuildabilityCheckException;
import com.mercedesbenz.om.common.exception.DuplicateValueException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.BulkOrderDetailsRepository;
import com.mercedesbenz.om.common.repository.SessionRepository;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.impl.SessionServiceImpl;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import lombok.SneakyThrows;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

  @Mock
  private SessionRepository repository;

  @Mock
  private CcsService ccsService;

  @Mock
  private BrandService brandService;

  @Mock
  private CountryService countryService;

  @Mock
  private MasterDataService masterDataService;

  @Mock
  private PriceProtectionService priceProtectionService;

  @Mock
  private ConfigurationService configurationService;

  @Mock
  private DeliveryLocationService deliveryLocationService;

  @Mock
  private BulkOrderDetailsRepository bulkOrderDetailsRepository;

  @Mock
  private UserNotificationService userNotificationService;

  @Mock
  private AuthorityHelper authorityHelper;

  @Mock
  private SessionFactory sessionFactory;

  @Mock
  private OrderRequestValidationService orderRequestValidationService;
  private final ObjectMapper objectMapper = getJsonMapper();
  private final LocalDate today = LocalDate.now();

  private ObjectMapper getJsonMapper() {
    final String ISO_DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ssXXX";
    var format = DateTimeFormatter.ofPattern(ISO_DATE_FORMAT);
    var javaTimeModule = new JavaTimeModule();
    javaTimeModule.addSerializer(ZonedDateTime.class, new ZonedDateTimeSerializer(format));
    javaTimeModule.addKeyDeserializer(ZonedDateTime.class, ZonedDateTimeKeyDeserializer.INSTANCE);
    return new ObjectMapper()
        .registerModule(javaTimeModule)
        .configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false)
        .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
  }

  @Mock
  private ApplicationContextUtil applicationContextUtil;

  private SessionService sessionService;

  private static final long ID = 1L;
  private static final long BRAND_ID = 11_22L;
  private static final long PORTFOLIO_ID = 11_11_11L;
  private static final String toggle = "selected";
  private static final boolean activated = true;
  private static final List<String> codes = new ArrayList<>();
  private static final String RANGE = "VS30";

  @BeforeEach
  void setUp() {
    sessionService = new SessionServiceImpl(ccsService, brandService, countryService,
        masterDataService, priceProtectionService, configurationService, deliveryLocationService,
        orderRequestValidationService, repository, bulkOrderDetailsRepository,
             objectMapper, applicationContextUtil, sessionFactory, authorityHelper,null,null);
  }

  @Test
  void should_retrieveOnlineCode() {
    // given
    Session build = Session.builder()
                           .vehicleId("vehicleId")
                           .build();
    when(repository.findById(anyLong())).thenReturn(Optional.of(build));
    OnlineCode onlineCode = new OnlineCode();
    when(ccsService.getOnlineCode(anyString())).thenReturn(onlineCode);

    // when
    OnlineCode result = sessionService.retrieveOnlineCode(1L);

    // then
    assertEquals(onlineCode, result);
    verify(repository).findById(1L);
    verify(ccsService).getOnlineCode("vehicleId");
    verify(repository).save(build);
  }

  @Test
  void testInit_WithExistingPortfolio() {
    Session sessionMock = sessionMock();

    when(brandService.findById(anyLong())).thenReturn(brandMock());
    when(masterDataService.findById(anyLong())).thenReturn(masterDataMock());
    when(repository.save(any())).thenReturn(sessionMock);
    when(ccsService.getTechnicalConfig(anyString(), anyString(), anyString(), anyString()))
            .thenReturn(TechnicalConfigurationDto.builder().vehicleId("vehicleId").basePrice(PriceInformationDto.builder().price(100d).build())
                    .build());
    when(masterDataService.findById(anyLong())).thenReturn(masterDataMock());
    when(priceProtectionService.getPricingDate(brandMock(), LocalDate.now(), LocalDate.now()))
            .thenReturn(LocalDate.now());
    long sessionId = sessionService.init(BRAND_ID, SessionRequest.builder()
                                                                 .origin(
                                                                     SessionOrigin.MY_SALE_TYPES)
                                                                 .language("de")
                                                                 .requestDeliveryDate(
                                                                     LocalDate.now())
                                                                 .masterDataId(PORTFOLIO_ID)
                                                                 .countryList(
                                                                     List.of(TargetCountry.builder()
                                                                                          .countryName(
                                                                                              "Germany")
                                                                                          .countryCode(
                                                                                              "080")
                                                                                          .build()))
                                                                 .build());

    verify(brandService).findById(anyLong());
    verify(masterDataService).findById(anyLong());
    verify(repository).save(any());
    assertEquals(ID, sessionId);
  }

  @Test
  void testInit_WithoutPortfolio() {
    when(brandService.findById(anyLong())).thenReturn(brandMock());
    when(countryService.findByCountryCode(anyString())).thenReturn(Country.builder()
                                                                          .isoCountryCode("DE")
                                                                          .build());
    when(ccsService.getTechnicalConfig(anyString(), anyString(), anyString(), anyString()))
        .thenReturn(TechnicalConfigurationDto.builder()
                                             .build());
    when(ccsService.getSelectablesConfigLongDescription(any(), any(), any(), any(),
        any())).thenReturn(SelectableConfigurationDto.builder()
                                                     .vehicleComponents(Map.of())
                                                     .componentCategories(Collections.emptyList())
                                                     .build());
    when(ccsService.getBaseVehicleInformation(anyString(), anyString(), anyString(), anyString()))
            .thenReturn(SalesRefConfigurationDto.builder().name("salesRefName").build());
    when(repository.save(any(Session.class))).thenReturn(sessionMock());
    when(priceProtectionService.getPricingDate(brandMock(), LocalDate.now(), LocalDate.now()))
            .thenReturn(LocalDate.now());
    long sessionId = sessionService.init(BRAND_ID, SessionRequest.builder()
                                                                 .language("de")
                                                                 .origin(
                                                                     SessionOrigin.MY_SALE_TYPES)
                                                                 .countryList(List.of(
                                                                     TargetCountry.builder()
                                                                                  .countryCode(
                                                                                      "080")
                                                                                  .countryName(
                                                                                      "Germany")
                                                                                  .build()))
                                                                 .requestDeliveryDate(
                                                                     LocalDate.now())
                                                                 .build());

    verify(brandService).findById(anyLong());
    verify(masterDataService, never()).findById(anyLong());
    verify(repository).save(any());
    assertEquals(ID, sessionId);
  }
  // FIXME change where made but test was not adjusted
  @Disabled
  @Test
  void testRetrieve_WithPortfolioId() {
    Session sessionMock = sessionMock();

    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
    when(masterDataService.findById(anyLong())).thenReturn(masterDataMock());
//    when(ccsService.getBaseVehicleInformation(anyString(), anyString(), anyString(),
//        anyString())).thenReturn(SalesRefConfigurationDto.builder()
//                                                         .build());
    when(ccsService.getTechnicalConfig(anyString(), anyString(), anyString(),
        anyString())).thenReturn(TechnicalConfigurationDto.builder()
                                                          .basePrice(PriceInformationDto.builder()
                                                                                        .netPrice(
                                                                                            0D)
                                                                                        .price(0D)
                                                                                        .currency(
                                                                                            "EUR")
                                                                                        .build())
                                                          .build());
    when(ccsService.getSelectablesConfigLongDescription(anyString(), anyString(), anyString(),
        anyString(), anyString())).thenReturn(SelectableConfigurationDto.builder()
                                                                        .componentCategories(
                                                                            Collections.emptyList())
                                                                        .vehicleComponents(Map.of())
                                                                        .build());
//    when(ccsService.getVehicleConfig(anyString(), anyString(), anyString(), anyString(),
//        anyString())).thenReturn(
      when(ccsService.getVehicleConfig(anyString(), anyString(), anyString())).thenReturn(
        VehicleConfigDto.builder()
                        .healingInformation(HealingInformationDto.builder()
                                                                 .healed(true)
                                                                 .addedComponents(Collections.emptyList())
                                                                 .removedComponents(Collections.emptyList())
                                                                 .build())
                        .vehicleComponents(Collections.emptyList())
                        .build());
    when(applicationContextUtil.isExternalApp()).thenReturn(false);
    when(priceProtectionService.getPricingDate(brandMock(), today, today))
            .thenReturn(today);
    when(priceProtectionService.getPriceProtectionDetails(brandMock(), today, today))
            .thenReturn(SessionPriceProtectionDto.builder()
                    .pricingDate(today.toString())
                    .priceProtectionStart(today.toString())
                    .priceProtectionEnd(today.toString())
                    .build());
    SessionView result = sessionService.retrieve(ID, PORTFOLIO_ID, "en", true);

    verify(repository, times(2)).findById(anyLong());
    verify(masterDataService).findById(anyLong());
//    verify(ccsService).getBaseVehicleInformation(anyString(), anyString(), anyString(),
//        anyString());
    verify(ccsService).getTechnicalConfig(anyString(), anyString(), anyString(), anyString());
    verify(ccsService).getSelectablesConfigLongDescription(anyString(), anyString(), anyString(),
        anyString(), anyString());
    verify(repository).save(any(Session.class));
    assertNotNull(result);
  }

  // FIXME change where made but test was not adjusted
  @Disabled
  @Test
  void testRetrieve_WithoutPortfolioId() {
    Session sessionMock = sessionMock();

    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
//    when(ccsService.getBaseVehicleInformation(anyString(), anyString(), anyString(),
//        anyString())).thenReturn(SalesRefConfigurationDto.builder()
//                                                         .build());
    when(ccsService.getTechnicalConfig(anyString(), anyString(), anyString(),
        anyString())).thenReturn(TechnicalConfigurationDto.builder()
                                                          .basePrice(PriceInformationDto.builder()
                                                                                        .netPrice(
                                                                                            0D)
                                                                                        .price(0D)
                                                                                        .currency(
                                                                                            "EUR")
                                                                                        .build())
                                                          .build());

    when(ccsService.getSelectablesConfigLongDescription(anyString(), anyString(), anyString(),
        anyString(), anyString())).thenReturn(SelectableConfigurationDto.builder()
                                                                        .componentCategories(
                                                                            Collections.emptyList())
                                                                        .vehicleComponents(Map.of())
                                                                        .build());
   // when(ccsService.getVehicleConfig(anyString(), anyString(), anyString(), anyString(),
    		when(ccsService.getVehicleConfig(anyString(), anyString(),
            anyString())).thenReturn(
            VehicleConfigDto.builder()
                    .healingInformation(HealingInformationDto.builder()
                            .healed(true)
                            .addedComponents(Collections.emptyList())
                            .removedComponents(Collections.emptyList())
                            .build())
                    .vehicleComponents(Collections.emptyList())
                    .build());

    when(applicationContextUtil.isExternalApp()).thenReturn(false);
    when(priceProtectionService.getPricingDate(brandMock(), today, today))
            .thenReturn(today);
    when(priceProtectionService.getPriceProtectionDetails(brandMock(), today, today))
            .thenReturn(SessionPriceProtectionDto.builder()
                    .pricingDate(today.toString())
                    .priceProtectionStart(today.toString())
                    .priceProtectionEnd(today.toString())
                    .build());

    SessionView result = sessionService.retrieve(ID, null, "en", true);

    verify(repository, times(2)).findById(anyLong());
    verify(masterDataService, never()).findById(anyLong());
//    verify(ccsService).getBaseVehicleInformation(anyString(), anyString(), anyString(),
//        anyString());
    verify(ccsService).getTechnicalConfig(anyString(), anyString(), anyString(), anyString());
    verify(ccsService).getSelectablesConfigLongDescription(anyString(), anyString(), anyString(),
        anyString(), anyString());
    verify(repository).save(any(Session.class));
    assertNotNull(result);
  }

  @Test
  void testAlternatives() {
    Session sessionMock = sessionMock();
    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
    when(priceProtectionService.getPricingDate(any(), any(), any()))
            .thenReturn(LocalDate.now());
    when(ccsService.getAlternatives(anyString(), anyString(), anyString(), anyString(), anyString(),
        anyString()))
        .thenReturn(Collections.emptyList());

    SessionAlternatives result = sessionService.alternatives(ID, SessionChangeOptions.builder()
                                                                                     .options(
                                                                                         List.of(
                                                                                             SessionChangeOption.builder()
                                                                                                                .type(
                                                                                                                    SessionOptionType.ADDED)
                                                                                                                .changedComponent(
                                                                                                                    SessionComponent.builder()
                                                                                                                                    .code(
                                                                                                                                        "AB")
                                                                                                                                    .codeType(
                                                                                                                                        "D")
                                                                                                                                    .build())
                                                                                                                .build()))
                                                                                     .build());

    verify(repository).findById(anyLong());
    verify(ccsService).getAlternatives(anyString(), anyString(), anyString(), anyString(),
        anyString(), anyString());
    assertNotNull(result);
  }

  @Test
  void testAlternatives_WithConflicts() {
    Session sessionMock = sessionMock();
    sessionMock.setOptions(List.of(
        SelectableOptionCodeDto.builder()
                               .code("MANDATORY")
                               .codeType("CODE")
                               .selected(true)
                               .componentType("")
                               .locked(true)
                               .valid(true)
                               .hidden(false)
                               .build(),
        SelectableOptionCodeDto.builder()
                               .code("INVALID")
                               .codeType("CODE")
                               .componentType("")
                               .selected(false)
                               .locked(false)
                               .valid(false)
                               .hidden(false)
                               .build()
    ));

    SelectableOptionCodeDto addedCode = SelectableOptionCodeDto.builder()
                                                               .code("INVALID")
                                                               .codeType("CODE")
                                                               .valid(true)
                                                               .build();

    SelectableOptionCodeDto removedCode = SelectableOptionCodeDto.builder()
                                                                 .code("MANDATORY")
                                                                 .codeType("CODE")
                                                                 .valid(true)
                                                                 .build();

    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
    when(priceProtectionService.getPricingDate(any(), any(), any()))
            .thenReturn(LocalDate.now());
    when(ccsService.getAlternatives(anyString(), anyString(), anyString(), anyString(), anyString(),
        anyString()))
        .thenReturn(List.of(SessionAlternative.builder()
                                              .addedComponents(Collections.singletonList(addedCode))
                                              .removedComponents(Collections.singletonList(removedCode))
                                              .build()));

    assertThrows(BuildabilityCheckException.class,
        () -> sessionService.alternatives(ID, SessionChangeOptions.builder()
                                                                  .options(List.of(
                                                                      SessionChangeOption.builder()
                                                                                         .type(
                                                                                             SessionOptionType.ADDED)
                                                                                         .changedComponent(
                                                                                             SessionComponent.builder()
                                                                                                             .codeType(
                                                                                                                 "CODE")
                                                                                                             .code(
                                                                                                                 "INVALID")
                                                                                                             .build())
                                                                                         .build()
                                                                  ))
                                                                  .build()));

    verify(repository).findById(anyLong());
    verify(ccsService).getAlternatives(anyString(), anyString(), anyString(), anyString(),
        anyString(), anyString());
  }

  @Test
  void testBuildabilityCheck() {
    Session sessionMock = sessionMock();

    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
    //when(ccsService.getVehicleConfig(anyString(), anyString(), anyString(), anyString(),
    when(ccsService.getVehicleConfig(anyString(), anyString(),
        anyString())).thenReturn(
        VehicleConfigDto.builder()
                        .healingInformation(HealingInformationDto.builder()
                                                                 .healed(true)
                                                                 .addedComponents(
                                                                     Collections.emptyList())
                                                                 .removedComponents(
                                                                     Collections.emptyList())
                                                                 .build())
                        .vehicleComponents(Collections.emptyList())
                        .build());
    when(priceProtectionService.getPricingDate(brandMock(), today, today))
            .thenReturn(today);

    SessionAlternatives result = sessionService.buildabilityCheck(ID, LocalDate.now());

    verify(repository).findById(anyLong());
//    verify(ccsService).getVehicleConfig(any(), anyString(), anyString(), anyString(), anyString());
    verify(ccsService).getVehicleConfig(any(), anyString(), anyString());
    assertNotNull(result);
  }

  @Test
  void testBuildabilityCheck_WithHealingInfo() {
    Session sessionMock = sessionMock();

    HealingComponentDto healingComponent = new HealingComponentDto();
    healingComponent.setCode("HEALING_CODE");

    HealingInformationDto healingInfo = new HealingInformationDto();
    healingInfo.setAddedComponents(List.of(healingComponent));
    healingInfo.setRemovedComponents(Collections.emptyList());

    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
   // when(ccsService.getVehicleConfig(any(), anyString(), anyString(), anyString(), anyString()))
    when(ccsService.getVehicleConfig(any(), anyString(), anyString()))
        .thenReturn(VehicleConfigDto.builder()
                                    .healingInformation(HealingInformationDto.builder()
                                                                             .healed(true)
                                                                             .addedComponents(
                                                                                 Collections.emptyList())
                                                                             .removedComponents(
                                                                                 Collections.emptyList())
                                                                             .build())
                                    .vehicleComponents(Collections.emptyList())
                                    .build());
    when(priceProtectionService.getPricingDate(brandMock(), today, today))
            .thenReturn(today);

    SessionAlternatives result = sessionService.buildabilityCheck(ID, LocalDate.now());

    verify(repository).findById(anyLong());
    //verify(ccsService).getVehicleConfig(any(), anyString(), anyString(), anyString(), anyString());
    verify(ccsService).getVehicleConfig(any(), anyString(), anyString());
    assertNotNull(result);
  }

  @Test
  void findById_existingSession_shouldReturnSession() {
    Session sessionMock = sessionMock();
    when(repository.findById(anyLong()))
        .thenReturn(Optional.of(sessionMock));

    Session found = sessionService.findById(ID);

    assertNotNull(found);
    assertEquals(sessionMock.getId(), found.getId());
  }

  @Test
  void findById_nonExistingSession_shouldThrowException() {
    when(repository.findById(anyLong())).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> sessionService.findById(1L));
  }

  @Test
  void updateWeight_validInput_shouldUpdateAndReturnSessionId() {
    WeightDto weightDto = new WeightDto(100.0d, "kg");
    Session sessionMock = sessionMock();

    when(repository.findById(ID)).thenReturn(Optional.of(sessionMock));
    when(repository.save(any())).thenReturn(sessionMock);

    long updatedId = sessionService.updateWeight(ID, weightDto);

    assertEquals(sessionMock.getId(), updatedId);
    assertEquals(weightDto.getAmount(), sessionMock.getDeltaWeight()
                                                   .getAmount());
  }

  @Test
  void updateConfigurationId_validInput_shouldUpdateAndReturnSessionId() {
    SessionAlternative alternative = new SessionAlternative();
    alternative.setAddedComponents(new ArrayList<>());
    alternative.setRemovedComponents(new ArrayList<>());

    Session sessionMock = sessionMock();

    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
    when(repository.save(any(Session.class))).thenReturn(sessionMock);

    long updatedId = sessionService.updateConfigurationId(ID, alternative);

    assertEquals(sessionMock.getId(), updatedId);
  }

  @Test
  void updateConfigurationId_validInput_withPortfolio_shouldUpdateAndReturnSessionId() {
    SessionAlternative alternative = new SessionAlternative();
    alternative.setAddedComponents(List.of(SelectableOptionCodeDto.builder().code("XYZ").build()));
    alternative.setRemovedComponents(new ArrayList<>());

    Session sessionMock = sessionMock();
    sessionMock.setMasterData(masterDataMock());

    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
    when(ccsService.getTechnicalConfig(anyString(), anyString(), anyString(), anyString()))
        .thenReturn(TechnicalConfigurationDto.builder()
                                             .configurationId("CODE")
                                             .build());
    when(ccsService.getSelectablesConfigLongDescription(any(), any(), any(), any(),
        any())).thenReturn(SelectableConfigurationDto.builder()
                                                     .vehicleComponents(Map.of())
                                                     .componentCategories(Collections.emptyList())
                                                     .build());
    when(repository.save(any(Session.class))).thenReturn(sessionMock);
    when(priceProtectionService.getPricingDate(brandMock(), today, today))
            .thenReturn(today);
    long updatedId = sessionService.updateConfigurationId(ID, alternative);

    assertEquals(sessionMock.getId(), updatedId);
    verify(ccsService, times(1)).getTechnicalConfig(anyString(), anyString(), anyString(),
        anyString());
    verify(ccsService, times(1)).getSelectablesConfigLongDescription(anyString(), anyString(),
        anyString(), anyString(), anyString());
  }

  @Test
  void option_validInput_shouldUpdateAndReturnSessionId() {
    SelectableOptionCodeDto option = new SelectableOptionCodeDto();
    option.setCode("TestCode");

    Session sessionMock = sessionMock();

    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
    when(repository.save(any(Session.class))).thenReturn(sessionMock);

    long updatedId = sessionService.option(ID, option);

    assertEquals(sessionMock.getId(), updatedId);
  }

  @Test
  void updatePossibleConfiguratorOptions_validInput_shouldUpdateAndReturnSessionId() {
    List<String> codes = Arrays.asList("Code1", "Code2");
    SelectableOptionCodeDto option1 = new SelectableOptionCodeDto();
    option1.setCode("Code1");
    SelectableOptionCodeDto option2 = new SelectableOptionCodeDto();
    option2.setCode("Code2");

    Session sessionMock = sessionMock();

    sessionMock.setOptions(Arrays.asList(option1, option2));

    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
    when(repository.save(any())).thenReturn(sessionMock);

    long updatedId = sessionService.updatePossibleConfiguratorOptions(ID, "locked", true, codes);

    assertEquals(sessionMock.getId(), updatedId);
    assertTrue(sessionMock.getOptions()
                          .stream()
                          .allMatch(opt -> codes.contains(opt.getCode()) == opt.getLocked()));
  }

  @Test
  @SneakyThrows
  void patch_validInput_shouldUpdateAndReturnSessionId() {
    Session sessionMock = sessionMock();
    String jsonPatch = "[{\"op\":\"replace\",\"path\":\"/nst\",\"value\":\"1O1\"}]";

    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
    when(repository.save(any(Session.class))).thenReturn(sessionMock);

    long updatedId = sessionService.patch(ID, jsonPatch);

    assertEquals(sessionMock.getId(), updatedId);
  }

  @Test
  void createPortfolio_validInput_shouldReturnPortfolio() {
    PortfolioCreateOrEditRequest request = PortfolioCreateOrEditRequest.builder()
                                                                       .portfolioModelName(
                                                                           "TestModel")
                                                                       .validFrom(LocalDate.now())
                                                                       .validTo(LocalDate.now()
                                                                                         .plusYears(
                                                                                             1))
                                                                       .baseVehicleDiscount(0D)
                                                                       .specialEquipmentDiscount(0D)
                                                                       .build();

    Session sessionMock = sessionMock();

    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
    when(ccsService.getSalesRefConfiguration(anyString(), anyString(), anyString(),
        any())).thenReturn(SalesRefConfigurationDto.builder()
                                                   .productStructure(ProductStructureDto.builder()
                                                                                        .name(
                                                                                            "name")
                                                                                        .id("id")
                                                                                        .build())
                                                   .vehicleClass(VehicleClassDto.builder()
                                                                                .className("class")
                                                                                .classId("classId")
                                                                                .build())
                                                   .vehicleBody(VehicleBodyDto.builder()
                                                                              .bodyId("bodyId")
                                                                              .bodyName("bodyName")
                                                                              .build())
                                                   .build());
    when(
        masterDataService.getCountByPortfolioModelNameAndValidity(anyString(), any(LocalDate.class),
            any(LocalDate.class),
            anyLong(), anyBoolean())).thenReturn(0L);
    when(masterDataService.getCountByPortfolioModelNameAndValidityPeriod(anyString(),
        any(LocalDate.class), any(LocalDate.class),
        anyLong(), anyBoolean())).thenReturn(0L);
    when(masterDataService.findById(PORTFOLIO_ID)).thenReturn(masterDataMock());
    when(orderRequestValidationService.findByRangeAndBrandIdAndActive(anyString(), anyLong(),
        anyBoolean()))
        .thenReturn(Optional.of(orderRequestValidationMock()));

    assertDoesNotThrow(() -> sessionService.createPortfolio(ID, PORTFOLIO_ID, request));
  }

  @Test
  void createTemplate_validInput_shouldReturnMasterData() {
    Session sessionMock = sessionMock();

    MasterData masterData = masterDataMock();

    when(repository.findById(ID)).thenReturn(Optional.of(sessionMock));
    when(masterDataService.findById(anyLong())).thenReturn(masterData);
//    when(ccsService.getVehicleConfig(anyString(), anyString(), anyString(), anyString(),
//            anyString())
    when(ccsService.getVehicleConfig(anyString(), anyString(), anyString()))
    		.thenReturn(VehicleConfigDto.builder()
                                        .build());
    when(priceProtectionService.getPricingDate(brandMock(), today, today))
            .thenReturn(today);
    assertDoesNotThrow(() -> sessionService.createTemplate(PORTFOLIO_ID, ID, "Template1"));
  }

  @Test
  void savePortfolio_validInput_shouldReturnPortfolio() {
    Session sessionMock = sessionMock();
    when(countryService.findByCountryCode(anyString())).thenReturn(Country.builder().countryCode("543").id(1l)
            .isoCountryCode("DE")
            .build());
    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
    when(masterDataService.findById(anyLong())).thenReturn(masterDataMock());
    when(ccsService.getSalesRefConfiguration(anyString(), anyString(), anyString(),
        any())).thenReturn(SalesRefConfigurationDto.builder()
                                                   .productStructure(ProductStructureDto.builder()
                                                                                        .name(
                                                                                            "name")
                                                                                        .id("id")
                                                                                        .build())
                                                   .vehicleClass(VehicleClassDto.builder()
                                                                                .className("class")
                                                                                .classId("classId")
                                                                                .build())
                                                   .vehicleBody(VehicleBodyDto.builder()
                                                                              .bodyId("bodyId")
                                                                              .bodyName("bodyName")
                                                                              .build())
                                                   .build());
    when(countryService.findByCountryCode("DE")).thenReturn(sessionMock.getCountry());
    when(configurationService.save(any())).thenReturn(new Configuration());

    assertDoesNotThrow(() -> sessionService.savePortfolio(ID, PORTFOLIO_ID, lineItemsMock()));
  }

  @Test
  void createPortfolio_duplicatePortfolioModelNameAndValidity_shouldThrowException() {
    PortfolioCreateOrEditRequest request = new PortfolioCreateOrEditRequest();
    request.setPortfolioModelName("TestModel");
    request.setValidFrom(LocalDate.now());
    request.setValidTo(LocalDate.now()
                                .plusYears(1));

    Session sessionMock = sessionMock();

    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
    when(
        masterDataService.getCountByPortfolioModelNameAndValidity(anyString(), any(LocalDate.class),
            any(LocalDate.class),
            anyLong(), anyBoolean())).thenReturn(1L);

    DuplicateValueException exception = assertThrows(DuplicateValueException.class,
        () -> sessionService.createPortfolio(ID, PORTFOLIO_ID, request));
    assertEquals("Portfolio Model Name and Validity Period are not unique.",
        exception.getMessage());
  }

  @Test
  void createPortfolio_overlappingValidityPeriod_shouldThrowException() {
    PortfolioCreateOrEditRequest request = new PortfolioCreateOrEditRequest();
    request.setPortfolioModelName("TestModel");
    request.setValidFrom(LocalDate.now());
    request.setValidTo(LocalDate.now()
                                .plusYears(1));

    Session sessionMock = sessionMock();

    when(repository.findById(ID)).thenReturn(Optional.of(sessionMock));
    when(
        masterDataService.getCountByPortfolioModelNameAndValidity(anyString(), any(LocalDate.class),
            any(LocalDate.class),
            anyLong(), anyBoolean())).thenReturn(0L);
    when(masterDataService.getCountByPortfolioModelNameAndValidityPeriod(anyString(),
        any(LocalDate.class),
        any(LocalDate.class),
        anyLong(), anyBoolean())).thenReturn(1L);

    DuplicateValueException exception = assertThrows(DuplicateValueException.class,
        () -> sessionService.createPortfolio(ID, PORTFOLIO_ID, request));
    assertEquals("Validity period for same Portfolio Model Name is overlapping.",
        exception.getMessage());
  }

  @Test
  void savePortfolio_withNullConfiguration_shouldThrowException() {
    when(repository.findById(anyLong())).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class,
        () -> sessionService.savePortfolio(ID, PORTFOLIO_ID, lineItemsMock()));
  }

  @Test
  void updatePossibleConfiguratorOptionsTest() {
    when(repository.findById(ID))
        .thenReturn(Optional.of(sessionMock()));
    var response = sessionService.updatePossibleConfiguratorOptions(ID, toggle, activated, codes);
    verify(repository, times(1)).save(sessionMock());
    assertEquals(ID, response);
  }

  Session sessionMock() {
    return Session.builder()
                  .id(ID)
                  .options(
                      List.of(
                          SelectableOptionCodeDto.builder()
                                                 .code("AB")
                                                 .codeType("0")

                                                 .componentType("PAINTS")
                                                 .id("1")
                                                 .selected(true)
                                                 .priceInformation(PriceInformationDto.builder()
                                                                                      .price(0D)
                                                                                      .netPrice(0D)
                                                                                      .currency(
                                                                                          "EUR")
                                                                                      .build())
                                                 .locked(false)
                                                 .valid(true)
                                                 .hidden(false)
                                                 .rebatable(true)
                                                 .build()
                      )
                  )
                  .dataLanguage("de")
                  .baumuster("90763513")
                  .nst("O5A")
                  .configurationDate(LocalDate.now())
                  .country(Country.builder()
                                  .isoCountryCode("DE")
                                  .active(true)
                                  .build())
                  .brand(brandMock())
                  .deltaWeight(WeightDto.builder()
                                        .amount(100.0D)
                                        .unit("kg")
                                        .build())
                  .baseVehiclePrice(50000.0)
                  .targetCountry(List.of(
                    TargetCountry.builder()
                            .countryCode(
                                    "080")
                            .countryName(
                                    "Germany")
                            .build()))
                  .requestDeliveryDate(LocalDate.now())
                  .configurationDate(LocalDate.now())
                  .active(true)
                  .origin(1)
                  .range(RANGE)
                  .targetCountry(List.of(TargetCountry.builder()
                                  .countryCode("DE")
                          .build()))
                  .netVehiclePrice(50000.0)
                  .basePrice(PriceInformationDto.builder().netPrice(100d).build())
                  .build();
  }

  private MasterData masterDataMock() {
    return MasterData.builder()
                     .discountBaseVehicle(0.0D)
                     .discountEquipment(0.0D)
                     .fixedPrice(BigDecimal.ZERO)
                     .configuration(Configuration.builder()
                                                 .vehicleBody("body")
                                                 .vehicleModelName("name")
                                                 .productStructure("structure")
                                                 .build())
                     .pricingDate(LocalDate.now())
                     .brand(brandMock())
                     .range(RANGE)
                     .build();
  }

  private OrderRequestValidation orderRequestValidationMock() {
    return OrderRequestValidation.builder()
                                 .active(true)
                                 .buildabilityCheckLeadTime(1L)
                                 .requestedDeliveryLeadTime(1L)
                                 .brand(brandMock())
                                 .range(RANGE)
                                 .build();
  }
  @Test
  void setOptionsSelected_InternalView_AddComponents() {
    var externalApp = false;
    var selected = true;
    var session = Session.builder().options(optionCodeMock()).build();
    var addedComponents = new ArrayList<>(List.of(SelectableOptionCodeDto.builder().code("C").build(), SelectableOptionCodeDto.builder().code("D").build()));

    session.setOptionsSelected(selected, addedComponents, null, externalApp);

    assertEquals(true, session.getOptions().get(2).getSelected());
    assertEquals(true, session.getOptions().get(3).getSelected());
    assertEquals(true, session.getOptions().get(2).getLocked());
    assertEquals(false, session.getOptions().get(3).getLocked());
  }

  @Test
  void setOptionsSelected_ExternalView_AddComponents() {
    var externalApp = true;
    var selected = true;
    var session = Session.builder().options(optionCodeMock()).build();
    var addedComponents = new ArrayList<>(List.of(SelectableOptionCodeDto.builder().code("C").build(), SelectableOptionCodeDto.builder().code("D").build()));

    session.setOptionsSelected(selected, addedComponents, null, externalApp);

    assertEquals(true, session.getOptions().get(2).getSelected());
    assertEquals(true, session.getOptions().get(3).getSelected());
    assertEquals(true, session.getOptions().get(2).getLocked());
    assertEquals(false, session.getOptions().get(3).getLocked());
  }

  @Test
  void setOptionsSelected_InternalView_RemoveComponents() {
    var externalApp = false;
    var selected = false;
    var session = Session.builder().options(optionCodeMock()).build();
    var addedComponents = new ArrayList<>(List.of(SelectableOptionCodeDto.builder().code("A").build(), SelectableOptionCodeDto.builder().code("B").build()));

    session.setOptionsSelected(selected, addedComponents, null, externalApp);

    assertEquals(false, session.getOptions().get(0).getSelected());
    assertEquals(false, session.getOptions().get(1).getSelected());
    assertEquals(false, session.getOptions().get(0).getLocked());
    assertEquals(false, session.getOptions().get(1).getLocked());
  }

  @Test
  void setOptionsSelected_ExternalView_RemoveComponents() {
    var externalApp = true;
    var selected = false;
    var session = Session.builder().options(optionCodeMock()).build();
    var addedComponents = new ArrayList<>(List.of(SelectableOptionCodeDto.builder().code("A").build(), SelectableOptionCodeDto.builder().code("B").build()));

    session.setOptionsSelected(selected, addedComponents, null, externalApp);

    assertEquals(false, session.getOptions().get(0).getSelected());
    assertEquals(false, session.getOptions().get(1).getSelected());
    assertEquals(true, session.getOptions().get(0).getLocked());
    assertEquals(false, session.getOptions().get(1).getLocked());
  }

  @Test
  void retrieveSession_whenValidId() {
    Session sessionMock = sessionMock();

    when(repository.findById(anyLong())).thenReturn(Optional.of(sessionMock));
    when(masterDataService.findById(anyLong())).thenReturn(masterDataMock());
    when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());
    when(priceProtectionService.getPriceProtectionDetails(any(), any(), any())).thenReturn(priceProtectionMock());
    when(ccsService.getSelectablesConfigLongDescription(any(), any(), any(), any(),
            any())).thenReturn(SelectableConfigurationDto.builder()
            .vehicleComponents(Map.of())
            .componentCategories(Collections.emptyList())
            .build());
    when(ccsService.getVehicleConfig(anyString(), anyString(),
            anyString())).thenReturn(
            VehicleConfigDto.builder()
                    .healingInformation(HealingInformationDto.builder()
                            .healed(true)
                            .addedComponents(Collections.emptyList())
                            .removedComponents(Collections.emptyList())
                            .build())
                    .vehicleComponents(Collections.emptyList())
                    .build());
    when(ccsService.getVehicleConfig(anyString(), anyString(),
            anyString())).thenReturn(
            VehicleConfigDto.builder()
                    .healingInformation(HealingInformationDto.builder()
                            .healed(true)
                            .addedComponents(Collections.emptyList())
                            .removedComponents(Collections.emptyList())
                            .build())
                    .vehicleComponents(Collections.emptyList())
                    .build());
    when(ccsService.getOptionsWithSecondLevelAttr(any())).thenReturn(optionCodeMock());
    var result = sessionService.retrieve(1, 100L, "en", true);
    assertEquals("100,00", result.getBaseVehiclePrice());

  }

  private SessionPriceProtectionDto priceProtectionMock() {
    return SessionPriceProtectionDto.builder()
            .priceProtectionStart(LocalDate.of(2000,1,1).toString())
            .priceProtectionEnd(LocalDate.of(2024,12,30).toString())
            .pricingDate(LocalDate.now().toString()).build();
  }

  ArrayList<SelectableOptionCodeDto> optionCodeMock(){
    var mock = new ArrayList<SelectableOptionCodeDto>();
    mock.add(SelectableOptionCodeDto.builder().code("A").selected(true).locked(true).valid(true).hidden(false)
            .priceInformation(PriceInformationDto.builder().netPrice(100d).build()).build());
    mock.add(SelectableOptionCodeDto.builder().code("B").selected(true).locked(false).valid(true).hidden(false)
            .priceInformation(PriceInformationDto.builder().netPrice(100d).build()).build());
    mock.add(SelectableOptionCodeDto.builder().code("C").selected(false).locked(true).valid(true).hidden(false)
            .priceInformation(PriceInformationDto.builder().netPrice(100d).build()).build());
    mock.add(SelectableOptionCodeDto.builder().code("D").selected(false).locked(false).valid(true).hidden(false)
            .priceInformation(PriceInformationDto.builder().netPrice(100d).build()).build());
    return mock;
  }

  private static Brand brandMock() {
    return Brand.builder()
                .id(BRAND_ID)
                .name("Knaus")
                .targetMarket("de_DE-OR")
                .active(true)
                .build();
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
