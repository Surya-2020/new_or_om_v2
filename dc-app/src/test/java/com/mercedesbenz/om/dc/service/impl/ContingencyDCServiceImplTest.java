package com.mercedesbenz.om.dc.service.impl;

import com.mercedesbenz.om.common.dto.Model;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.TechnicalConfigurationDto;
import com.mercedesbenz.om.common.dto.contingency.*;
import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.kafka.producer.BaseKafkaProducer;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty;
import com.mercedesbenz.om.common.mapper.ContingencyMapper;
import com.mercedesbenz.om.common.repository.BrandRepository;
import com.mercedesbenz.om.common.repository.ContingencyDataRepository;
import com.mercedesbenz.om.common.repository.MasterDataRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.ModelService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.validator.ContingencyDtoValidator;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;
import org.springframework.validation.FieldError;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.mercedesbenz.om.common.util.OmConstants.GB_MARKET_CODE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContingencyDCServiceImplTest {
  @Mock
  private KafkaProperty kafkaProperty;
  @Mock
  private BaseKafkaProducer baseKafkaProducer;
  @Mock
  private OrderRepository orderRepository;
  @Mock
  private OrderService orderService;
  @Mock
  private MasterDataRepository masterDataRepository;
  @Mock
  private BrandRepository brandRepository;
  @Mock
  private ContingencyDataRepository contingencyDataRepository;
  @Mock
  private ModelService modelService;
  @Mock
  private CcsService ccsService;
  @Mock
  private CountryService countryService;
  @Mock
  private ContingencyDtoValidator contingencyDtoValidator;
  @InjectMocks
  private ContingencyDCServiceImpl contingencyService;
  private static final Long ID = 1L;
  private static final String FLEET_ACC_NO = "FLEET_ACC_NO";
  private static final String DEAL_NUM = "A100";
  private static final String ERROR_MSG = "Error msg";
  private static final String TOPIC = "Topic";
  private static final String COMMISSION_NUM = "986475834";
  private static final String RANGE = "VS01";
  private static final String SRN = "SRN0";
  private static final List<String> TYPE_REST = List.of("XMW");
  private static final boolean ACTIVE = true;

  @Test
  void processContingencyData_Test_HasValidationErrors() {
    var contingencyDto = getContingencyDto();

    var beanMock = mock(BeanPropertyBindingResult.class);
    var recordMetadataMock = mock(RecordMetadata.class);
    var produceMock = mock(KafkaProperty.Produce.class);
    var contingencyMock = mock(KafkaProperty.Produce.Contingency.class);

    doNothing().when(contingencyDtoValidator)
                    .validate(eq(contingencyDto), any(Errors.class));

    var spyService = spy(contingencyService);
    doReturn(beanMock).when(spyService).getValidationResult(contingencyDto);

    when(beanMock.hasErrors()).thenReturn(true);
    when(beanMock.getFieldErrors()).thenReturn(List.of(new FieldError("", "", ERROR_MSG)));
    
    when(baseKafkaProducer.produce(
            any(ContingencyReplyDto.class), anyString(), isNull(), anyMap())
    ).thenReturn(recordMetadataMock);
    when(kafkaProperty.produce()).thenReturn(produceMock);
    when(produceMock.contingency()).thenReturn(contingencyMock);
    when(contingencyMock.topic()).thenReturn(TOPIC);

    when(contingencyDataRepository.save(ContingencyMapper.INSTANCE.toModel(contingencyDto)))
            .thenReturn(getContingencyData());

    spyService.process(contingencyDto);

    var replyCaptor = forClass(ContingencyReplyDto.class);
    var topicCaptor = forClass(String.class);
    verify(baseKafkaProducer, times(1))
            .produce(replyCaptor.capture(), topicCaptor.capture(), isNull(), anyMap());

    assertEquals(DEAL_NUM, replyCaptor.getValue().getPayload().getDealNumber());
    assertEquals(ERROR_MSG, replyCaptor.getValue().getErrors().get(0).getMessage());
    assertEquals(TOPIC, topicCaptor.getValue());
  }

  @Test
  void processContingencyData_Test_MatrixFleetCodeUnknown() {
    var contingencyDto = getContingencyDto();

    var beanMock = mock(BeanPropertyBindingResult.class);
    var recordMetadataMock = mock(RecordMetadata.class);
    var produceMock = mock(KafkaProperty.Produce.class);
    var contingencyMock = mock(KafkaProperty.Produce.Contingency.class);

    doNothing().when(contingencyDtoValidator)
            .validate(eq(contingencyDto), any(Errors.class));

    var spyService = spy(contingencyService);
    doReturn(beanMock).when(spyService).getValidationResult(contingencyDto);

    when(beanMock.hasErrors()).thenReturn(false);
    when(brandRepository.findByMatrixFleetCode(FLEET_ACC_NO))
            .thenReturn(Optional.empty());

    when(baseKafkaProducer.produce(
            any(ContingencyReplyDto.class), anyString(), isNull(), anyMap())
    ).thenReturn(recordMetadataMock);
    when(kafkaProperty.produce()).thenReturn(produceMock);
    when(produceMock.contingency()).thenReturn(contingencyMock);
    when(contingencyMock.topic()).thenReturn(TOPIC);

    spyService.process(contingencyDto);

    var replyCaptor = forClass(ContingencyReplyDto.class);
    var topicCaptor = forClass(String.class);
    verify(baseKafkaProducer, times(1))
            .produce(replyCaptor.capture(), topicCaptor.capture(), isNull(), anyMap());

    assertEquals(DEAL_NUM, replyCaptor.getValue().getPayload().getDealNumber());
    assertEquals("Matrix fleet code is unknown.", replyCaptor.getValue().getErrors().get(0).getMessage());
    assertEquals(TOPIC, topicCaptor.getValue());
  }

  @Test
  void processContingencyData_Test_MasterDataDuplicateExists() {
    var contingencyDto = getContingencyDto();

    var beanMock = mock(BeanPropertyBindingResult.class);
    var recordMetadataMock = mock(RecordMetadata.class);
    var produceMock = mock(KafkaProperty.Produce.class);
    var contingencyMock = mock(KafkaProperty.Produce.Contingency.class);

    doNothing().when(contingencyDtoValidator)
            .validate(eq(contingencyDto), any(Errors.class));

    var spyService = spy(contingencyService);
    doReturn(beanMock).when(spyService).getValidationResult(contingencyDto);

    when(beanMock.hasErrors()).thenReturn(false);
    when(brandRepository.findByMatrixFleetCode(FLEET_ACC_NO))
            .thenReturn(Optional.of(getBrand()));
    when(masterDataRepository.existsByDealNumberAndActive(DEAL_NUM, ACTIVE))
            .thenReturn(true);

    when(baseKafkaProducer.produce(
            any(ContingencyReplyDto.class), anyString(), isNull(), anyMap())
    ).thenReturn(recordMetadataMock);
    when(kafkaProperty.produce()).thenReturn(produceMock);
    when(produceMock.contingency()).thenReturn(contingencyMock);
    when(contingencyMock.topic()).thenReturn(TOPIC);

    when(contingencyDataRepository.save(ContingencyMapper.INSTANCE.toModel(contingencyDto)))
            .thenReturn(getContingencyData());

    spyService.process(contingencyDto);

    var replyCaptor = forClass(ContingencyReplyDto.class);
    var topicCaptor = forClass(String.class);
    verify(baseKafkaProducer, times(1))
            .produce(replyCaptor.capture(), topicCaptor.capture(), isNull(), anyMap());

    assertEquals(DEAL_NUM, replyCaptor.getValue().getPayload().getDealNumber());
    assertEquals("Duplicate Deal Number detected and ignored. Deal ID: " + DEAL_NUM,
            replyCaptor.getValue().getErrors().get(0).getMessage());
    assertEquals(TOPIC, topicCaptor.getValue());
  }

  @Test
  void processContingencyData_Test_OrdersNotFound() {
    var contingencyDto = getContingencyDto();

    var beanMock = mock(BeanPropertyBindingResult.class);
    var recordMetadataMock = mock(RecordMetadata.class);
    var produceMock = mock(KafkaProperty.Produce.class);
    var contingencyMock = mock(KafkaProperty.Produce.Contingency.class);

    doNothing().when(contingencyDtoValidator)
            .validate(eq(contingencyDto), any(Errors.class));

    var spyService = spy(contingencyService);
    doReturn(beanMock).when(spyService).getValidationResult(contingencyDto);

    when(beanMock.hasErrors()).thenReturn(false);
    var brand = getBrand();
    when(brandRepository.findByMatrixFleetCode(FLEET_ACC_NO))
            .thenReturn(Optional.of(brand));
    when(masterDataRepository.existsByDealNumberAndActive(DEAL_NUM, ACTIVE))
            .thenReturn(false);
    when(orderRepository.findAllByNumberInAndActiveAndBrandId(List.of("986475834"), ACTIVE, brand.getId()))
            .thenReturn(new ArrayList<>());

    when(baseKafkaProducer.produce(
            any(ContingencyReplyDto.class), anyString(), isNull(), anyMap())
    ).thenReturn(recordMetadataMock);
    when(kafkaProperty.produce()).thenReturn(produceMock);
    when(produceMock.contingency()).thenReturn(contingencyMock);
    when(contingencyMock.topic()).thenReturn(TOPIC);

    spyService.process(contingencyDto);

    var replyCaptor = forClass(ContingencyReplyDto.class);
    var topicCaptor = forClass(String.class);
    verify(baseKafkaProducer, times(1))
            .produce(replyCaptor.capture(), topicCaptor.capture(), isNull(), anyMap());

    assertEquals(DEAL_NUM, replyCaptor.getValue().getPayload().getDealNumber());
    assertEquals("No commission number(s) assigned to the deal exist(s) in OR. Please verify the deal.",
            replyCaptor.getValue().getErrors().get(0).getMessage());
    assertEquals(TOPIC, topicCaptor.getValue());
  }

  @Test
  void processContingencyData_Test_OrdersFound_DisjunctionExists() {
    var contingencyDto = getContingencyDto();
    var wrongAllocationComms = "Test";
    contingencyDto.setAllocations(List.of(
            new AllocationsDto(wrongAllocationComms, "ACC_NO")
    ));

    var beanMock = mock(BeanPropertyBindingResult.class);
    var recordMetadataMock = mock(RecordMetadata.class);
    var produceMock = mock(KafkaProperty.Produce.class);
    var contingencyMock = mock(KafkaProperty.Produce.Contingency.class);

    doNothing().when(contingencyDtoValidator)
            .validate(eq(contingencyDto), any(Errors.class));

    var spyService = spy(contingencyService);
    doReturn(beanMock).when(spyService).getValidationResult(contingencyDto);

    when(beanMock.hasErrors()).thenReturn(false);
    var brand = getBrand();
    when(brandRepository.findByMatrixFleetCode(FLEET_ACC_NO))
            .thenReturn(Optional.of(brand));
    when(masterDataRepository.existsByDealNumberAndActive(DEAL_NUM, ACTIVE))
            .thenReturn(false);
    when(orderRepository.findAllByNumberInAndActiveAndBrandId(List.of(wrongAllocationComms), ACTIVE, brand.getId()))
            .thenReturn(List.of(getOrder()));

    when(baseKafkaProducer.produce(
            any(ContingencyReplyDto.class), anyString(), isNull(), anyMap())
    ).thenReturn(recordMetadataMock);
    when(kafkaProperty.produce()).thenReturn(produceMock);
    when(produceMock.contingency()).thenReturn(contingencyMock);
    when(contingencyMock.topic()).thenReturn(TOPIC);

    spyService.process(contingencyDto);

    var replyCaptor = forClass(ContingencyReplyDto.class);
    var topicCaptor = forClass(String.class);
    verify(baseKafkaProducer, times(1))
            .produce(replyCaptor.capture(), topicCaptor.capture(), isNull(), anyMap());

    assertEquals(DEAL_NUM, replyCaptor.getValue().getPayload().getDealNumber());
    assertEquals("Not all commission number(s) assigned to the deal exist(s) in OR. Please verify the deal.",
            replyCaptor.getValue().getErrors().get(0).getMessage());
    assertEquals(TOPIC, topicCaptor.getValue());
  }

  @Test
  void processContingencyData_Test_GenericException() {
    var contingencyDto = getContingencyDto();
    var recordMetadataMock = mock(RecordMetadata.class);
    var produceMock = mock(KafkaProperty.Produce.class);
    var contingencyMock = mock(KafkaProperty.Produce.Contingency.class);

    doThrow(NullPointerException.class).when(contingencyDtoValidator)
                    .validate(eq(contingencyDto), any(Errors.class));

    when(baseKafkaProducer.produce(
            any(ContingencyReplyDto.class), anyString(), isNull(), anyMap())
    ).thenReturn(recordMetadataMock);
    when(kafkaProperty.produce()).thenReturn(produceMock);
    when(produceMock.contingency()).thenReturn(contingencyMock);
    when(contingencyMock.topic()).thenReturn(TOPIC);

    when(contingencyDataRepository.save(ContingencyMapper.INSTANCE.toModel(contingencyDto)))
            .thenReturn(getContingencyData());

    contingencyService.process(contingencyDto);

    var replyCaptor = forClass(ContingencyReplyDto.class);
    var topicCaptor = forClass(String.class);
    verify(baseKafkaProducer, times(1))
            .produce(replyCaptor.capture(), topicCaptor.capture(), isNull(), anyMap());

    assertEquals(DEAL_NUM, replyCaptor.getValue().getPayload().getDealNumber());
    assertEquals("An unspecified error occurred.",
            replyCaptor.getValue().getErrors().get(0).getMessage());
    assertEquals(TOPIC, topicCaptor.getValue());
  }

  @Test
  void processContingencyDataList_Test_ConfigDiscrepancyFound() {
    var contingencyDto = getContingencyDto();
    var contingencyDtoList = List.of(contingencyDto);

    var beanMock = mock(BeanPropertyBindingResult.class);
    var recordMetadataMock = mock(RecordMetadata.class);
    var produceMock = mock(KafkaProperty.Produce.class);
    var contingencyMock = mock(KafkaProperty.Produce.Contingency.class);
    var technicalConfigurationDtoMock = mock(TechnicalConfigurationDto.class);
    var selectableConfigurationDtoMock = mock(SelectableConfigurationDto.class);
    var selectableOptionCodeListMock = List.of(
            SelectableOptionCodeDto.builder()
                    .code("MT")
                    .codeType("0")
                    .build()
    );
    var countryMock = mock(Country.class);
    var vehicleConfigDtoMock = mock(VehicleConfigDto.class);

    doNothing().when(contingencyDtoValidator)
            .validate(eq(contingencyDto), any(Errors.class));

    var spyService = spy(contingencyService);
    doReturn(beanMock).when(spyService).getValidationResult(contingencyDto);

    when(beanMock.hasErrors()).thenReturn(false);
    var brand = getBrand();
    when(brandRepository.findByMatrixFleetCode(FLEET_ACC_NO))
            .thenReturn(Optional.of(brand));
    when(masterDataRepository.existsByDealNumberAndActive(DEAL_NUM, ACTIVE))
            .thenReturn(false);
    var order = getOrder();
    var ordersList = List.of(order);
    when(orderRepository.findAllByNumberInAndActiveAndBrandId(List.of(COMMISSION_NUM), ACTIVE, brand.getId()))
            .thenReturn(ordersList);
    when(orderService.setStatusAndSave(anyList()))
            .thenReturn(ordersList);

    var baumuster = contingencyDto.getBaumuster();
    var nst = contingencyDto.getNst();
    var model = baumuster + "_" + nst;
    var context = contingencyDto.getContext();
    var configurationDate = context.getConfigurationDate();
    var pricingDate = context.getPricingDate();
    var marketId = context.getMarket().getMarketId();
    var today = LocalDate.now();
    when(ccsService.getTechnicalConfig(model, configurationDate, pricingDate, marketId))
            .thenReturn(technicalConfigurationDtoMock);
    when(technicalConfigurationDtoMock.getConfigurationId())
            .thenReturn("CONFIG");
    when(ccsService.getSelectablesConfigLongDescription(marketId, "CONFIG", configurationDate, pricingDate, model))
            .thenReturn(selectableConfigurationDtoMock);
    when(ccsService.getOptionsWithSecondLevelAttr(selectableConfigurationDtoMock))
            .thenReturn(selectableOptionCodeListMock);

    when(baseKafkaProducer.produce(
            any(ContingencyReplyDto.class), anyString(), isNull(), anyMap())
    ).thenReturn(recordMetadataMock);
    when(kafkaProperty.produce()).thenReturn(produceMock);
    when(produceMock.contingency()).thenReturn(contingencyMock);
    when(contingencyMock.topic()).thenReturn(TOPIC);

    when(countryService.findByCountryCode(GB_MARKET_CODE))
            .thenReturn(countryMock);
    when(modelService.loadModelByBaumusterAndNst(brand.getId(), marketId, today, baumuster, nst))
            .thenReturn(Optional.of(
                    new Model(RANGE, "", "", SRN, TYPE_REST, "","")
            ));

    when(ccsService.getVehicleConfig("en_GB__BAUM_NST__0-MT-TC", configurationDate, configurationDate))
            .thenReturn(vehicleConfigDtoMock);
    when(vehicleConfigDtoMock.hasHealingInfo()).thenReturn(false);
    when(masterDataRepository.save(any())).thenReturn(getMasterData());
    when(contingencyDataRepository.save(any())).thenReturn(getContingencyData());

    spyService.process(contingencyDtoList);

    var replyCaptor = forClass(ContingencyReplyDto.class);
    var topicCaptor = forClass(String.class);
    ArgumentCaptor<List<Order>> ordersListCaptor = forClass(List.class);
    var masterDataCaptor = forClass(MasterData.class);
    verify(baseKafkaProducer, times(2))
            .produce(replyCaptor.capture(), topicCaptor.capture(), isNull(), anyMap());
    verify(orderService, times(1))
            .setStatusAndSave(ordersListCaptor.capture());
    verify(masterDataRepository, times(1))
            .save(masterDataCaptor.capture());

    assertEquals(DEAL_NUM, replyCaptor.getAllValues().get(0).getPayload().getDealNumber());
    assertEquals("Configuration discrepancy identified between Contingency and CCS: TC",
            replyCaptor.getAllValues().get(0).getErrors().get(0).getMessage());
    assertEquals(TOPIC, topicCaptor.getAllValues().get(0));
    assertEquals(SRN, masterDataCaptor.getValue().getSalesReferenceName());

    assertEquals(DEAL_NUM, replyCaptor.getAllValues().get(1).getPayload().getDealNumber());
    assertEquals("Deal successfully validated and processed.",
            replyCaptor.getAllValues().get(1).getSuccess().getMessage());
    assertEquals(TOPIC, topicCaptor.getAllValues().get(1));
  }

  ContingencyData getContingencyData() {
    return ContingencyData.builder()
            .id(ID)
            .build();
  }

  Order getOrder() {
    return Order.builder()
            .id(ID)
            .number(COMMISSION_NUM)
            .errorReason("Price changed")
            .build();
  }

  MasterData getMasterData() {
    return MasterData.builder()
            .id(ID)
            .build();
  }

  Brand getBrand() {
    return Brand.builder()
            .id(8L)
            .name("MB UK")
            .build();
  }

  ContingencyDto getContingencyDto() {
    return ContingencyDto.builder()
                         .options(List.of(getOptionsDto(), OptionsDto.builder()
                                         .code("MT")
                                         .codeType("0")
                                 .build()))
                         .context(getContextDto())
                         .dealerFittedOptions(List.of(getDealerFittedOptionsDto()))
                         .basePrice(getBasePriceDto())
                         .localPrice(getLocalPriceDto())
                         .model("MDL")
                         .baumuster("BAUM")
                         .nst("NST")
                         .validFrom(LocalDate.now()
                                             .minusDays(1)
                                             .toString())
                         .validTo(LocalDate.now()
                                           .plusDays(1)
                                           .toString())
                         .expectedNoVehicles(1d)
                         .dealNumber(DEAL_NUM)
                         .gcApprovalNumbers(new ArrayList<>())
                         .customerInfo(new CustomerInfoDto(FLEET_ACC_NO, "DEALER_ID"))
                         .allocations(List.of(
                                 new AllocationsDto(COMMISSION_NUM, "ACC_NO")
                         ))
                         .build();
  }

  LocalPriceDto getLocalPriceDto() {
    return LocalPriceDto.builder()
                        .totalOptionsCost(10d)
                        .totalDealerFittedOptionsCost(15d)
                        .totalGcApprovalNumbersCost(0d)
                        .totalVehicleCostWithoutDiscount(10d)
                        .totalVehicleCostWithDiscountWithFittedOptions(25d)
                        .totalVehicleCostWithDiscount(8d)
                        .currency("EUR")
                        .discount(20d)
                        .build();
  }

  DealerFittedOptionsDto getDealerFittedOptionsDto() {
    return DealerFittedOptionsDto.builder()
                                 .productName("DF")
                                 .partNumber("DF01")
                                 .componentType("COMP_TYPE_DF")
                                 .rebatable("false")
                                 .quantity(1d)
                                 .discount(0d)
                                 .priceInformation(PriceInformationDto.builder()
                                                                      .price(15d)
                                                                      .netPrice(15d)
                                                                      .currency("EUR")
                                                                      .taxes(new ArrayList<>())
                                                                      .build())
                                 .build();
  }

  BasePriceDto getBasePriceDto() {
    return BasePriceDto.builder()
                       .price(5d)
                       .netPrice(5d)
                       .currency("EUR")
                       .taxes(new ArrayList<>())
                       .build();
  }

  ContextDto getContextDto() {
    return ContextDto.builder()
                     .market(MarketDto.builder()
                                      .country("UK")
                                      .language("EN")
                                      .marketId("en_GB")
                                      .build())
                     .configurationDate(LocalDate.now()
                                                 .toString())
                     .pricingDate(LocalDate.now()
                                           .toString())
                     .salesLevel("RETAIL")
                     .build();
  }

  OptionsDto getOptionsDto() {
    return OptionsDto.builder()
                     .code("TC")
                     .codeType("0")
                     .componentType("PAINTS")
                     .name("Test Code")
                     .legacyCodeType("5")
                     .priceInformation(PriceInformationDto.builder()
                                                          .price(10d)
                                                          .netPrice(10d)
                                                          .currency("EUR")
                                                          .taxes(new ArrayList<>())
                                                          .build())
                     .discount(0d)
                     .selected(true)
                     .standard(true)
                     .pseudoCode(false)
                     .healing(false)
                     .fixed(false)
                     .hidden(false)
                     .rebatable(false)
                     .build();
  }
}
