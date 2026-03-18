package com.mercedesbenz.om.common.service;


import static com.mercedesbenz.om.common.util.OmConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.Executors;

import com.mercedesbenz.om.common.config.MemoryMonitorLogger;
import com.mercedesbenz.om.common.dto.*;
import com.mercedesbenz.om.common.dto.ccsconfiguration.*;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.enumeration.BrandName;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.exception.*;
import com.mercedesbenz.om.common.repository.projection.YearProjection;
import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.dto.bbc.BasePriceDto;
import com.mercedesbenz.om.common.dto.bbc.HealingComponentDto;
import com.mercedesbenz.om.common.dto.bbc.HealingInformationDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.notification.BrandDto;
import com.mercedesbenz.om.common.dto.notification.masterdata.MasterDataDto;
import com.mercedesbenz.om.common.dto.session.PortfolioCreateOrEditRequest;
import com.mercedesbenz.om.common.export.service.csv.CsvExportService;
import com.mercedesbenz.om.common.export.service.excel.ExcelExportService;
import com.mercedesbenz.om.common.notification.service.NotificationService;
import com.mercedesbenz.om.common.property.BwfpsProperty;
import com.mercedesbenz.om.common.property.OptionalCodesProperty;
import com.mercedesbenz.om.common.repository.BrandRepository;
import com.mercedesbenz.om.common.repository.ContactRepository;
import com.mercedesbenz.om.common.repository.ExportHeaderMappingRepository;
import com.mercedesbenz.om.common.repository.FrameContractRepository;
import com.mercedesbenz.om.common.repository.MasterDataRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.repository.SessionRepository;
import com.mercedesbenz.om.common.repository.TechDataRepository;
import com.mercedesbenz.om.common.service.impl.MasterDataServiceImpl;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.util.OmConstants;

import lombok.SneakyThrows;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class MasterDataServiceTest {

  private static final long ID = 1111_1111L;
  private static final Double DISCOUNT_BASE_VEHICLE = 100.0d;
  private static final Double DISCOUNT_EQUIPMENT = 101.0d;
  private static final Boolean AVAILABLE_TO_ORDER = Boolean.TRUE;
  private static final long BRAND_ID = 2222_1111L;
  private static final String NST = "B06";
  private static final String BAUMUSTER = "19476262";
  private static final String COMMENT = "New comment";
  private ObjectMapper mapper;

  @Mock
  private BrandService brandService;
  @Mock
  private MasterDataRepository repository;
  @Mock
  private CcsService ccsService;
  @Mock
  private ApplicationContextUtil applicationContextUtil;
  @Mock
  private CsvExportService csvExportService;
  @Mock
  private FrameContractRepository frameContractRepository;
  @Mock
  private ContactRepository contactRepository;
  @Mock
  private NotificationService notificationService;
  @Mock
  private TechDataRepository techDataRepository;
  @Mock
  private BwfpsProperty bwfpsProperty;
  @Mock
  private OptionalCodeService optionalCodeService;
  @Mock
  private ZwangsVerbindungService zwangsVerbindungService;
  @Mock
  private BrandRepository brandRepository;
  @Mock
  private MasterDataService masterDataService;
  @Mock
  private OptionalCodesProperty optionalCodesProperty;
  @Mock
  private OrderRequestValidationService orderRequestValidationService;
  @Mock
  private SteeringCodeService steeringCodeService;
  @Mock
  private ExcelExportService excelExportService;
  @Mock
  private CountryService countryService;
  @Mock
  private ExportHeaderMappingRepository exportHeaderMappingRepository;
  @Mock
  private UserNotificationService userNotificationService;
  @Mock
  private PriceProtectionService priceProtectionService;
  @Mock
  private OrderRepository orderRepository;
  @Mock
  private OrderAmendmentSettingsService orderAmendmentSettingsService;
  @Mock
  private SessionRepository sessionRepository;
  @Mock
  private SessionFactory sessionFactory;
  @Mock
  private MemoryMonitorLogger memoryMonitorLogger;
  @Mock
  private StatelessSession statelessSession;

  @BeforeEach
  void setup() {
    mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
    masterDataService = new MasterDataServiceImpl(
            brandService, repository, ccsService, mapper, csvExportService,
            frameContractRepository, contactRepository, notificationService,
            techDataRepository, bwfpsProperty, optionalCodeService,
            applicationContextUtil, zwangsVerbindungService, Executors.newFixedThreadPool(5),
            optionalCodesProperty, brandRepository,sessionRepository, orderRequestValidationService,
            steeringCodeService, excelExportService, countryService,
            exportHeaderMappingRepository, userNotificationService, priceProtectionService,
            orderRepository, orderAmendmentSettingsService,sessionFactory,memoryMonitorLogger
    );
  }

  @Test
  void searchTest_Case1() {
    var masterData = masterDataMock();
    when(repository.findAllByBrandIdAndTypeAndActive(BRAND_ID, MasterDataType.SALES_TYPES, ACTIVE))
            .thenReturn(List.of(masterData));
    var response = masterDataService.search(BRAND_ID, MasterDataType.SALES_TYPES, DEFAULT_LANGUAGE, ACTIVE, null);
    assertEquals(1, response.getTotalElements());
    assertEquals(masterData.getBaumuster(), response.get().toList().get(0).getBaumuster());
  }

  @Test
  void searchTest_Case2() {
    var masterData = masterDataMock();
    var pageableRequest = mock(PageableRequest.class);
    var page = new PageImpl<>(List.of(masterData));
    when(repository.findAllByBrandIdAndTypeAndActiveAndQuery(BRAND_ID, MasterDataType.SALES_TYPES, ACTIVE, pageableRequest))
            .thenReturn(page);
    var response = masterDataService.search(BRAND_ID, MasterDataType.SALES_TYPES, DEFAULT_LANGUAGE, ACTIVE, pageableRequest);
    assertEquals(1, response.getTotalElements());
    assertEquals(masterData.getBaumuster(), response.get().toList().get(0).getBaumuster());
  }

  @Test
  void exportTest_CSV() {
    var masterData = masterDataMock();
    var brand = getActiveBrandBrand();
    var ids = List.of(1L, 2L);
    var headers = List.of("header1", "header2");
    var exportHeaderMapping = mock(ExportHeaderMapping.class);
    var expected = new byte[]{1,2,3};
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<String>> captor = ArgumentCaptor.forClass(List.class);

    when(repository.findAllByIdInAndBrandIdAndTypeAndActive(ids, BRAND_ID, MasterDataType.SALES_TYPES, ACTIVE))
            .thenReturn(List.of(masterData));
    when(brandService.findById(BRAND_ID)).thenReturn(brand);
    when(exportHeaderMappingRepository.findByExportType(OmConstants.MDD_INTERNAL_DATA_EXPORT))
            .thenReturn(exportHeaderMapping);
    when(exportHeaderMapping.getHeaderList())
            .thenReturn(headers);
    when(csvExportService.export(anyList(), anyList()))
            .thenReturn(expected);
    var response = masterDataService.export(BRAND_ID, MasterDataType.SALES_TYPES, DEFAULT_LANGUAGE, ACTIVE, ids, FileType.CSV, BrandName.BWFPS.getName());
    assertEquals(3, response.length);

    verify(csvExportService, times(1))
            .export(captor.capture(), anyList());
    assertEquals(2, captor.getValue().size());
  }

  @Test
  void exportTest_XLSX() {
    var masterData = masterDataMock();
    var brand = getActiveBrandBrand();
    var ids = List.of(1L, 2L);
    var headers = List.of("header1", "header2");
    var exportHeaderMapping = mock(ExportHeaderMapping.class);
    var expected = new byte[]{1,2,3};
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<String>> captor = ArgumentCaptor.forClass(List.class);

    when(repository.findAllByIdInAndBrandIdAndTypeAndActive(ids, BRAND_ID, MasterDataType.SALES_TYPES, ACTIVE))
            .thenReturn(List.of(masterData));
    when(brandService.findById(BRAND_ID)).thenReturn(brand);
    when(exportHeaderMappingRepository.findByExportType(OmConstants.MDD_INTERNAL_DATA_EXPORT))
            .thenReturn(exportHeaderMapping);
    when(exportHeaderMapping.getHeaderList())
            .thenReturn(headers);
    when(excelExportService.export(anyList(), anyList(), anyString()))
            .thenReturn(expected);
    var response = masterDataService.export(BRAND_ID, MasterDataType.SALES_TYPES, DEFAULT_LANGUAGE, ACTIVE, ids, FileType.XLSX, BrandName.BWFPS.getName());
    assertEquals(3, response.length);

    verify(excelExportService, times(1))
            .export(captor.capture(), anyList(), anyString());
    assertEquals(2, captor.getValue().size());
  }

  @Test
  void findByIdTest_Found() {
    var masterData = masterDataMock();
    when(repository.findById(ID))
            .thenReturn(Optional.of(masterData));

    var response = masterDataService.findById(ID);
    assertEquals(masterData.getBaumuster(), response.getBaumuster());
  }

  @Test
  void findByIdTest_NotFound() {
    when(repository.findById(ID))
            .thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> masterDataService.findById(ID));
  }

  @Test
  void deleteTest() {
    var masterData = masterDataMock();
    var masterDataList = List.of(masterData);
    when(repository.findAllByBrandIdAndTypeAndActive(BRAND_ID, MasterDataType.SALES_TYPES, ACTIVE))
            .thenReturn(masterDataList);
    when(repository.saveAll(any()))
            .thenReturn(masterDataList);
    masterDataService.delete(new ArrayList<>(), ACTIVE, BRAND_ID, MasterDataType.SALES_TYPES);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<MasterData>> masterDataListArgumentCaptor = ArgumentCaptor.forClass(List.class);
    verify(repository, times(1))
            .saveAll(masterDataListArgumentCaptor.capture());
    assertEquals(1, masterDataListArgumentCaptor.getValue().size());
  }

  @Test
  void deleteTest_ByIds() {
    var masterData = masterDataMock();
    var masterDataList = List.of(masterData);
    var ids = List.of(10L);
    when(repository.findAllById(ids))
            .thenReturn(masterDataList);
    when(repository.saveAll(any()))
            .thenReturn(masterDataList);
    masterDataService.delete(ids, ACTIVE, BRAND_ID, MasterDataType.SALES_TYPES);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<MasterData>> masterDataListArgumentCaptor = ArgumentCaptor.forClass(List.class);
    verify(repository, times(1))
            .saveAll(masterDataListArgumentCaptor.capture());
    assertEquals(1, masterDataListArgumentCaptor.getValue().size());
  }

  @Test
  void toggleHiddenTest_NonUK() {
    var masterData = masterDataMock();
    var masterDataList = List.of(masterData);
    var brand = masterData.getBrand();
    masterData.setHidden(true);
    brand.setOrganization(Organization.builder()
            .organizationLevel(OrganizationLevel.DE)
            .build());
    var ids = List.of(10L);
    when(brandService.findById(BRAND_ID)).thenReturn(brand);
    when(repository.findAllByIdOrParentId(ids))
            .thenReturn(masterDataList);
    masterDataService.toggleHidden(BRAND_ID, ids);
    verify(userNotificationService, times(1))
            .saveNotification(5L, BRAND_ID, "INT", "1", 3);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<MasterData>> masterDataListArgumentCaptor = ArgumentCaptor.forClass(List.class);
    verify(repository, times(1))
            .saveAll(masterDataListArgumentCaptor.capture());
    assertEquals(1, masterDataListArgumentCaptor.getValue().size());
    assertFalse(masterDataListArgumentCaptor.getValue().get(0).isHidden());
  }

  @Test
  void toggleHiddenTest_UK() {
    var masterData = masterDataMock();
    masterData.setForceHidden(ACTIVE);
    var masterDataList = List.of(masterData);
    var brand = masterData.getBrand();
    brand.setOrganization(Organization.builder()
            .organizationLevel(OrganizationLevel.GB)
            .build());
    var ids = List.of(10L);
    when(brandService.findById(BRAND_ID)).thenReturn(brand);
    when(repository.findAllByIdOrParentId(ids))
            .thenReturn(masterDataList);
    var exception = assertThrows(PortfolioNotActiveValidationException.class, () ->
            masterDataService.toggleHidden(BRAND_ID, ids));
    assertEquals("No activation of selected portfolio model(s) allowed. New deal(s) required", exception.getMessage());
  }

  @Test
  void validateByIdTest_ValidationNotFound() {
    var masterData = masterDataMock();
    when(repository.findById(anyLong())).thenReturn(Optional.of(masterData));
    when(orderRequestValidationService.findByRangeAndBrandIdAndActive(
            masterData.getRange(), masterData.getBrand().getId(), ACTIVE)
    ).thenReturn(Optional.empty());
    var isValid = masterDataService.validateById(ID);
    var masterDataCaptor = ArgumentCaptor.forClass(MasterData.class);
    verify(repository, times(1)).findById(ID);
    verify(repository, times(1)).save(masterDataCaptor.capture());
    assertEquals(masterDataCaptor.getValue().getLastValidatedOn().toLocalDate(), ZonedDateTime.now().toLocalDate());
    assertFalse(isValid);
  }

  @Test
  void validateByIdTest_OutsideValidityPeriod() {
    var masterData = masterDataMock();
    masterData.setValidFrom(LocalDate.now());
    masterData.setValidTo(LocalDate.now());
    var validation = OrderRequestValidation.builder()
            .buildabilityCheckLeadTime(1L)
            .build();
    when(repository.findById(anyLong())).thenReturn(Optional.of(masterData));
    when(orderRequestValidationService.findByRangeAndBrandIdAndActive(
            masterData.getRange(), masterData.getBrand().getId(), ACTIVE)
    ).thenReturn(Optional.of(validation));
    var isValid = masterDataService.validateById(ID);
    var masterDataCaptor = ArgumentCaptor.forClass(MasterData.class);
    verify(repository, times(1)).findById(ID);
    verify(repository, times(1)).save(masterDataCaptor.capture());
    assertEquals(masterDataCaptor.getValue().getLastValidatedOn().toLocalDate(), ZonedDateTime.now().toLocalDate());
    assertEquals(masterDataCaptor.getValue().getBuildabilityCheckDate(), LocalDate.now().plusDays(1L));
    assertFalse(isValid);
  }

  @Test
  void validateByIdTest_CCSCallFailed() {
    var masterData = masterDataMock();
    var configuration = mock(Configuration.class);
    masterData.setConfiguration(configuration);
    var checkDate = LocalDate.now().plusDays(1L).toString();
    var validation = OrderRequestValidation.builder()
            .buildabilityCheckLeadTime(1L)
            .build();
    when(repository.findById(anyLong())).thenReturn(Optional.of(masterData));
    when(orderRequestValidationService.findByRangeAndBrandIdAndActive(
            masterData.getRange(), masterData.getBrand().getId(), ACTIVE)
    ).thenReturn(Optional.of(validation));
    when(configuration.getVehicleId(anyString(), anyString()))
            .thenReturn("Test-VehicleId");
    when(ccsService.getVehicleConfig("Test-VehicleId", checkDate, checkDate))
            .thenReturn(null);
    var isValid = masterDataService.validateById(ID);
    var masterDataCaptor = ArgumentCaptor.forClass(MasterData.class);
    verify(repository, times(1)).findById(ID);
    verify(repository, times(1)).save(masterDataCaptor.capture());
    assertEquals(masterDataCaptor.getValue().getLastValidatedOn().toLocalDate(), ZonedDateTime.now().toLocalDate());
    assertEquals(masterDataCaptor.getValue().getBuildabilityCheckDate(), LocalDate.now().plusDays(1L));
    assertFalse(isValid);
  }

  @Test
  void validateByIdTest_Successful_NoHealingInfo() {
    var masterData = masterDataMock();
    var configuration = mock(Configuration.class);
    masterData.setConfiguration(configuration);
    var checkDate = LocalDate.now().plusDays(1L).toString();
    var validation = OrderRequestValidation.builder()
            .buildabilityCheckLeadTime(1L)
            .build();
    when(repository.findById(anyLong())).thenReturn(Optional.of(masterData));
    when(orderRequestValidationService.findByRangeAndBrandIdAndActive(
            masterData.getRange(), masterData.getBrand().getId(), ACTIVE)
    ).thenReturn(Optional.of(validation));
    when(configuration.getVehicleId(anyString(), anyString()))
            .thenReturn("Test-VehicleId");
    when(ccsService.getVehicleConfig("Test-VehicleId", checkDate, checkDate))
            .thenReturn(VehicleConfigDto.builder()
                    .healingInformation(null)
                    .build());
    var isValid = masterDataService.validateById(ID);
    var masterDataCaptor = ArgumentCaptor.forClass(MasterData.class);
    verify(repository, times(1)).findById(ID);
    verify(repository, times(1)).save(masterDataCaptor.capture());
    assertEquals(masterDataCaptor.getValue().getLastValidatedOn().toLocalDate(), ZonedDateTime.now().toLocalDate());
    assertEquals(masterDataCaptor.getValue().getBuildabilityCheckDate(), LocalDate.now().plusDays(1L));
    assertTrue(isValid);
  }

  @Test
  void validateByIdTest_Successful_WithHealingInfo() {
    var masterData = masterDataMock();
    var configuration = mock(Configuration.class);
    masterData.setConfiguration(configuration);
    var checkDate = LocalDate.now().plusDays(1L).toString();
    var validation = OrderRequestValidation.builder()
            .buildabilityCheckLeadTime(1L)
            .build();
    when(repository.findById(anyLong())).thenReturn(Optional.of(masterData));
    when(orderRequestValidationService.findByRangeAndBrandIdAndActive(
            masterData.getRange(), masterData.getBrand().getId(), ACTIVE)
    ).thenReturn(Optional.of(validation));
    when(configuration.getVehicleId(anyString(), anyString()))
            .thenReturn("Test-VehicleId");
    when(ccsService.getVehicleConfig("Test-VehicleId", checkDate, checkDate))
            .thenReturn(VehicleConfigDto.builder()
                    .vehicleComponents(new ArrayList<>())
                    .healingInformation(HealingInformationDto.builder()
                            .addedComponents(List.of(HealingComponentDto.builder()
                                    .code("Added-1")
                                    .build()))
                            .removedComponents(List.of(HealingComponentDto.builder()
                                    .code("Removed-1")
                                    .build()))
                            .build())
                    .build());
    var isValid = masterDataService.validateById(ID);
    var masterDataCaptor = ArgumentCaptor.forClass(MasterData.class);
    verify(repository, times(1)).findById(ID);
    verify(repository, times(1)).save(masterDataCaptor.capture());
    assertEquals(masterDataCaptor.getValue().getLastValidatedOn().toLocalDate(), ZonedDateTime.now().toLocalDate());
    assertEquals(masterDataCaptor.getValue().getBuildabilityCheckDate(), LocalDate.now().plusDays(1L));
    assertTrue(isValid);
  }

  @Test
  void validateAllTest() {
    var masterData = masterDataMock();
    var masterDataList = List.of(masterData);
    var brand = masterData.getBrand();
    var brandList = List.of(brand);
    when(brandRepository.findAllByActive(ACTIVE))
            .thenReturn(brandList);
    when(repository.findAllByBrandIdAndActive(brand.getId(), ACTIVE))
            .thenReturn(masterDataList);
    when(orderRequestValidationService.findByRangeAndBrandIdAndActive(
            masterData.getRange(), masterData.getBrand().getId(), ACTIVE)
    ).thenReturn(Optional.empty());
    when(sessionFactory.openStatelessSession()).thenReturn(statelessSession);
    masterDataService.validate();
    verify(brandRepository, times(1)).findAllByActive(OmConstants.ACTIVE);
    verify(repository, times(1)).findAllByBrandIdAndActive(brand.getId(), ACTIVE);
  }

  @Test
  void testPatch() {
    var id = 12345L;
    var jsonPatch = "[{ \"op\": \"replace\", \"path\": \"/comment\", \"value\": \"new value\" }]";
    var masterData = masterDataMock();
    when(repository.findById(id)).thenReturn(Optional.ofNullable(masterData));
    when(repository.save(any(MasterData.class))).thenReturn(masterData);
    var patchedMasterData = masterDataService.patch(id, jsonPatch);
    verify(repository, times(1)).findById(id);
    verify(repository, times(1)).save(any(MasterData.class));
    assertEquals(COMMENT, patchedMasterData.getComment());
  }

  @Test
  void saveTest() {
    var masterData = masterDataMock();
    when(repository.save(masterData))
            .thenReturn(masterData);
    var response = masterDataService.save(masterData);
    assertEquals(masterData.getRange(), response.getRange());
  }

  @Test
  void yearsTest() {
    var yearProjection = YearProjection.builder()
            .validFrom(2022)
            .validTo(2024)
            .build();
    when(repository.findYears(BRAND_ID, ACTIVE))
            .thenReturn(Set.of(yearProjection));
    var response = masterDataService.years(BRAND_ID);
    assertEquals(2, response.size());
  }

  @Test
  void findAllByBrandIdAndTypeAndActiveAndYearTest() {
    var masterData = masterDataMock();
    var date1 = LocalDate.now();
    var date2 = LocalDate.now().plusDays(1L);
    when(repository.findAllByBranIdAndTypeAndActiveAndValidFromAndValidTo(
            BRAND_ID, MasterDataType.SALES_TYPES, ACTIVE, date1, date2
    )).thenReturn(List.of(masterData));
    var response = masterDataService.findAllByBrandIdAndTypeAndActiveAndYear(
            BRAND_ID, MasterDataType.SALES_TYPES, ACTIVE, date1, date2
    );
    assertEquals(masterData.getRange(), response.get(0).getRange());
  }

  @Test
  void findAllByIdTest() {
    var masterData = masterDataMock();
    var ids = List.of(10L);
    when(repository.findAllById(ids)).thenReturn(List.of(masterData));
    var response = masterDataService.findAllById(ids);
    assertEquals(masterData.getRange(), response.get(0).getRange());
  }

  @Test
  void findAllByActiveAndCustomerNumberTest() {
    var masterData = masterDataMock();
    var brand = masterData.getBrand();
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER))
            .thenReturn(brand);
    when(repository.findAllByActiveAndBrandCustomerNumber(
            ACTIVE, CUSTOMER_NUMBER,
            PageRequest.of(0, 1, Sort.by(
                    Sort.Direction.ASC, "range")
            ))).thenReturn(new PageImpl<>(List.of(masterData)));
    var response = masterDataService.findAllByActiveAndCustomerNumber(ACTIVE, CUSTOMER_NUMBER, 1, 1, "range", "asc");
    assertEquals(masterData.getRange(), response.stream().toList().get(0).getRange());
  }

  @Test
  void generatePortfolioIdTest() {
    when(repository.getNextSequenceValue("portfolio_id_seq"))
            .thenReturn(10L);
    var response = masterDataService.generatePortfolioId();
    assertEquals(10L, response);
  }

  @Test
  void fetchPortfolioByPortfolioIdAndBrandIdTest_NotFound() {
    when(repository.findByPortfolioIdAndBrand_IdAndParentMasterDataIsNull(ID, BRAND_ID))
            .thenReturn(new ArrayList<>());
    assertThrows(EntityNotFoundException.class, () ->
            masterDataService.fetchPortfolioByPortfolioIdAndBrandId(ID, BRAND_ID));
  }

  @Test
  void fetchPortfolioByPortfolioIdAndBrandIdTest_MultipleEntries() {
    when(repository.findByPortfolioIdAndBrand_IdAndParentMasterDataIsNull(ID, BRAND_ID))
            .thenReturn(List.of(new MasterData(), new MasterData()));
    assertThrows(RegularBadRequestException.class, () ->
            masterDataService.fetchPortfolioByPortfolioIdAndBrandId(ID, BRAND_ID));
  }

  @Test
  void fetchPortfolioByPortfolioIdAndBrandIdTest() {
    var masterData = masterDataMock();
    when(repository.findByPortfolioIdAndBrand_IdAndParentMasterDataIsNull(ID, BRAND_ID))
            .thenReturn(List.of(masterData));
    var response = masterDataService.fetchPortfolioByPortfolioIdAndBrandId(ID, BRAND_ID);
    assertEquals(masterData.getRange(), response.getRange());
  }

  @Test
  void getConstraintsTest_UserUnauthorized() {
    var brand = masterDataMock().getBrand();
    brand.setPlausibilityRules(false);
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER))
            .thenReturn(brand);
    var exception = assertThrows(UserUnauthorizedException.class, () ->
            masterDataService.getConstraints("", "", null, null, "", CUSTOMER_NUMBER, "",null,null));
    assertEquals("Not authorized to view data", exception.getMessage());
  }

  @Test
  void getConstraintsTest_NotFound() {
    var masterData = masterDataMock();
    var brand = masterData.getBrand();
    var country = masterData.getCountry();
    var date = LocalDate.now();
    brand.setPlausibilityRules(true);
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER))
            .thenReturn(brand);
    when(countryService.findByCountryCode(DE_MARKET_CODE))
            .thenReturn(country);
    when(repository.findAllByConstraintsRequestAndActive("baumuster", "nst", BRAND_ID, ACTIVE))
            .thenReturn(new ArrayList<>());

    var exception = assertThrows(RegularBadRequestException.class, () ->
            masterDataService.getConstraints("baumuster", "nst", date, date, "",
                    CUSTOMER_NUMBER, DE_MARKET_CODE, date, date));
    assertEquals("No master data record has been found for your request", exception.getMessage());
  }

  @Test
  void getConstraintsTest() {
    var masterData = masterDataMock();
    var brand = masterData.getBrand();
    var country = masterData.getCountry();
    var date = LocalDate.now();
    brand.setPlausibilityRules(true);
    var ccsResponse = ApiV1ConstraintsResponse.builder()
            .modelId("modelId")
            .build();
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER))
            .thenReturn(brand);
    when(countryService.findByCountryCode(DE_MARKET_CODE))
            .thenReturn(country);
    when(repository.findAllByConstraintsRequestAndActive("baumuster", "nst", BRAND_ID, ACTIVE))
            .thenReturn(List.of(masterData));
    when(ccsService.getConstraints(anyString(), anyString(), any(), any(), anyString(), any(), any()))
            .thenReturn(ccsResponse);

    var response = masterDataService.getConstraints("baumuster", "nst", date, date, "",
            CUSTOMER_NUMBER, DE_MARKET_CODE, date, date);
    assertEquals(ccsResponse.getModelId(), response.getModelId());
  }

  @Test
  void retrieveByPortfolioIdTest_Deactivated() {
    var masterData = masterDataMock();
    masterData.setHidden(true);
    var brand = masterData.getBrand();
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER))
            .thenReturn(brand);
    when(repository.findByPortfolioIdAndBrand_IdAndParentMasterDataIsNull(ID, BRAND_ID))
            .thenReturn(List.of(masterData));
    var exception = assertThrows(PortfolioHiddenValidationException.class, () ->
            masterDataService.retrieveByPortfolioId(ID, CUSTOMER_NUMBER, DEFAULT_LANGUAGE));
    assertEquals("Portfolio model currently deactivated. Please contact KAM", exception.getMessage());
  }

  @Test
  void retrieveByPortfolioIdTest_Archived() {
    var masterData = masterDataMock();
    masterData.setActive(false);
    var brand = masterData.getBrand();
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER))
            .thenReturn(brand);
    when(repository.findByPortfolioIdAndBrand_IdAndParentMasterDataIsNull(ID, BRAND_ID))
            .thenReturn(List.of(masterData));
    var exception = assertThrows(PortfolioNotActiveValidationException.class, () ->
            masterDataService.retrieveByPortfolioId(ID, CUSTOMER_NUMBER, DEFAULT_LANGUAGE));
    assertEquals("Portfolio model currently archived. Please contact KAM", exception.getMessage());
  }

  @Test
  void retrieveByPortfolioIdTest() {
    var masterData = masterDataMock();
    var brand = masterData.getBrand();
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER))
            .thenReturn(brand);
    when(repository.findByPortfolioIdAndBrand_IdAndParentMasterDataIsNull(ID, BRAND_ID))
            .thenReturn(List.of(masterData));
    when(ccsService.getSelectablesConfig(anyString(), anyString(), anyString(), anyString(), anyString()))
            .thenReturn(new SelectableConfigurationDto());
    when(ccsService.getSalesRefConfiguration(anyString(), anyString(), anyString(), anyString()))
            .thenReturn(SalesRefConfigurationDto.builder()
                    .vehicleClass(VehicleClassDto.builder()
                            .className("className")
                            .build())
                    .vehicleBody(VehicleBodyDto.builder()
                            .bodyName("bodyName")
                            .build())
                    .build());
    var response = masterDataService.retrieveByPortfolioId(ID, CUSTOMER_NUMBER, DEFAULT_LANGUAGE);
    assertEquals(masterData.getRange(), response.getRange());
  }

  @Test
  void findTemplateNamesByBrandIdAndActiveTest() {
    var templates = Set.of("Template1", "Template2");
    when(repository.findTemplateNamesByBrandIdAndActive(BRAND_ID, ACTIVE))
            .thenReturn(templates);
    var response = masterDataService.getTemplateNames(BRAND_ID);
    assertEquals(templates.size(), response.size());
  }

  @Test
  void getPortfolioModelNamesTest() {
    var portfolioModelNames = Set.of("Portfolio1", "Portfolio2");
    when(repository.findPortfolioModelNamesByBrandIdAndActiveAndType(BRAND_ID, ACTIVE, MasterDataType.SALES_TYPES.getTypeId()))
            .thenReturn(portfolioModelNames);
    var response = masterDataService.getPortfolioModelNames(BRAND_ID);
    assertEquals(portfolioModelNames.size(), response.size());
  }

  @Test
  void findAllByCustomerModelNameTest() {
    var masterData = masterDataMock();
    var customerModelName = "Portfolio_Model_Name";
    when(repository.findAllByCustomerModelName(customerModelName, BRAND_ID))
            .thenReturn(List.of(masterData));
    var response = masterDataService.findAllByCustomerModelName(customerModelName, BRAND_ID);
    assertEquals(masterData.getCustomerModelName(), response.get(0).getCustomerModelName());
  }

  @Test
  void getCountByPortfolioModelNameAndValidityTest() {
    var customerModelName = "Portfolio_Model_Name";
    var date = LocalDate.now();
    when(repository.getCountByCustomerModelNameAndValidFromAndValidToAndBrandIdAndActive(
            customerModelName, date, date, BRAND_ID, ACTIVE
    )).thenReturn(10L);
    var response = masterDataService.getCountByPortfolioModelNameAndValidity(
            customerModelName, date, date, BRAND_ID, ACTIVE
    );
    assertEquals(10L, response);
  }

  @Test
  void getCountByPortfolioModelNameAndValidityPeriodTest() {
    var customerModelName = "Portfolio_Model_Name";
    var date = LocalDate.now();
    when(repository.getCountByCustomerModelNameAndValidityRangeAndBrandIdAndActive(
            customerModelName, date, date, BRAND_ID, ACTIVE
    )).thenReturn(10L);
    var response = masterDataService.getCountByPortfolioModelNameAndValidityPeriod(
            customerModelName, date, date, BRAND_ID, ACTIVE
    );
    assertEquals(10L, response);
  }

  @Test
  void optionalCodeJob() {
    var brand = masterDataMock().getBrand();
    when(brandRepository.findAllByActive(ACTIVE))
            .thenReturn(List.of(brand));
    when(repository.findAllBuildableActiveMasterData(BRAND_ID, MasterDataType.SALES_TYPES, ACTIVE, ACTIVE))
            .thenReturn(new ArrayList<>());
    when(sessionFactory.openStatelessSession()).thenReturn(statelessSession);
    when(statelessSession.beginTransaction()).thenReturn(mock(Transaction.class));
    masterDataService.optionalCodeJob();
    verify(brandRepository, times(1))
            .findAllByActive(ACTIVE);
    verify(repository, times(1))
            .findAllBuildableActiveMasterData(BRAND_ID, MasterDataType.SALES_TYPES, ACTIVE, ACTIVE);
  }

  @Test
  void testGetOptionalCodes() {
    var masterData = masterDataMock();
    var baseOptions = getBaseOptionsMock();
    List<MasterData> masterDataList = new ArrayList<>();
    masterDataList.add(masterData);
    when(orderRequestValidationService.findByRangeAndBrandIdAndActive(anyString(), anyLong(),
            anyBoolean()))
            .thenReturn(Optional.of(orderRequestValidationMock()));
    when(
            ccsService.getOptionsFromTechnicalConfig(anyString(), anyString(), anyString()))
            .thenReturn(baseOptions.getVehicleComponents()
                    .values()
                    .stream()
                    .toList());
    when(repository.findAllBuildableActiveMasterData(anyLong(), any(), anyBoolean(),
            anyBoolean())).thenReturn(masterDataList);
    when(sessionFactory.openStatelessSession()).thenReturn(statelessSession);
    when(statelessSession.beginTransaction()).thenReturn(mock(Transaction.class));
    var optionalCodes = masterDataService.getOptionalCodes(3);
    assertFalse(optionalCodes.isEmpty());
  }

  @Test
  void findPortfolioByPortfolioId_NotFound() {
    when(repository.findByPortfolioIdAndParentMasterDataIsNull(ID))
            .thenReturn(new ArrayList<>());
    assertThrows(EntityNotFoundException.class, () ->
            masterDataService.findPortfolioByPortfolioId(ID));
  }

  @Test
  void findPortfolioByPortfolioId_MultipleEntries() {
    when(repository.findByPortfolioIdAndParentMasterDataIsNull(ID))
            .thenReturn(List.of(new MasterData(), new MasterData()));
    assertThrows(RegularBadRequestException.class, () ->
            masterDataService.findPortfolioByPortfolioId(ID));
  }

  @Test
  void findPortfolioByPortfolioIdTest() {
    var masterData = masterDataMock();
    when(repository.findByPortfolioIdAndParentMasterDataIsNull(ID))
            .thenReturn(List.of(masterData));
    var response = masterDataService.findPortfolioByPortfolioId(ID);
    assertEquals(masterData.getRange(), response.getRange());
  }

  @Test
  void testUpdateOptionalCodes() {
    var masterData = masterDataMock();
    when(repository.findById(anyLong())).thenReturn(Optional.ofNullable(masterData));
    when(repository.save(any())).thenReturn(masterData);
    var optionalCodes = masterDataService.updateOptionalCodes(getOptionalCodes());
    verify(repository, times(1)).save(any(MasterData.class));
    assertFalse(optionalCodes.isEmpty());
  }

  @Test
  void testEditPortfolio() {
    var date = LocalDate.now();
    var request = PortfolioCreateOrEditRequest.builder()
                                              .baseVehicleDiscount(ZERO)
                                              .specialEquipmentDiscount(ZERO)
                                              .fixedPrice(BigDecimal.ZERO)
                                              .validFrom(date)
                                              .validTo(date)
                                              .portfolioModelName(BLANK)
                                              .build();
    when(repository.findById(ID)).thenReturn(Optional.of(masterDataMock()));
    when(repository.save(any(MasterData.class))).thenAnswer(
        invocation -> invocation.getArgument(0));
    var portfolioCaptor = ArgumentCaptor.forClass(MasterData.class);
    var returnedId = masterDataService.editPortfolio(ID, request);
    verify(repository).save(portfolioCaptor.capture());
    var savedPortfolio = portfolioCaptor.getValue();
    assertEquals(request.getFixedPrice(), savedPortfolio.getFixedPrice());
    assertEquals(request.getValidFrom(), savedPortfolio.getValidFrom());
    assertEquals(request.getValidTo(), savedPortfolio.getValidTo());
    assertEquals(request.getBaseVehicleDiscount(), savedPortfolio.getDiscountBaseVehicle());
    assertEquals(request.getSpecialEquipmentDiscount(), savedPortfolio.getDiscountEquipment());
    assertEquals(request.getPortfolioModelName(), savedPortfolio.getCustomerModelName());
    assertEquals(ID, returnedId);
  }

  @Test
  void getFilterOptionsTest() {
    var ranges = List.of("VS20", "VS30", "VS31");
    when(repository.getDistinctValuesByColumnNameAndMasterDateTypeAndActiveAndBrand_Id(
            "range", MasterDataType.SALES_TYPES, ACTIVE, BRAND_ID
    )).thenReturn(ranges);
    var response = masterDataService.getFilterOptions(BRAND_ID, MasterDataType.SALES_TYPES, ACTIVE, "range");
    assertEquals(ranges.size(), response.size());
  }

  @Test
  void getExistingBaumusterCountTest() {
    var baumusters = List.of("82357468", "53454630", "43643631");
    when(repository.countAllByBaumusterAndBrandIdAndActive(
            baumusters, BRAND_ID
    )).thenReturn(10L);
    var response = masterDataService.getExistingBaumusterCount(baumusters, BRAND_ID);
    assertEquals(10L, response);
  }

  @Test
  void findAllPortfoliosByIdsTest() {
    var ids = Set.of(1L, 2L);
    var masterData = masterDataMock();
    when(repository.findAllByActiveAndBrand_IdAndTypeAndPortfolioIdIn(
            ACTIVE, BRAND_ID, MasterDataType.SALES_TYPES.getTypeId(), ids
    )).thenReturn(List.of(masterData));
    var response = masterDataService.findAllPortfoliosByIds(ids, BRAND_ID);
    assertEquals(masterData.getRange(), response.get(0).getRange());
  }


  @Test
  void mddNotificationJob() {
    var obj = new Object[]{10L, 15L};
    var mddMocks = List.of(
            mddMock(false, 29, false),
            mddMock(false, 30, false),
            mddMock(null, 31, false),
            mddMock(false, 10, false),
            mddMock(true, -1, true)
    );
    when(repository.fetchAllActivePortfolios())
            .thenReturn(mddMocks);
    when(orderAmendmentSettingsService.getOrderAmendmentSettingsList())
            .thenReturn(List.of(OrderAmendmentSettings.builder()
                            .brand(masterDataMock().getBrand())
                            .nstChange(ACTIVE)
                            .deltaWeightChange(ACTIVE)
                    .build()));
    when(orderRepository.fetchOrderCountForTypeChangeByBrandID(List.of(BRAND_ID)))
            .thenReturn(List.of(obj, obj));
    when(orderRepository.fetchOrderCountForConfigChangeByBrandID(List.of(BRAND_ID)))
            .thenReturn(List.of(obj, obj));

    masterDataService.mddNotificationJob();

    verify(userNotificationService, times(1)).saveNotification(
            1L, BRAND_ID, "Nightly Job", "3", 2
    );
    verify(userNotificationService, times(1)).saveNotification(
            2L, BRAND_ID, "Nightly Job", "1", 2
    );
    verify(userNotificationService, times(1)).saveNotification(
            3L, BRAND_ID, "Nightly Job", "0", 1
    );
    verify(userNotificationService, times(1)).saveNotification(
            4L, BRAND_ID, "Nightly Job", "3", 2
    );
  }


  @Test
  void findAllByPortfolioIdAndActiveTest() {
    var masterData = masterDataMock();
    when(repository.findByPortfolioIdAndActive(ID, ACTIVE)).thenReturn(masterData);
    var response = masterDataService.findAllByPortfolioIdAndActive(ID, ACTIVE);
    assertEquals(masterData.getRange(), response.getRange());
  }


  @Test
  void updateMasterDataTest_NotFound() {
    List<Long> list = List.of();
    when(repository.findAllByBrandIdAndActive(BRAND_ID, ACTIVE))
            .thenReturn(null);
    assertThrows(EntityNotFoundException.class, () ->
            masterDataService.updateMasterData(BRAND_ID, list));
  }

  @Test
  void updateMasterDataTest_Case1() {
    var masterData = masterDataMock();
    var masterDataList = List.of(masterData);
    when(repository.findAllByBrandIdAndActive(BRAND_ID, ACTIVE))
            .thenReturn(masterDataList);
    when(repository.saveAll(any())).thenReturn(masterDataList);
    masterDataService.updateMasterData(BRAND_ID, new ArrayList<>());
    verify(repository, times(1)).saveAll(any());
  }

  @Test
  void updateMasterDataTest_Case2() {
    var masterData = masterDataMock();
    var masterDataList = List.of(masterData);
    var portfolioIds = List.of(10L);
    when(repository.findAllByBrandIdAndActiveAndPortfolioIdIn(BRAND_ID, ACTIVE, portfolioIds))
            .thenReturn(masterDataList);
    when(repository.saveAll(any())).thenReturn(masterDataList);
    masterDataService.updateMasterData(BRAND_ID, portfolioIds);
    verify(repository, times(1)).saveAll(any());
  }

  @Test
  void findByDealNumberTest() {
    var masterData = masterDataMock();
    when(repository.findByDealNumber("dealNumber")).thenReturn(masterData);
    var response = masterDataService.findByDealNumber("dealNumber");
    assertEquals(masterData.getRange(), response.getRange());
  }

  @Test
  void shouldReturnPortfolios_whenBaumusterBrandActiveGiven() {
    var masterData = masterDataMock();
    when(repository.findAllByBaumusterAndBrandIdAndActive(anyString(), anyLong(), anyBoolean())).thenReturn(List.of(masterData));
    var response = masterDataService.getActivePortfoliosForBaumuster(13L, "91004013");
    assertEquals(1, response.size());
  }

  @Test
  void notifyTest() {
    var date = LocalDate.now();
    var ids = List.of(1L);
    var masterData = masterDataMock();
    var colorCode = getSelectableOption("colorCode", "2", "0", "", true);
    var polsterCode = getSelectableOption("polsterCode", "0", "9", UPHOLSTERIES, true);
    var bwfpsCode = getSelectableOption("bwfpsProp", "0", "0", "", true);
    var hilfsCode = getSelectableOption("hilfsCode", "0", "7", "", true);
    var optionalCode = getSelectableOption("optionalCode", "0", "0", "", false);
    var configuration = Configuration.builder()
            .options(List.of(colorCode, polsterCode, bwfpsCode, hilfsCode, optionalCode))
            .build();
    masterData.setConfiguration(configuration);
    var baumuster = masterData.getBaumuster();

    when(repository.findAllByActiveEqualsAndIdIn(ACTIVE, ids))
            .thenReturn(List.of(masterData));
    when(frameContractRepository.findTopByActiveAndBrandName(ACTIVE, BWFPS))
            .thenReturn(Optional.of(new FrameContract()));
    when(contactRepository.findAllByBrandNameAndActive(BWFPS, ACTIVE))
            .thenReturn(List.of(
                    Contact.builder()
                            .emailRecipientFor(List.of(FileType.CSV))
                            .build())
            );
    when(techDataRepository.findAllByActiveAndCustomerModelNameAndBrandId(
            ACTIVE, masterData.getCustomerModelName(), BRAND_ID
    )).thenReturn(Optional.of(TechData.builder().build()));
    when(optionalCodeService.findAllThatMatchBaumuster(baumuster))
            .thenReturn(List.of(OptionalCodeDto.builder()
                    .mbOptionalCode("optionalCode")
                    .bwfpsCode("")
                    .bwfpsCodeDescription("")
                    .build()));
    when(zwangsVerbindungService.findAllThatMatchBaumuster(baumuster, date))
            .thenReturn(List.of(ZwangsVerbindungDto.builder().abhCode("polsterCode")
                            .relatedCodes(CodesDto.builder()
                                    .codes(List.of("RC1", "RC2"))
                                    .build())
                            .omittedCodes(CodesDto.builder()
                                    .codes(List.of("OC1", "OC2"))
                                    .build())
                    .build()));
    when(priceProtectionService.getPricingDate(any(), any(), any()))
            .thenReturn(date);
    when(ccsService.getSelectablesConfig(anyString(), anyString(), anyString(), anyString(), anyString()))
            .thenReturn(SelectableConfigurationDto.builder()
                    .vehicleComponents(new HashMap<>())
                    .build());
    when(bwfpsProperty.logoCodesLF2())
            .thenReturn(List.of("bwfpsProp"));
    when(bwfpsProperty.transportationCodes())
            .thenReturn(List.of("bwfpsProp"));
    when(bwfpsProperty.returnCosts())
            .thenReturn(List.of("bwfpsProp"));
    doNothing().when(notificationService).sendNotification(any());
    masterDataService.notify(date, ids);
    verify(notificationService, times(1))
            .sendNotification(any());
  }

  private SelectableOptionCodeDto getSelectableOption(String code, String codeType, String legacyCodeType, String componentType, boolean selected) {
    return SelectableOptionCodeDto.builder()
            .code(code)
            .codeType(codeType)
            .legacyCodeType(legacyCodeType)
            .componentType(componentType)
            .priceInformation(PriceInformationDto.builder()
                    .netPrice(10d)
                    .build())
            .selected(selected)
            .hidden(false)
            .valid(true)
            .build();
  }

  private SelectableOptionCodeDto typeRestrictionOption(String salesReference, String code) {
    return SelectableOptionCodeDto.builder()
            .salesReference(salesReference)
            .code(code)
            .build();
  }

  @SneakyThrows
  private JsonPatch createPatchOperation() {
    var jsonPatch = "[{ \"op\": \"replace\", \"path\": \"/comment\", \"value\": \"new value\" }]";
    var jsonNode = mapper.readTree(jsonPatch);
    return JsonPatch.fromJson(jsonNode);
  }

  private MasterData masterDataMock() {
    return MasterData.builder()
                     .id(ID)
                     .typeRestrictions(Arrays.asList("ABC", "XYZ"))
                     .configurationDate(LocalDate.now())
                     .validFrom(LocalDate.now()
                                         .minusDays(5L))
                     .validTo(LocalDate.now()
                                       .plusDays(5L))
                     .discountBaseVehicle(DISCOUNT_BASE_VEHICLE)
                     .discountEquipment(DISCOUNT_EQUIPMENT)
                     .availableToOrder(AVAILABLE_TO_ORDER)
                     .active(ACTIVE)
                     .brand(Brand.builder()
                                 .id(BRAND_ID)
                                 .active(ACTIVE)
                                 .targetMarket(DEFAULT_LANGUAGE)
                                 .build())
                     .configuration(Configuration.builder()
                                                 .options(Collections.emptyList())
                                                 .active(ACTIVE)
                                                 .basePrice(ZERO)
                                                 .build())
                     .comment(COMMENT)
                     .baumuster(BAUMUSTER)
                     .nst(NST)
                     .customerModelName(CUSTOMER_NUMBER)
                     .salesReferenceName(SALES_LEVEL)
                     .range("VR30")
                     .country(Country.builder()
                                     .isoCountryCode(OmConstants.GERMANY_ISO_CODE)
                                     .build())
                     .build();
  }

  private OrderRequestValidation orderRequestValidationMock() {
    return OrderRequestValidation.builder()
                                 .buildabilityCheckLeadTime(1L)
                                 .requestedDeliveryLeadTime(1L)
                                 .active(ACTIVE)
                                 .build();
  }

  private MasterDataDto mddMock(Boolean isValid, Integer days, Boolean optionalCodeUpdate) {
    return MasterDataDto.builder()
            .id(ID)
            .validTo(LocalDate.now()
                    .plusDays(days))
            .brand(BrandDto.builder()
                    .id(BRAND_ID)
                    .build())
            .isValid(isValid)
            .optionalCodeUpdate(optionalCodeUpdate)
            .build();
  }

  private List<PortfolioOptionalCodesDto> getOptionalCodes() {
    PortfolioOptionalCodesDto dto = new PortfolioOptionalCodesDto();
    List<PortfolioOptionalCodesDto> list = new ArrayList<>();
    dto.setId(1);
    dto.setAdded(new ArrayList<>());
    dto.setRemoved(new ArrayList<>());
    dto.setAddedCodesObjects(new ArrayList<>());
    dto.setRemovedCodesObjects(new ArrayList<>());
    list.add(dto);
    return list;
  }

  private SelectableConfigurationDto getBaseOptionsMock() {
    return SelectableConfigurationDto.builder()
                                     .vehicleComponents(
                                         Map.of("A50", SelectableOptionCodeDto.builder()
                                                                              .code("A50")
                                                                              .codeType("0")
                                                                              .selected(false)
                                                                              .legacyCodeType("8")
                                                                              .componentSortId(8)
                                                                              .hidden(false)
                                                                              .rebatable(true)
                                                                              .build(),
                                             "B20", SelectableOptionCodeDto.builder()
                                                                           .code("B20")
                                                                           .codeType("0")
                                                                           .selected(false)
                                                                           .legacyCodeType("8")
                                                                           .componentSortId(8)
                                                                           .hidden(false)
                                                                           .rebatable(true)
                                                                           .build()))
                                     .componentCategories(getComponentCategoryDto())
                                     .build();
  }

  private List<ComponentCategoryDto> getComponentCategoryDto() {
    ComponentCategoryDto dto = new ComponentCategoryDto();
    List<ComponentCategoryDto> list = new ArrayList<>();
    dto.setCategoryId("MBKS00");
    dto.setCardinality("ARBITRARY");
    dto.setCategoryName("SPECIAL_EQUIPMENT");
    dto.setCategorySortId(0);
    dto.setSubcategories(new ArrayList<>());
    list.add(dto);
    return list;
  }

  public Brand getActiveBrandBrand() {
		return Brand.builder()
				.id(BRAND_ID)
				.name("XYz")
				.customerNumber(CUSTOMER_NUMBER)
				.active(true)
				.organizationCode("ORG")
				.build();
  }

  // ==================== DELIVERY LOCATION PORTFOLIO UPDATE TESTS ====================

  @Test
  void testUpdatePortfoliosWithLatestDeliveryLocation_ExactMatch() {
    // Given: Portfolio with exact baumuster match should get the exact delivery location
    var brand = getActiveBrandBrand();
    var newDeliveryLoc = DeliveryLocation.builder()
            .id(100L)
            .baumuster("907643132")
            .name("Exact Match Location")
            .tosKey("TOS-EXACT")
            .active(true)
            .brand(brand)
            .build();

    var genericDeliveryLoc = DeliveryLocation.builder()
            .id(1L)
            .baumuster("9076")
            .name("Generic Location")
            .tosKey("TOS-GEN")
            .active(true)
            .brand(brand)
            .build();

    var portfolio1 = MasterData.builder()
            .id(1L)
            .baumuster("907643132")
            .brand(brand)
            .nst("NST1")
            .customerModelName("Model1")
            .portfolioId(1001L)
            .type(1)
            .validFrom(LocalDate.now())
            .validTo(LocalDate.now().plusDays(30))
            .configuration(Configuration.builder().build())
            .country(Country.builder().isoCountryCode("DE").build())
            .build();

    var portfolio2 = MasterData.builder()
            .id(2L)
            .baumuster("907644444")
            .brand(brand)
            .nst("NST2")
            .customerModelName("Model2")
            .portfolioId(1002L)
            .type(1)
            .validFrom(LocalDate.now())
            .validTo(LocalDate.now().plusDays(30))
            .configuration(Configuration.builder().build())
            .country(Country.builder().isoCountryCode("DE").build())
            .build();

    when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "907643132"))
            .thenReturn(List.of(portfolio1, portfolio2));
    when(repository.saveAll(any())).thenReturn(List.of());

    masterDataService.updatePortfoliosWithLatestDeliveryLocation(newDeliveryLoc,
            List.of(newDeliveryLoc, genericDeliveryLoc));

    // Verify portfolio1 gets exact match (907643132)
    assertEquals(newDeliveryLoc, portfolio1.getDeliveryLocation());
    // Verify portfolio2 gets generic match (9076)
    assertEquals(genericDeliveryLoc, portfolio2.getDeliveryLocation());
  }

  @Test
  void testUpdatePortfoliosWithLatestDeliveryLocation_MostSpecificMatch() {
    // Given: Multiple delivery locations with different specificity levels
    var brand = getActiveBrandBrand();
    var deliverylocList=new ArrayList<DeliveryLocation>();
    var deliveryLoc8Digit = DeliveryLocation.builder()
            .id(10L)
            .baumuster("90764313")
            .name("8 Digit Specific")
            .tosKey("TOS-8")
            .active(true)
            .brand(brand)
            .build();

    var deliveryLoc6Digit = DeliveryLocation.builder()
            .id(20L)
            .baumuster("907643")
            .name("6 Digit Mid")
            .tosKey("TOS-6")
            .active(true)
            .brand(brand)
            .build();

    var deliveryLoc4Digit = DeliveryLocation.builder()
            .id(30L)
            .baumuster("9076")
            .name("4 Digit Generic")
            .tosKey("TOS-4")
            .active(true)
            .brand(brand)
            .build();

    deliverylocList.add(deliveryLoc8Digit);
    deliverylocList.add(deliveryLoc6Digit);
    deliverylocList.add(deliveryLoc4Digit);
    
    var portfolio1 = MasterData.builder()
            .id(1L)
            .baumuster("90764312")
            .brand(brand)
            .nst("NST1")
            .customerModelName("Model1")
            .portfolioId(1001L)
            .type(1)
            .validFrom(LocalDate.now())
            .validTo(LocalDate.now().plusDays(30))
            .configuration(Configuration.builder().build())
            .country(Country.builder().isoCountryCode("DE").build())
            .build();

    var portfolio2 = MasterData.builder()
            .id(2L)
            .baumuster("90764313")
            .brand(brand)
            .nst("NST2")
            .customerModelName("Model2")
            .portfolioId(1002L)
            .type(1)
            .validFrom(LocalDate.now())
            .validTo(LocalDate.now().plusDays(30))
            .configuration(Configuration.builder().build())
            .country(Country.builder().isoCountryCode("DE").build())
            .build();

    var portfolio3 = MasterData.builder()
            .id(3L)
            .baumuster("907655555")
            .brand(brand)
            .nst("NST3")
            .customerModelName("Model3")
            .portfolioId(1003L)
            .type(1)
            .validFrom(LocalDate.now())
            .validTo(LocalDate.now().plusDays(30))
            .configuration(Configuration.builder().build())
            .country(Country.builder().isoCountryCode("DE").build())
            .build();

    when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "9076"))
            .thenReturn(List.of(portfolio1, portfolio2, portfolio3));
    when(repository.saveAll(any())).thenReturn(List.of());

    // Sorted DESC: [90764313 (8), 907643 (6), 9076 (4)]
    masterDataService.updatePortfoliosWithLatestDeliveryLocation(deliveryLoc4Digit,
    		deliverylocList);

    // Verify most specific matches
    assertEquals(deliveryLoc6Digit, portfolio1.getDeliveryLocation()); // 907643132 matches 907643 (6 digits)
    assertEquals(deliveryLoc8Digit, portfolio2.getDeliveryLocation()); // 90764313 matches 90764313 (8 digits - exact)
    assertEquals(deliveryLoc4Digit, portfolio3.getDeliveryLocation()); // 907655555 matches 9076 (4 digits - generic)
  }

  @Test
  void testUpdatePortfoliosWithLatestDeliveryLocation_OnlyGenericMatch() {
    // Given: Only generic (4-digit) delivery location exists
    var brand = getActiveBrandBrand();
    var genericDeliveryLoc = DeliveryLocation.builder()
            .id(1L)
            .baumuster("9076")
            .name("Generic Location")
            .tosKey("TOS-GEN")
            .active(true)
            .brand(brand)
            .build();

    var portfolio1 = MasterData.builder()
            .id(1L)
            .baumuster("907643132")
            .brand(brand)
            .nst("NST1")
            .customerModelName("Model1")
            .portfolioId(1001L)
            .type(1)
            .validFrom(LocalDate.now())
            .validTo(LocalDate.now().plusDays(30))
            .configuration(Configuration.builder().build())
            .country(Country.builder().isoCountryCode("DE").build())
            .build();

    var portfolio2 = MasterData.builder()
            .id(2L)
            .baumuster("907655555")
            .brand(brand)
            .nst("NST2")
            .customerModelName("Model2")
            .portfolioId(1002L)
            .type(1)
            .validFrom(LocalDate.now())
            .validTo(LocalDate.now().plusDays(30))
            .configuration(Configuration.builder().build())
            .country(Country.builder().isoCountryCode("DE").build())
            .build();

    when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "9076"))
            .thenReturn(List.of(portfolio1, portfolio2));
    when(repository.saveAll(any())).thenReturn(List.of());

    masterDataService.updatePortfoliosWithLatestDeliveryLocation(genericDeliveryLoc,
            List.of(genericDeliveryLoc));

    // Both portfolios should get generic match
    assertEquals(genericDeliveryLoc, portfolio1.getDeliveryLocation());
    assertEquals(genericDeliveryLoc, portfolio2.getDeliveryLocation());
  }

  @Test
  void testUpdatePortfoliosWithLatestDeliveryLocation_NoDuplicateProcessing() {
    // Given: Same portfolio should not be processed twice
    var brand = getActiveBrandBrand();
    var deliveryLoc8Digit = DeliveryLocation.builder()
            .id(1L)
            .baumuster("90764313")
            .name("8 Digit")
            .tosKey("TOS-8")
            .active(true)
            .brand(brand)
            .build();

    var deliveryLoc6Digit = DeliveryLocation.builder()
            .id(2L)
            .baumuster("907643")
            .name("6 Digit")
            .tosKey("TOS-6")
            .active(true)
            .brand(brand)
            .build();

    var portfolio = MasterData.builder()
            .id(1L)
            .baumuster("90764313")
            .brand(brand)
            .nst("NST1")
            .customerModelName("Model1")
            .portfolioId(1001L)
            .type(1)
            .validFrom(LocalDate.now())
            .validTo(LocalDate.now().plusDays(30))
            .configuration(Configuration.builder().build())
            .country(Country.builder().isoCountryCode("DE").build())
            .build();

    when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "90764313"))
            .thenReturn(List.of(portfolio));
    when(repository.saveAll(any())).thenReturn(List.of());

    // Sorted DESC: [90764313 (8), 907643 (6)]
    masterDataService.updatePortfoliosWithLatestDeliveryLocation(deliveryLoc8Digit,
            List.of(deliveryLoc8Digit, deliveryLoc6Digit));

    // Portfolio should get 8-digit (exact match) and NOT be reassigned to 6-digit
    assertEquals(deliveryLoc8Digit, portfolio.getDeliveryLocation());
    assertEquals("90764313", portfolio.getDeliveryLocation().getBaumuster());
  }

  @Test
  void testUpdatePortfoliosWithLatestDeliveryLocation_IgnoreNullBaumuster() {
    // Given: Delivery location with null baumuster should be ignored
    var brand = getActiveBrandBrand();
    var validDeliveryLoc = DeliveryLocation.builder()
            .id(1L)
            .baumuster("9076")
            .name("Valid Location")
            .tosKey("TOS-VALID")
            .active(true)
            .brand(brand)
            .build();

    var nullBaumusterDeliveryLoc = DeliveryLocation.builder()
            .id(2L)
            .baumuster(null)
            .name("Null Baumuster")
            .tosKey("TOS-NULL")
            .active(true)
            .brand(brand)
            .build();

    var portfolio = MasterData.builder()
            .id(1L)
            .baumuster("907643132")
            .brand(brand)
            .nst("NST1")
            .customerModelName("Model1")
            .portfolioId(1001L)
            .type(1)
            .validFrom(LocalDate.now())
            .validTo(LocalDate.now().plusDays(30))
            .configuration(Configuration.builder().build())
            .country(Country.builder().isoCountryCode("DE").build())
            .build();

    when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "9076"))
            .thenReturn(List.of(portfolio));
    when(repository.saveAll(any())).thenReturn(List.of());

    masterDataService.updatePortfoliosWithLatestDeliveryLocation(validDeliveryLoc,
            List.of(nullBaumusterDeliveryLoc, validDeliveryLoc));

    // Portfolio should get valid delivery location, null baumuster one is ignored
    assertEquals(validDeliveryLoc, portfolio.getDeliveryLocation());
  }

  @Test
  void testUpdatePortfoliosWithLatestDeliveryLocation_IgnoreNullPortfolioBaumuster() {
    // Given: Portfolio with null baumuster should be skipped
    var brand = getActiveBrandBrand();
    var deliveryLoc = DeliveryLocation.builder()
            .id(1L)
            .baumuster("9076")
            .name("Valid Location")
            .tosKey("TOS-VALID")
            .active(true)
            .brand(brand)
            .build();

    var validPortfolio = MasterData.builder()
            .id(1L)
            .baumuster("907643132")
            .brand(brand)
            .nst("NST1")
            .customerModelName("Model1")
            .portfolioId(1001L)
            .type(1)
            .validFrom(LocalDate.now())
            .validTo(LocalDate.now().plusDays(30))
            .configuration(Configuration.builder().build())
            .country(Country.builder().isoCountryCode("DE").build())
            .build();

    var nullBaumusterPortfolio = MasterData.builder()
            .id(2L)
            .baumuster(null)
            .brand(brand)
            .nst("NST2")
            .customerModelName("Model2")
            .portfolioId(1002L)
            .type(1)
            .validFrom(LocalDate.now())
            .validTo(LocalDate.now().plusDays(30))
            .configuration(Configuration.builder().build())
            .country(Country.builder().isoCountryCode("DE").build())
            .build();

    when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "9076"))
            .thenReturn(List.of(validPortfolio, nullBaumusterPortfolio));
    when(repository.saveAll(any())).thenReturn(List.of());

    masterDataService.updatePortfoliosWithLatestDeliveryLocation(deliveryLoc,
            List.of(deliveryLoc));

    // Valid portfolio gets delivery location, null baumuster one is skipped
    assertEquals(deliveryLoc, validPortfolio.getDeliveryLocation());
    assertNull(nullBaumusterPortfolio.getDeliveryLocation());
  }

  @Test
  void getTypeRestriction_vs30_filtersBySr1() {
    List<SelectableOptionCodeDto> options = List.of(
        typeRestrictionOption(SR1, "A1"),
        typeRestrictionOption(SR0, "B1"),
        typeRestrictionOption(SR1, "C1")
    );

    List<String> result = ReflectionTestUtils.invokeMethod(
        masterDataService,
        "getTypeRestriction",
        options,
        VS30
    );

    assertEquals(List.of("A1", "C1"), result);
  }

  @Test
  void getTypeRestriction_vs20_filtersBySr1() {
    List<SelectableOptionCodeDto> options = List.of(
        typeRestrictionOption(SR1, "X1"),
        typeRestrictionOption(SR1, "Y1"),
        typeRestrictionOption(SR0, "Z1")
    );

    List<String> result = ReflectionTestUtils.invokeMethod(
        masterDataService,
        "getTypeRestriction",
        options,
        VS20
    );

    assertEquals(List.of("X1", "Y1"), result);
  }

  @Test
  void getTypeRestriction_vs11_filtersBySr0AndMCode() {
    List<SelectableOptionCodeDto> options = List.of(
        typeRestrictionOption(SR0, "M123"),
        typeRestrictionOption(SR0, "A123"),
        typeRestrictionOption(SR1, "M999")
    );

    List<String> result = ReflectionTestUtils.invokeMethod(
        masterDataService,
        "getTypeRestriction",
        options,
        VS11
    );

    assertEquals(List.of("M123"), result);
  }

  @Test
  void getTypeRestriction_otherRange_returnsEmptyList() {
    List<SelectableOptionCodeDto> options = List.of(
        typeRestrictionOption(SR1, "A1"),
        typeRestrictionOption(SR0, "M1")
    );

    List<String> result = ReflectionTestUtils.invokeMethod(
        masterDataService,
        "getTypeRestriction",
        options,
        "VS99"
    );

    assertEquals(List.of(), result);
  }

  @Test
  void getCountryByIsoCode_throwsWhenNoCountriesFound() {
    when(countryService.findByIsoCountryCode("XX"))
            .thenReturn(Collections.emptyList());

    var exception = assertThrows(EntityNotFoundException.class, () ->
            ReflectionTestUtils.invokeMethod(masterDataService, "getCountryByIsoCode", "XX"));
    assertEquals("No country found for ISO code: XX entity not found", exception.getMessage());
  }

  @Test
  void getCountryByIsoCode_germanyReturnsDeMarketCode() {
    var de = Country.builder().countryCode(DE_MARKET_CODE).isoCountryCode(GERMANY_ISO_CODE).build();
    var afab = Country.builder().countryCode(DE_MARKET_CODE_AFAB).isoCountryCode(GERMANY_ISO_CODE).build();
    when(countryService.findByIsoCountryCode(GERMANY_ISO_CODE))
            .thenReturn(List.of(afab, de));

    Country result = ReflectionTestUtils.invokeMethod(
            masterDataService, "getCountryByIsoCode", GERMANY_ISO_CODE);

    assertEquals(DE_MARKET_CODE, result.getCountryCode());
  }

  @Test
  void getCountryByIsoCode_germanyFallsBackToAfaB() {
    var afab = Country.builder().countryCode(DE_MARKET_CODE_AFAB).isoCountryCode(GERMANY_ISO_CODE).build();
    when(countryService.findByIsoCountryCode(GERMANY_ISO_CODE))
            .thenReturn(List.of(afab));

    Country result = ReflectionTestUtils.invokeMethod(
            masterDataService, "getCountryByIsoCode", GERMANY_ISO_CODE);

    assertEquals(DE_MARKET_CODE_AFAB, result.getCountryCode());
  }

  @Test
  void getCountryByIsoCode_nonGermanyReturnsFirst() {
    var first = Country.builder().countryCode("FR").isoCountryCode("FR").build();
    var second = Country.builder().countryCode("FR2").isoCountryCode("FR").build();
    when(countryService.findByIsoCountryCode("FR"))
            .thenReturn(List.of(first, second));

    Country result = ReflectionTestUtils.invokeMethod(
            masterDataService, "getCountryByIsoCode", "FR");

    assertEquals(first.getCountryCode(), result.getCountryCode());
  }

  @Test
  void getOnlineCodeConfiguration_createsSessionAndReturnsId() {
    var brand = buildBrandWithOrgLevel(OrganizationLevel.DE, "DE");
    var options = List.of(
        selectableOption(SR1, "A1"),
        selectableOption(SR1, "B1")
    );
    var onlineCode = "ONL123";
    var configurationDate = LocalDate.of(2025, 1, 10);
    var pricingDate = LocalDate.of(2025, 1, 11);
    var vehicleId = "BASE__BM123_NST1";
    var onlineConfig = buildOnlineCodeConfiguration(
        "DE-DE",
        "en",
        VS20,
        vehicleId,
        options,
        configurationDate,
        pricingDate,
        1000.0,
        "EUR"
    );
    var country = Country.builder()
        .countryCode(DE_MARKET_CODE)
        .isoCountryCode(GERMANY_ISO_CODE)
        .countryName("Germany")
        .build();

    when(brandService.findById(BRAND_ID)).thenReturn(brand);
    when(ccsService.getOnlineCodeConfiguration(onlineCode)).thenReturn(onlineConfig);
    when(countryService.findByIsoCountryCode(GERMANY_ISO_CODE)).thenReturn(List.of(country));
    when(sessionRepository.save(any(Session.class))).thenAnswer(invocation -> {
      Session session = invocation.getArgument(0);
      session.setId(555L);
      return session;
    });

    var result = masterDataService.getOnlineCodeConfiguration(onlineCode, BRAND_ID);

    assertEquals(555L, result);

    ArgumentCaptor<Session> sessionCaptor = ArgumentCaptor.forClass(Session.class);
    verify(sessionRepository).save(sessionCaptor.capture());
    var saved = sessionCaptor.getValue();
    assertEquals(onlineCode, saved.getOnlineCode());
    assertEquals(brand, saved.getBrand());
    assertEquals("en", saved.getDataLanguage());
    assertEquals(VS20, saved.getRange());
    assertEquals("BM123", saved.getBaumuster());
    assertEquals("NST1", saved.getNst());
    assertEquals(List.of("A1", "B1"), saved.getTypeRestrictions());
    assertEquals(country, saved.getCountry());
    assertEquals(1, saved.getTargetCountry().size());
    assertEquals(DE_MARKET_CODE, saved.getTargetCountry().get(0).getCountryCode());
    assertEquals(1000.0, saved.getBaseVehiclePrice());
    assertEquals("EUR", saved.getCurrency());
    assertTrue(saved.isLoadedByOnlinecode());
    assertEquals(configurationDate, saved.getConfigurationDate());
    assertEquals(pricingDate, saved.getPricingDate());
  }

  @Test
  void getOnlineCodeConfiguration_throwsWhenMarketMismatch() {
    var brand = buildBrandWithOrgLevel(OrganizationLevel.GB, "GB");
    var onlineCode = "ONL999";
    var onlineConfig = buildOnlineCodeConfiguration(
        "DE-DE",
        "en",
        VS20,
        "BASE__BM123_NST1",
        List.of(selectableOption(SR1, "A1")),
        LocalDate.of(2025, 2, 1),
        LocalDate.of(2025, 2, 2),
        900.0,
        "EUR"
    );

    when(brandService.findById(BRAND_ID)).thenReturn(brand);
    when(ccsService.getOnlineCodeConfiguration(onlineCode)).thenReturn(onlineConfig);

    assertThrows(AccessDeniedException.class,
        () -> masterDataService.getOnlineCodeConfiguration(onlineCode, BRAND_ID));
    verify(sessionRepository, never()).save(any(Session.class));
  }

  private VehicleConfigDto buildOnlineCodeConfiguration(
      String country,
      String language,
      String range,
      String vehicleId,
      List<SelectableOptionCodeDto> options,
      LocalDate configurationDate,
      LocalDate pricingDate,
      double netPrice,
      String currency) {
    return VehicleConfigDto.builder()
        .context(ContextDto.builder()
            .market(MarketDto.builder()
                .country(country)
                .language(language)
                .build())
            .configurationDate(configurationDate)
            .pricingDate(pricingDate)
            .build())
        .productStructure(ProductStructureDto.builder().name(range).build())
        .vehicleId(vehicleId)
        .name("SalesRef")
        .basePrice(BasePriceDto.builder().netPrice(netPrice).currency(currency).build())
        .vehicleComponents(options)
        .build();
  }

  private Brand buildBrandWithOrgLevel(OrganizationLevel level, String targetMarket) {
    var org = Organization.builder()
        .organizationLevel(level)
        .country(Country.builder().countryCode(DE_MARKET_CODE).isoCountryCode(GERMANY_ISO_CODE).build())
        .build();

    return Brand.builder()
        .id(BRAND_ID)
        .name("TestBrand")
        .customerNumber("CUST1")
        .organizationCode("ORG1")
        .targetMarket(targetMarket)
        .afabAreaCode(1)
        .legalName("Legal")
        .planDeliveryLeadTimeWeek(1)
        .organization(org)
        .build();
  }

  private SelectableOptionCodeDto selectableOption(String salesReference, String code) {
    return SelectableOptionCodeDto.builder()
        .salesReference(salesReference)
        .code(code)
        .build();
  }

  @Test
  void findByPortfolioIdAndBrandIdAndActiveTest_Found() {
    var masterData = masterDataMock();
    when(repository.findByPortfolioIdAndBrandIdAndActive(ID, BRAND_ID, ACTIVE))
            .thenReturn(Optional.of(masterData));

    var response = masterDataService.findByPortfolioIdAndBrandIdAndActive(ID, BRAND_ID, ACTIVE);

    assertEquals(masterData.getBaumuster(), response.getBaumuster());
  }

  @Test
  void findByPortfolioIdAndBrandIdAndActiveTest_NotFound() {
    when(repository.findByPortfolioIdAndBrandIdAndActive(ID, BRAND_ID, ACTIVE))
            .thenReturn(Optional.empty());

    var exception = assertThrows(EntityNotFoundException.class, () ->
            masterDataService.findByPortfolioIdAndBrandIdAndActive(ID, BRAND_ID, ACTIVE));
    assertEquals(ID + " portfolio entity not found", exception.getMessage());
  }

 @Test
  void findByPortfolioIdAndBrandIdAndActiveAndTypeTest() {
    var masterData = masterDataMock();
    when(repository.findByPortfolioIdAndBrandIdAndActiveAndType(
            ID, BRAND_ID, ACTIVE, MasterDataType.SALES_TYPES.getTypeId()))
            .thenReturn(masterData);

    var response = masterDataService.findByPortfolioIdAndBrandIdAndActiveAndType(
            ID, BRAND_ID, ACTIVE, MasterDataType.SALES_TYPES.getTypeId());

    assertEquals(masterData.getBaumuster(), response.getBaumuster());
  }
 
 // ==================== UPDATE PORTFOLIOS METHOD TESTS ====================

 @Test
 void testUpdatePortfolios_SinglePrefix() {
   // Given: Single baumuster prefix (no comma)
   var brand = getActiveBrandBrand();
   var deliveryLoc4Digit = DeliveryLocation.builder()
           .id(1L)
           .baumuster("9076")
           .name("Generic Location")
           .tosKey("TOS-GEN")
           .active(true)
           .brand(brand)
           .build();

   var deliveryLoc6Digit = DeliveryLocation.builder()
           .id(2L)
           .baumuster("907643")
           .name("Specific Location")
           .tosKey("TOS-SPEC")
           .active(true)
           .brand(brand)
           .build();

   var portfolio1 = MasterData.builder()
           .id(1L)
           .baumuster("907643132")
           .brand(brand)
           .nst("NST1")
           .customerModelName("Model1")
           .portfolioId(1001L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   var portfolio2 = MasterData.builder()
           .id(2L)
           .baumuster("907655555")
           .brand(brand)
           .nst("NST2")
           .customerModelName("Model2")
           .portfolioId(1002L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "9076"))
           .thenReturn(List.of(portfolio1, portfolio2));
   when(repository.saveAll(any())).thenReturn(List.of());

   // When: Call updatePortfolios with single prefix
   masterDataService.updatePortfolios("9076", List.of(deliveryLoc6Digit, deliveryLoc4Digit), BRAND_ID);

   // Then: Portfolios should be processed
   verify(repository, times(1)).findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "9076");
   verify(repository, atLeastOnce()).saveAll(any());
 }

 @Test
 void testUpdatePortfolios_DualPrefix_WithComma() {
   // Given: Two baumuster prefixes separated by comma (9076,4477)
   var brand = getActiveBrandBrand();
   var deliveryLoc9076 = DeliveryLocation.builder()
           .id(1L)
           .baumuster("9076")
           .name("Generic 9076")
           .tosKey("TOS-9076")
           .active(true)
           .brand(brand)
           .build();

   var deliveryLoc4477 = DeliveryLocation.builder()
           .id(2L)
           .baumuster("4477")
           .name("Generic 4477")
           .tosKey("TOS-4477")
           .active(true)
           .brand(brand)
           .build();

   var portfolio9076 = MasterData.builder()
           .id(1L)
           .baumuster("907643132")
           .brand(brand)
           .nst("NST1")
           .customerModelName("Model1")
           .portfolioId(1001L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   var portfolio4477 = MasterData.builder()
           .id(2L)
           .baumuster("44771234")
           .brand(brand)
           .nst("NST2")
           .customerModelName("Model2")
           .portfolioId(1002L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   when(repository.findAllByBrandIdAndBaumusterStartingWithTwoPrefixes(BRAND_ID, "9076", "4477"))
           .thenReturn(List.of(portfolio9076, portfolio4477));
   when(repository.saveAll(any())).thenReturn(List.of());

   // When: Call updatePortfolios with comma-separated prefixes
   masterDataService.updatePortfolios("9076,4477", List.of(deliveryLoc9076, deliveryLoc4477), BRAND_ID);

   // Then: Should call the dual prefix repository method
   verify(repository, times(1)).findAllByBrandIdAndBaumusterStartingWithTwoPrefixes(BRAND_ID, "9076", "4477");
   verify(repository, atLeastOnce()).saveAll(any());
 }

 @Test
 void testUpdatePortfolios_MatchingPortfoliosGetDeliveryLocation() {
   // Given: Portfolios that match delivery location baumusters should get assigned
   var brand = getActiveBrandBrand();
   var deliveryLocExact = DeliveryLocation.builder()
           .id(1L)
           .baumuster("907643132")
           .name("Exact Match")
           .tosKey("TOS-EXACT")
           .active(true)
           .brand(brand)
           .build();

   var deliveryLocGeneric = DeliveryLocation.builder()
           .id(2L)
           .baumuster("9076")
           .name("Generic")
           .tosKey("TOS-GEN")
           .active(true)
           .brand(brand)
           .build();

   var portfolioExact = MasterData.builder()
           .id(1L)
           .baumuster("907643132")
           .brand(brand)
           .nst("NST1")
           .customerModelName("Model1")
           .portfolioId(1001L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   var portfolioOther = MasterData.builder()
           .id(2L)
           .baumuster("907655555")
           .brand(brand)
           .nst("NST2")
           .customerModelName("Model2")
           .portfolioId(1002L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "9076"))
           .thenReturn(List.of(portfolioExact, portfolioOther));
   when(repository.saveAll(any())).thenReturn(List.of());

   // When: Delivery locations sorted DESC by length
   masterDataService.updatePortfolios("9076", List.of(deliveryLocExact, deliveryLocGeneric), BRAND_ID);

   // Then: Exact match portfolio gets exact delivery location
   assertEquals(deliveryLocExact, portfolioExact.getDeliveryLocation());
   assertEquals(deliveryLocGeneric, portfolioOther.getDeliveryLocation());
 }

 @Test
 void testUpdatePortfolios_NonMatchingPortfoliosGetNull() {
   // Given: Portfolios that don't match any delivery location should get null
   var brand = getActiveBrandBrand();
   var deliveryLoc9076 = DeliveryLocation.builder()
           .id(1L)
           .baumuster("9076")
           .name("Generic 9076")
           .tosKey("TOS-9076")
           .active(true)
           .brand(brand)
           .build();

   var portfolio9076 = MasterData.builder()
           .id(1L)
           .baumuster("907643132")
           .brand(brand)
           .nst("NST1")
           .customerModelName("Model1")
           .portfolioId(1001L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   var portfolioNoMatch = MasterData.builder()
           .id(2L)
           .baumuster("88881234")
           .brand(brand)
           .nst("NST2")
           .customerModelName("Model2")
           .portfolioId(1002L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "9076"))
           .thenReturn(List.of(portfolio9076, portfolioNoMatch));
   when(repository.saveAll(any())).thenAnswer(invocation -> {
     List<MasterData> portfolios = invocation.getArgument(0);
     return portfolios;
   });

   // When: Call updatePortfolios
   masterDataService.updatePortfolios("9076", List.of(deliveryLoc9076), BRAND_ID);

   // Then: Matching portfolio gets delivery location, non-matching gets null
   assertEquals(deliveryLoc9076, portfolio9076.getDeliveryLocation());
   assertNull(portfolioNoMatch.getDeliveryLocation());
   verify(repository, atLeastOnce()).saveAll(any());
 }

 @Test
 void testUpdatePortfolios_EmptyDeliveryLocationList() {
   // Given: Empty delivery location list
   var brand = getActiveBrandBrand();
   var portfolio = MasterData.builder()
           .id(1L)
           .baumuster("907643132")
           .brand(brand)
           .nst("NST1")
           .customerModelName("Model1")
           .portfolioId(1001L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "9076"))
           .thenReturn(List.of(portfolio));
   when(repository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

   // When: Call updatePortfolios with empty delivery location list
   masterDataService.updatePortfolios("9076", List.of(), BRAND_ID);

   // Then: Portfolio should get null delivery location
   assertNull(portfolio.getDeliveryLocation());
   verify(repository, times(1)).saveAll(any());
 }

 @Test
 void testUpdatePortfolios_EmptyPortfolioList() {
   // Given: Empty portfolio list from repository
   var brand = getActiveBrandBrand();
   var deliveryLoc = DeliveryLocation.builder()
           .id(1L)
           .baumuster("9076")
           .name("Generic")
           .tosKey("TOS-GEN")
           .active(true)
           .brand(brand)
           .build();

   when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "9076"))
           .thenReturn(List.of());

   // When: Call updatePortfolios with empty portfolio list
   masterDataService.updatePortfolios("9076", List.of(deliveryLoc), BRAND_ID);

   // Then: No save should be called
   verify(repository, never()).saveAll(any());
 }

 @Test
 void testUpdatePortfolios_NullBaumusterInDeliveryLocation() {
   // Given: Delivery location with null baumuster should be ignored
   var brand = getActiveBrandBrand();
   var validDeliveryLoc = DeliveryLocation.builder()
           .id(1L)
           .baumuster("9076")
           .name("Valid Location")
           .tosKey("TOS-VALID")
           .active(true)
           .brand(brand)
           .build();

   var nullBaumusterDeliveryLoc = DeliveryLocation.builder()
           .id(2L)
           .baumuster(null)
           .name("Null Baumuster")
           .tosKey("TOS-NULL")
           .active(true)
           .brand(brand)
           .build();

   var portfolio = MasterData.builder()
           .id(1L)
           .baumuster("907643132")
           .brand(brand)
           .nst("NST1")
           .customerModelName("Model1")
           .portfolioId(1001L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "9076"))
           .thenReturn(List.of(portfolio));
   when(repository.saveAll(any())).thenReturn(List.of());

   // When: Call with both valid and null baumuster delivery locations
   masterDataService.updatePortfolios("9076", List.of(nullBaumusterDeliveryLoc, validDeliveryLoc), BRAND_ID);

   // Then: Portfolio should only get valid delivery location
   assertEquals(validDeliveryLoc, portfolio.getDeliveryLocation());
 }

 @Test
 void testUpdatePortfolios_NullBaumusterInPortfolio() {
   // Given: Portfolio with null baumuster should be skipped
   var brand = getActiveBrandBrand();
   var deliveryLoc = DeliveryLocation.builder()
           .id(1L)
           .baumuster("9076")
           .name("Valid Location")
           .tosKey("TOS-VALID")
           .active(true)
           .brand(brand)
           .build();

   var validPortfolio = MasterData.builder()
           .id(1L)
           .baumuster("907643132")
           .brand(brand)
           .nst("NST1")
           .customerModelName("Model1")
           .portfolioId(1001L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   var nullBaumusterPortfolio = MasterData.builder()
           .id(2L)
           .baumuster(null)
           .brand(brand)
           .nst("NST2")
           .customerModelName("Model2")
           .portfolioId(1002L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "9076"))
           .thenReturn(List.of(validPortfolio, nullBaumusterPortfolio));
   when(repository.saveAll(any())).thenReturn(List.of());

   // When: Call updatePortfolios
   masterDataService.updatePortfolios("9076", List.of(deliveryLoc), BRAND_ID);

   // Then: Valid portfolio gets delivery location, null one is skipped
   assertEquals(deliveryLoc, validPortfolio.getDeliveryLocation());
   assertNull(nullBaumusterPortfolio.getDeliveryLocation());
 }

 @Test
 void testUpdatePortfolios_MultipleDeliveryLocations_SortedByLength() {
   // Given: Multiple delivery locations with different specificity levels
   var brand = getActiveBrandBrand();
   var deliveryLoc4Digit = DeliveryLocation.builder()
           .id(1L)
           .baumuster("9076")
           .name("Generic 4-digit")
           .tosKey("TOS-4")
           .active(true)
           .brand(brand)
           .build();

   var deliveryLoc6Digit = DeliveryLocation.builder()
           .id(2L)
           .baumuster("907643")
           .name("Specific 6-digit")
           .tosKey("TOS-6")
           .active(true)
           .brand(brand)
           .build();

   var deliveryLoc8Digit = DeliveryLocation.builder()
           .id(3L)
           .baumuster("90764313")
           .name("Very Specific 8-digit")
           .tosKey("TOS-8")
           .active(true)
           .brand(brand)
           .build();

   var portfolio1 = MasterData.builder()
           .id(1L)
           .baumuster("907643132")
           .brand(brand)
           .nst("NST1")
           .customerModelName("Model1")
           .portfolioId(1001L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   var portfolio2 = MasterData.builder()
           .id(2L)
           .baumuster("907655555")
           .brand(brand)
           .nst("NST2")
           .customerModelName("Model2")
           .portfolioId(1002L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   when(repository.findAllByBrandIdAndBaumusterStartingWith(BRAND_ID, "9076"))
           .thenReturn(List.of(portfolio1, portfolio2));
   when(repository.saveAll(any())).thenReturn(List.of());

   // When: Call with delivery locations (will be processed by length DESC)
   masterDataService.updatePortfolios("9076",
           List.of(deliveryLoc8Digit, deliveryLoc6Digit, deliveryLoc4Digit), BRAND_ID);

   // Then: Portfolios should get most specific matching delivery location
   // portfolio1 (907643132) should match deliveryLoc8Digit (90764313) first
   // portfolio2 (907655555) should match deliveryLoc4Digit (9076) as it doesn't match 8 or 6 digit
   verify(repository, atLeastOnce()).saveAll(any());
 }

 @Test
 void testUpdatePortfolios_DualPrefix_BothPrefixesProcessed() {
   // Given: Dual prefix scenario with portfolios from both series
   var brand = getActiveBrandBrand();
   var deliveryLoc9076Generic = DeliveryLocation.builder()
           .id(1L)
           .baumuster("9076")
           .name("Generic 9076")
           .tosKey("TOS-9076-GEN")
           .active(true)
           .brand(brand)
           .build();

   var deliveryLoc9076Specific = DeliveryLocation.builder()
           .id(2L)
           .baumuster("907643")
           .name("Specific 9076")
           .tosKey("TOS-9076-SPEC")
           .active(true)
           .brand(brand)
           .build();

   var deliveryLoc4477 = DeliveryLocation.builder()
           .id(3L)
           .baumuster("4477")
           .name("Generic 4477")
           .tosKey("TOS-4477")
           .active(true)
           .brand(brand)
           .build();

   var portfolio9076Match = MasterData.builder()
           .id(1L)
           .baumuster("907643132")
           .brand(brand)
           .nst("NST1")
           .customerModelName("Model1")
           .portfolioId(1001L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   var portfolio4477Match = MasterData.builder()
           .id(2L)
           .baumuster("44771234")
           .brand(brand)
           .nst("NST2")
           .customerModelName("Model2")
           .portfolioId(1002L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   var portfolioNoMatch = MasterData.builder()
           .id(3L)
           .baumuster("88881234")
           .brand(brand)
           .nst("NST3")
           .customerModelName("Model3")
           .portfolioId(1003L)
           .type(1)
           .validFrom(LocalDate.now())
           .validTo(LocalDate.now().plusDays(30))
           .configuration(Configuration.builder().build())
           .country(Country.builder().isoCountryCode("DE").build())
           .build();

   when(repository.findAllByBrandIdAndBaumusterStartingWithTwoPrefixes(BRAND_ID, "9076", "4477"))
           .thenReturn(List.of(portfolio9076Match, portfolio4477Match, portfolioNoMatch));
   when(repository.saveAll(any())).thenReturn(List.of());

   // When: Call with comma-separated prefixes
   masterDataService.updatePortfolios("9076,4477",
           List.of(deliveryLoc9076Specific, deliveryLoc9076Generic, deliveryLoc4477), BRAND_ID);

   // Then: Each portfolio should get appropriate delivery location
   assertEquals(deliveryLoc9076Specific, portfolio9076Match.getDeliveryLocation());
   assertEquals(deliveryLoc4477, portfolio4477Match.getDeliveryLocation());
   assertNull(portfolioNoMatch.getDeliveryLocation());
   verify(repository, atLeastOnce()).saveAll(any());
 }
}
