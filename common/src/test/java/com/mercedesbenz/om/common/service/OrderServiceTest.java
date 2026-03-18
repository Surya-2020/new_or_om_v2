package com.mercedesbenz.om.common.service;

import static com.mercedesbenz.om.common.entity.enumerated.Color.GREY;
import static com.mercedesbenz.om.common.entity.enumerated.Color.RED;
import static com.mercedesbenz.om.common.entity.enumerated.Color.YELLOW;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.BWFPS_ERROR_STATUS;
import static com.mercedesbenz.om.common.util.OmConstants.BWFPS_EXISTING_BEDARF_NR_TDID;
import static com.mercedesbenz.om.common.util.OmConstants.BWFPS_EXT_REF_NUM_EXISTS;
import static com.mercedesbenz.om.common.util.OmConstants.CONSUMING_MARKET_507;
import static com.mercedesbenz.om.common.util.OmConstants.DE_MARKET_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.GERMANY_ISO_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.ORDERING_API;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static java.lang.Boolean.TRUE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import org.springframework.test.util.ReflectionTestUtils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.mercedesbenz.om.common.dto.CreateOrderRequestDto;
import com.mercedesbenz.om.common.dto.MasterDataOrderRequest;
import com.mercedesbenz.om.common.dto.OrderDeliveryLocation;
import com.mercedesbenz.om.common.dto.OrderStatusDto;
import com.mercedesbenz.om.common.dto.bbc.BasePriceDto;
import com.mercedesbenz.om.common.dto.bbc.ContractPartyDto;
import com.mercedesbenz.om.common.dto.bbc.HealingComponentDto;
import com.mercedesbenz.om.common.dto.bbc.HealingInformationDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.CcsBrandDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.ComponentCategoryDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SalesRefConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.VehicleBodyDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.VehicleClassDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.ordertransmission.MatchingCriteria;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderMatching;
import com.mercedesbenz.om.common.dto.request.ApiV1BwfpsOrderRequest;
import com.mercedesbenz.om.common.dto.request.ApiV1OrderRequest;
import com.mercedesbenz.om.common.dto.request.bwfps.Edidc40;
import com.mercedesbenz.om.common.dto.request.bwfps.IDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmContractsIDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmKText1;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmOption;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmPreisIDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmText2;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmVehicleIDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.Zdbmekpod;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.k.E1edk01;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.p.E1edp01;
import com.mercedesbenz.om.common.dto.request.rmh.ApiV1RmhOrderRequest;
import com.mercedesbenz.om.common.dto.request.rmh.OrderData;
import com.mercedesbenz.om.common.dto.request.rmh.RMHData;
import com.mercedesbenz.om.common.dto.vandc.OrderConfigEquipment;
import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.IbisNumberMapping;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderConfirmationStatus;
import com.mercedesbenz.om.common.entity.OrderOriginator;
import com.mercedesbenz.om.common.entity.OrderRequestValidation;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.VanDCData;
import com.mercedesbenz.om.common.entity.enumerated.Color;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.exception.BuildabilityCheckException;
import com.mercedesbenz.om.common.exception.ColourCodeNotFoundValidationException;
import com.mercedesbenz.om.common.exception.ConflictedCodeValidationException;
import com.mercedesbenz.om.common.exception.DuplicateCodeValidationException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.exception.InvalidCodeFormatValidationException;
import com.mercedesbenz.om.common.exception.MissingMandatoryCodeValidationException;
import com.mercedesbenz.om.common.exception.MissingRequiredArgumentException;
import com.mercedesbenz.om.common.exception.OrderNotFoundException;
import com.mercedesbenz.om.common.exception.PortfolioHiddenValidationException;
import com.mercedesbenz.om.common.exception.PortfolioNotActiveValidationException;
import com.mercedesbenz.om.common.exception.PortfolioValidationException;
import com.mercedesbenz.om.common.exception.PresentInvalidCodeValidationException;
import com.mercedesbenz.om.common.exception.RemovedAddedCodeValidationException;
import com.mercedesbenz.om.common.exception.RmhBuildabilityCheckException;
import com.mercedesbenz.om.common.exception.RmhOrderValidationException;
import com.mercedesbenz.om.common.notification.service.NotificationService;
import com.mercedesbenz.om.common.property.BwfpsProperty;
import com.mercedesbenz.om.common.repository.AfabOrderQueueRepository;
import com.mercedesbenz.om.common.repository.BrandRepository;
import com.mercedesbenz.om.common.repository.CountryRepository;
import com.mercedesbenz.om.common.repository.CustomerInfoRepository;
import com.mercedesbenz.om.common.repository.IbisNumberMappingRepository;
import com.mercedesbenz.om.common.repository.OrderConfirmationStatusRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.repository.OrderRequestValidationRepository;
import com.mercedesbenz.om.common.repository.VanDCDataRepository;
import com.mercedesbenz.om.common.service.impl.OrderServiceImpl;

import lombok.SneakyThrows;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceTest {

  @Mock
  private BrandService brandService;
  @Mock
  private MasterDataService masterDataService;
  @Mock
  private AfabOrderQueueRepository afabOrderQueueRepository;
  @Mock
  private DeliveryLocationService deliveryLocationService;
  @Mock
  private CcsService ccsService;
  @Mock
  private BuildabilityService buildabilityService;
  @Mock
  private OrderStatusService orderStatusService;
  @Mock
  private OrderOriginatorService orderOriginatorService;
  @Mock
  private SessionService sessionService;
  @Mock
  private OrderRepository orderRepository;
  @Mock
  private PriceProtectionService priceProtectionService;
  @Mock
  private BwfpsProperty bwfpsProperty;
  @Mock
  private ZwangsVerbindungService zwangsVerbindungService;
  @Mock
  private CountryService countryService;

  @Mock
  private PkwEcktypeService pkwEcktypeService;
  @Mock
  private IbisNumberMappingRepository ibisNumberMappingRepository;
  @Mock
  private  OrderStatusService statusService;
  @Mock
  private NotificationService notificationService;
  @Mock
  private Gson gson;
  @Mock
  private AbhScopeService abhScopeService;
  @Mock
private CountryRepository countryRepository;
  @Mock
  private OrderRequestValidationRepository orderRequestValidationRepository;
  @Mock
  private BrandRepository brandRepository;
  @Mock
  private AutomatedOrderTransmissionService automatedOrderTransmissionService;
  @Mock
  private CustomerInfoRepository customerInfoRepository;
  @InjectMocks
  private OrderServiceImpl orderService;
  @Mock
  private BrandOrderInfoService brandOrderInfoService;
  @Mock
  private VanDCDataRepository vanDCDataRepository;
  @Mock
  private NstMappingService nstMappingService;
  
  @Mock
  private OrderConfirmationStatusRepository orderConfirmationStatusRepository;
  @Mock
  private SessionFactory sessionFactory;
  @Mock
  private StatelessSession statelessSession;
  @Mock
  private Transaction hibernateTransaction;

  private static final Long ID = 1L;
  private static final Long ID_ORDER_STATUS = 2L;
  private static final String NUMBER = "123";
  private static final String CUSTOMER_NUMBER = "adc123";
  private static final Double DISCOUNT_BASE_VEHICLE = 50.0d;
  private static final Double DISCOUNT_EQUIPMENT = 101.0d;
  private static final String CODE_2="A51";
  private static final String COLOR_CODE="2";
  private static final String CONSUMING_MARKET = "DE_DE";
  private static final String ORDERING_MARKER = "RM_DE";
  private static final Integer ORDER_LEAD_TIME = 42;
  private static final LocalDate REQUESTED_DELIVERY_DATE = LocalDate.now()
                                                                    .plusDays(ORDER_LEAD_TIME);
  private static final String BAUMUSTER = "907856748";
  private static final String NATIONAL_SALES_TYPE = "NationalSalesType";
  private static final String ORDER_NUMBER = "123";
  private static final Double PRICE = 100.00;
  private static final String CODE = "A50";
  private static final String CODE_TYPE = "0";
  private static final Long PORTFOLIO_ID = 123456L;
  private static final Long RECIPNT_NO = 0L;
  private static final Long BELNR = 5L;
  private static final String HERST_BEST_CODE = "HerstBestCode";
  private static final Long BEDARF_NUM = 10L;
  private static final String SNDPRN = "Sndprn";
  private static final Integer TD_ID = 4;
  private static final String TD_LINE = "TdLine";
  private static final Long RCVPRN = 1L;

  private static final String COMMISSION_NUMBER = "comm123";



  @BeforeEach
  void setup() {
    orderService = new OrderServiceImpl(
        orderStatusService,
        orderOriginatorService,
        orderRepository,
        priceProtectionService,
        brandService,
        masterDataService,
        ccsService,
        statusService,
        deliveryLocationService,
        buildabilityService,
        sessionService,
        bwfpsProperty,
        zwangsVerbindungService,
        pkwEcktypeService,
        ibisNumberMappingRepository,
        notificationService,
        abhScopeService,
        brandRepository,
        orderRequestValidationRepository,
        gson,
   
        countryService,customerInfoRepository,null,null,automatedOrderTransmissionService, brandOrderInfoService, vanDCDataRepository, afabOrderQueueRepository,sessionFactory,
        nstMappingService, orderConfirmationStatusRepository
     
        );
  }

  @Test
  void findByIdTest() {
    var orderMock = orderMock();
    when(orderRepository.findById(ID)).thenReturn(Optional.of(orderMock));
    var order = orderRepository.findById(ID);

    verify(orderRepository, times(1)).findById(ID);
    assertTrue(order.isPresent());
    assertEquals(order.get()
                      .getIsValid(), orderMock.getIsValid());
    assertEquals(order.get()
                      .getBrand(), orderMock.getBrand());
    assertEquals(order.get()
                      .getDiscountBaseVehicle(), orderMock.getDiscountBaseVehicle());
  }

  @Test
  void findByIdServiceTest() {
    var orderMock = orderMock();
    when(orderRepository.findById(ID)).thenReturn(Optional.of(orderMock));
    var order = orderService.findById(ID);

    verify(orderRepository, times(1)).findById(ID);
    assertEquals(order.getIsValid(), orderMock.getIsValid());
    assertEquals(order.getBrand(), orderMock.getBrand());
    assertEquals(order.getDiscountBaseVehicle(), orderMock.getDiscountBaseVehicle());
  }

  @Test
  void  shouldThrowException_whenIdMissing() {
    OrderNotFoundException orderNotFoundException = assertThrows(OrderNotFoundException.class, () -> orderService.findById(9));
    assertEquals("Order not found by ID 9 entity not found", orderNotFoundException.getMessage());
  }

  @Test
  void findByBrandIdTest() {
    var orderMock = orderMock();
    when(orderRepository.findAllByActiveAndBrand_Id(true,ID)).thenReturn(List.of(orderMock));
    var orders = orderService.findByBrandId(ID);

    verify(orderRepository, times(1)).findAllByActiveAndBrand_Id(true,ID);
    assertEquals(1, orders.size());
  }
  @Test
  void shouldReturnEmpty_whenIdMissing_findByBrandIdTest() {
    var orders = orderService.findByBrandId(ID);
    verify(orderRepository, times(1)).findAllByActiveAndBrand_Id(true,ID);
    assertEquals(0, orders.size());
  }

  @Test
  void findByNumberTest() {
    var orderMock = orderMock();
    when(orderRepository.findByNumberAndBrand_CustomerNumberAndVisible(NUMBER, CUSTOMER_NUMBER,
        TRUE)).thenReturn(Optional.of(orderMock));
    var order = orderRepository.findByNumberAndBrand_CustomerNumberAndVisible(NUMBER,
        CUSTOMER_NUMBER, TRUE);

    verify(orderRepository, times(1)).findByNumberAndBrand_CustomerNumberAndVisible(NUMBER,
        CUSTOMER_NUMBER, TRUE);
    assertTrue(order.isPresent());
    assertEquals(order.get()
                      .getIsValid(), orderMock.getIsValid());
    assertEquals(order.get()
                      .getBrand(), orderMock.getBrand());
    assertEquals(order.get()
                      .getDiscountBaseVehicle(), orderMock.getDiscountBaseVehicle());
  }

  
  @Test
  void testSave() {
      when(orderRepository.save(any(Order.class))).thenReturn(orderMock());
      Order result = orderService.save(orderMock());
      assertNotNull(result);
  
  }
  
  @Test
  void testFindByBrandId() {
      when(orderRepository.findAllByActiveAndBrand_Id(anyBoolean(), anyLong())).thenReturn(List.of(orderMock()));
      List<Order> result = orderService.findByBrandId(1L);
      assertNotNull(result);
      assertEquals(1, result.size());
  }
  
  @Test
  void testFindById() {
      when(orderRepository.findById(1L)).thenReturn(Optional.of(orderMock()));
      Order result = orderService.findById(1L);
      assertNotNull(result);
      assertEquals(1L, result.getId());
  }
  
  @Test
  void testGetCommissionNumber() {
      when(orderRepository.findByNumber(anyString())).thenReturn(Optional.of(orderMock()));
      Optional<Order> result = orderService.getForCommissionNumber("123");
      assertTrue(result.isPresent());
  }
  
  @Test
  void testSaveAll() {
      when(orderRepository.saveAll(anyList())).thenReturn(List.of(orderMock()));
      List<Order> result = orderService.saveAll(List.of(orderMock()));
      assertNotNull(result);
      assertEquals(1, result.size());
  }
  
  @Test
  void testFindAllByExternalReferenceNumberAndVisible() {
      when(orderRepository.findAllActiveByExternalReferenceNumberAndBrandCustomerNumberAndVisible(anyBoolean(), anyString(), anyBoolean(), anyString())).thenReturn(List.of(orderMock()));
      List<Order> result = orderService.findAllByExternalReferenceNumberAndVisible("123", true, "customer");
      assertNotNull(result);
      assertEquals(1, result.size());
  }
  
	
	@Test
	void testToggleAddedOptions() {
		when(brandService.findById(1L)).thenReturn(brandMock());
		when(orderRepository.findByBrandIdAndInCommissionNumberRange(anyLong(), anyLong(), anyLong()))
				.thenReturn(List.of(orderMock()));
		when(orderRepository.save(any())).thenReturn(orderMock());
		orderService.toggleAddedOptions(1L, "100", "200");
		verify(orderRepository, times(1)).save(any());
	}

	@Test
	void testCopyConfigurationForSixtOrders() {
		when(brandService.findByName(anyString())).thenReturn(brandMock());
		when(orderRepository.findByBrandIdAndInCommissionNumberRange(anyLong(), anyLong(), anyLong()))
				.thenReturn(List.of(orderMock()));
		when(masterDataService.findAllPortfoliosByIds(anySet(), eq(1L))).thenReturn(List.of(masterDataMock()));
		orderService.copyConfigurationForSixtOrders("100", "200");
		verify(orderRepository, times(1)).save(any());
	}

  @Test
  void createTest() {
    var status = orderStatusMock();
    var brand = brandMock();
    var request = apiV1OrderRequest();
    var now = LocalDate.now();
    var deliveryLocation = DeliveryLocation.builder()
                                           .id(623L)
                                           .baumuster("9078")
                                           .tosKey("123")
                                           .name("Test Location")
                                           .active(true)
                                           .build();
    when(statusService.determineStatus(any())).thenReturn(status);
    when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    when(brandService.findByCustomerNumber(CUSTOMER_NUMBER)).thenReturn(brand);
    when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(PORTFOLIO_ID, ID)).thenReturn(
        masterDataMock());
    when(ccsService.getVehicleConfig(any(), any(), any())).thenReturn(
            vehicleConfigDtoMock());
    when(ccsService.getBaseVehicleInformation(any(), any(), any(), any())).thenReturn(
        salesRefConfigurationDtoMock());
    when(deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix("AH123", "9078", ID))
        .thenReturn(Optional.of(deliveryLocation));
    when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong()))
        .thenReturn(deliveryLocation);
    when(priceProtectionService.getPricingDate(brand, request.getVehicleContracts().getRequestedDeliveryDateFrom(), LocalDate.now()))
        .thenReturn(LocalDate.now());
    when(countryService.findByCountryCode(anyString())).thenReturn(Country.builder()
            .countryCode(DE_MARKET_CODE)
            .isoCountryCode(GERMANY_ISO_CODE)
        .build());
    var createdOrder = orderService.create(CUSTOMER_NUMBER, request);

    assertEquals(brand, createdOrder.getBrand());
    assertTrue(createdOrder.isActive());
    assertEquals(now, createdOrder.getValidatedOn());
    assertEquals(brand, createdOrder.getBrand());
    assertEquals(status, createdOrder.getStatus());
    assertNotNull(createdOrder.getVehicleConfiguration());
    assertNotNull(createdOrder.getApprovedConfig());
    assertNotNull(createdOrder.getInitConfig());
    assertTrue(createdOrder.getIsValid());
  }

  @Test
  void testGetAllOrdersWithStatusOrange() {
    var orders = List.of(Order.builder().build());
    when(orderRepository.findAllByBrand_CustomerNumberAndStatus_ColorAndActive(CUSTOMER_NUMBER, Color.ORANGE,
        ACTIVE))
        .thenReturn(orders);

    var result = orderService.getAllOrdersWithStatusOrange(CUSTOMER_NUMBER);

    assertEquals(orders, result);
    verify(orderRepository).findAllByBrand_CustomerNumberAndStatus_ColorAndActive(CUSTOMER_NUMBER, Color.ORANGE,
        ACTIVE);
  }

  @Test
  void testUpdateOrangeOrderStatusByCommissionNumber() {
      var originalStatus = OrderStatus.builder()
          .id(1L)
          .color(Color.ORANGE)
          .state(StatusState.CONFIG_CHANGED)
          .build();
      
      var order = Order.builder()
          .number(COMMISSION_NUMBER)
          .status(originalStatus)
          .brand(Brand.builder()
              .id(ID)
              .name("mb")
              .customerNumber(CUSTOMER_NUMBER)
              .organization(Organization.builder()
                  .organizationLevel(OrganizationLevel.DE)
                  .build())  
              .build()) 
          .build();
      var confirmationStatus = mockConfimationStatus();
      // Setup mocks
      when(orderRepository.findByNumberAndBrand_CustomerNumberAndActive(
          COMMISSION_NUMBER, CUSTOMER_NUMBER, ACTIVE))
          .thenReturn(Optional.of(order));
      
      when(orderStatusService.determineStatus(order))
      .thenReturn(originalStatus);
       
      when(orderConfirmationStatusRepository.findByConfirmationStatus(anyString()))
          .thenReturn(confirmationStatus);
      orderService.updateOrangeOrderStatusByCommissionNumber(COMMISSION_NUMBER, CUSTOMER_NUMBER);

      // Then
      verify(orderRepository).save(order);
  }
  
  @Test
  void testUpdateOrangeOrdersStatus() {
    var status = OrderStatus.builder()
    	.id(1L)
        .color(Color.ORANGE)
        .state(StatusState.CONFIG_CHANGED)
        .build();
    var order = Order.builder()
        .status(status)
        .brand(Brand.builder()
        		.id(ID)
        		.name("mb")
        		.organization(
        				Organization.builder()
        				.organizationLevel(OrganizationLevel.DE)
        				.build())
        		.build())
		.build();
    var orders = List.of(order);
    var commissionNumbers = Set.of(NUMBER);
    when(orderRepository.findAllByBrand_CustomerNumberAndStatus_ColorAndActiveAndNumberIn(CUSTOMER_NUMBER, Color.ORANGE,
        ACTIVE, commissionNumbers))
        .thenReturn(orders);
   
    when(orderStatusService.determineStatus(order))
    .thenReturn(status);
    when(orderConfirmationStatusRepository.findByConfirmationStatus(any()))
    .thenReturn(mockConfimationStatus());
    orderService.updateOrangeOrdersStatus(commissionNumbers, CUSTOMER_NUMBER);

    verify(orderRepository).saveAll(orders);
  }


  @Test
  void bwfpsCreateOrUpdateOrderAPITest() throws JsonProcessingException {
    var orderStatus1 = OrderStatus.builder()
                                  .color(RED)
                                  .description("Vehicle not buildable")
                                  .active(true)
                                  .build();
    var orderStatus2 = OrderStatus.builder()
                                  .color(RED)
                                  .description("Invalid order")
                                  .active(true)
                                  .build();
    var orderStatus3 = OrderStatus.builder()
                                  .color(GREY)
                                  .active(true)
                                  .build();
    var orderStatus4 = OrderStatus.builder()
                                  .color(YELLOW)
                                  .active(true)
                                  .build();

    bwfpsCreateOrUpdateOrderAPITest(orderStatus1);
    bwfpsCreateOrUpdateOrderAPITest(orderStatus2);
    bwfpsCreateOrUpdateOrderAPITest(orderStatus3);
    bwfpsCreateOrUpdateOrderAPITest(orderStatus4);
  }

  @Test
  void bwfpsCreateOrUpdateOrderAPITest_Blocked() {
    var invalidOrderStatus = OrderStatus.builder()
                                        .color(RED)
                                        .active(true)
                                        .build();

    bwfpsCreateOrUpdateOrderAPITest_Blocked(invalidOrderStatus);
  }

  void bwfpsCreateOrUpdateOrderAPITest(OrderStatus orderStatus) throws JsonProcessingException {
    var customerNumber = "CN01";
    var request = apiV1BwfpsOrderRequestMock();
    var order = orderMock();
    var brand = brandMock();
    order.setStatus(orderStatus);
    when(brandService.findByCustomerNumber(customerNumber))
        .thenReturn(brand);
    when(orderRepository.findAllByExternalReferenceNumber(String.valueOf(BEDARF_NUM)))
        .thenReturn(List.of(order));
    when(orderOriginatorService.findByCode(ORDERING_API))
        .thenReturn(OrderOriginator.builder()
                                   .active(true)
                                   .build());
    var objectMapper = mock(ObjectMapper.class);
    when(orderRepository.getNextSequence(List.of("907", "910"), brand.getId(), 2025))
            .thenReturn("7490712345");
    when(objectMapper.writeValueAsString(any()))
        .thenReturn("Request");
    when(masterDataService.findAllByCustomerModelName(anyString(), anyLong()))
        .thenReturn(List.of(masterDataMock()));
    when(bwfpsProperty.rcvprn()).thenReturn(1L);
    doNothing().when(buildabilityService)
               .check(any(), anyDouble(), anyDouble(),
                   anyDouble(), any(), anyString(), any(), anyDouble(), anyDouble(), any(), any(),
                  anyBoolean(), anyBoolean(), anyString());
    when(ccsService.getVehicleConfig(anyString(), anyString(), anyString()))
            .thenReturn(vehicleConfigDtoMock());
    when(statusService.determineStatus(any())).thenReturn(orderStatusMock());
    when(orderRepository.save(any())).thenReturn(orderMock());
    when(orderRequestValidationRepository.findByRangeAndBrandIdAndActive(anyString(), anyLong(),
        anyBoolean())).thenReturn(
        Optional.ofNullable(orderRequestValidationMock()));
    when(priceProtectionService.getPricingDate(brand, LocalDate.now(), LocalDate.now()))
            .thenReturn(LocalDate.now());
    var response = orderService.create(customerNumber, request);
    assertEquals(SNDPRN, response.getSndprn());
    assertEquals(BELNR, response.getCustomerRefNo());
  }

  void bwfpsCreateOrUpdateOrderAPITest_Blocked(OrderStatus orderStatus) {
    var customerNumber = "CN01";
    var request = apiV1BwfpsOrderRequestMock();
    var order = orderMock().toBuilder()
        .externalReferenceNumber(String.valueOf(BEDARF_NUM))
        .build();
    order.setStatus(orderStatus);
    when(brandService.findByCustomerNumber(customerNumber))
        .thenReturn(brandMock());
    when(orderRepository.findAllByExternalReferenceNumber(String.valueOf(BEDARF_NUM)))
        .thenReturn(List.of(order));

    var response = orderService.create(customerNumber, request);
    assertEquals(SNDPRN, response.getSndprn());
    assertEquals(BWFPS_ERROR_STATUS, response.getStatusCode()
                                             .getStatus());
    assertEquals(BWFPS_EXISTING_BEDARF_NR_TDID, response.getStatusCode()
                                .getCode());
    assertEquals(MessageFormat.format(BWFPS_EXT_REF_NUM_EXISTS, String.valueOf(BEDARF_NUM)), response.getError());
    assertEquals(BELNR, response.getCustomerRefNo());
  }

  @Test
  void testFindByBrandIdAndInCommissionRange() {
    var order = Order.builder()
            .id(999L)
            .build();
    var orders = List.of(order);
    when(orderRepository.findByBrandIdAndInCommissionNumberRange(8, 100, 102))
            .thenReturn(orders);
    List<Order> ordersSer = orderService.findByBrandIdAndInCommissionRange(8,100,102);
    assertEquals(1, ordersSer.size());
    assertEquals(999, ordersSer.get(0).getId());
    verify(orderRepository, times(1)).findByBrandIdAndInCommissionNumberRange(8, 100, 102);
  }

  @Test
  void testFindAllByExternalReferenceNumberAndVisiblePageable() {
    var order = Order.builder().id(999L).build();
    var orders = List.of(order);
    when(brandService.findByCustomerNumber("CN01")).thenReturn(brandMock());
    Page<Order> page = new PageImpl<>(orders, getPageableMock(), 10);
    when(orderRepository.findAllActiveByExternalReferenceNumberAndBrandCustomerNumberAndVisible(anyBoolean(), anyString(),
            anyBoolean(), anyString(), any())).thenReturn(page);
    Page<Order> pageOrder = orderService.findAllByExternalReferenceNumberAndVisible("100",true,"CN01", 1, 10, "id", "desc");
    assertEquals(1, pageOrder.getContent().size());
    assertEquals(999, pageOrder.getContent().get(0).getId());
  }

  @Test
  void testFindByNumberAndVisible() {
    var order = Order.builder().id(999L).vin("VIN").vehicleConfiguration(VehicleConfiguration.builder().build()).build();
    when(brandService.findByCustomerNumber("CN01")).thenReturn(brandMock());
    when(orderRepository.findByNumberAndBrand_CustomerNumberAndVisible(anyString(), anyString(), anyBoolean())).thenReturn(Optional.of(order));
    Order orderSer = orderService.findByNumberAndVisible("100","CN01", true);
    assertEquals(999, orderSer.getId());
    assertEquals("VIN", orderSer.getVehicleConfiguration().getVin());
  }

  @Test
	void testUpdate_1() {
		var order = orderMock();
		var status = orderStatusMock();
		var brand = brandMock();
		brand.setAfabAreaCode(507);
		brand.setPrebooking(true);
		var brandAddInfo = getBrandAdditionalOrderInfo();
		var request = apiV1OrderRequest();
		brandAddInfo.setBrand(brand);
		request.setVehicleContracts(VehicleContracts.builder().contractPrice(100.0d)
				.contractParty(ContractPartyDto.builder().contractPartyId("CN01").build())
				.requestedDeliveryDateFrom(REQUESTED_DELIVERY_DATE)
				.requestedDeliveryDateTo(REQUESTED_DELIVERY_DATE.plusDays(1)).build());
		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());
		when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
		when(brandOrderInfoService.getOrderTransmissionSettings(anyLong())).thenReturn(brandAddInfo);
		when(vanDCDataRepository.findAllByBaumusterAndOrderingMarketAndModelYearIsNullOrEmpty(anyString(), anyString(),
				anyString(), any(LocalDate.class), anyString(),  anyList(), anyBoolean())).thenReturn(mockVandcData());
		when(statusService.determineStatus(any())).thenReturn(status);
		when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(vehicleConfigDtoMock());
		when(ccsService.getBaseVehicleInformation(any(), any(), any(), any()))
				.thenReturn(salesRefConfigurationDtoMock());
		when(countryService.findByCountryCode(anyString())).thenReturn(countryMock());
		when(brandService.findByCustomerNumber("CN01")).thenReturn(brand);
		when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(PORTFOLIO_ID, ID)).thenReturn(masterDataMock());
		when(deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(anyString(), anyString(), anyLong()))
				.thenReturn(Optional.ofNullable(deliveryLocationMock()));
		when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong()))
				.thenReturn(deliveryLocationMock());
		when(orderRepository.findByNumberAndBrand_CustomerNumber(anyString(), anyString()))
				.thenReturn(Optional.of(order));
		Order orderSer = orderService.update("100", "CN01", request);
		assertEquals(1L, orderSer.getId());
	}

  @Test
	void testFailUpdate() {
		var order = orderMock();
		var status = orderStatusMock();
		var brand = brandMock();
		brand.setAfabAreaCode(507);
		brand.setPrebooking(true);
		var brandAddInfo = getBrandAdditionalOrderInfo();
		var request = apiV1OrderRequest();
		brandAddInfo.setBrand(brand);
		request.setVehicleContracts(VehicleContracts.builder().contractPrice(100.0d)
				.contractParty(ContractPartyDto.builder().contractPartyId("CN01").build())
				.requestedDeliveryDateFrom(REQUESTED_DELIVERY_DATE)
				.requestedDeliveryDateTo(REQUESTED_DELIVERY_DATE.plusDays(1)).build());
		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());

		doThrow(ColourCodeNotFoundValidationException.class).when(buildabilityService).check(any(), anyDouble(),
				anyDouble(), anyDouble(), any(), anyString(), any(), anyDouble(), anyDouble(), any(), any(),
				anyBoolean(), anyBoolean(), anyString());
		when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
		when(statusService.determineStatus(any())).thenReturn(status);
		when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(vehicleConfigDtoMock());
		when(ccsService.getBaseVehicleInformation(any(), any(), any(), any()))
				.thenReturn(salesRefConfigurationDtoMock());
		when(countryService.findByCountryCode(anyString())).thenReturn(countryMock());
		when(brandService.findByCustomerNumber("CN01")).thenReturn(brand);
		when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(PORTFOLIO_ID, ID)).thenReturn(masterDataMock());
		when(deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(anyString(), anyString(), anyLong()))
				.thenReturn(Optional.ofNullable(deliveryLocationMock()));
		when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong()))
				.thenReturn(deliveryLocationMock());
		when(orderRepository.findByNumberAndBrand_CustomerNumber(anyString(), anyString()))
				.thenReturn(Optional.of(order));
		assertThrows(ColourCodeNotFoundValidationException.class, () -> orderService.update("100", "CN01", request));
	}

  @Test
	void testFailUpdate2() {
		var order = orderMock();
		var status = orderStatusMock();
		var brand = brandMock();
		brand.setAfabAreaCode(507);
		brand.setPrebooking(true);
		var brandAddInfo = getBrandAdditionalOrderInfo();
		var request = apiV1OrderRequest();
		brandAddInfo.setBrand(brand);
		request.setVehicleContracts(VehicleContracts.builder().contractPrice(100.0d)
				.contractParty(ContractPartyDto.builder().contractPartyId("CN01").build())
				.requestedDeliveryDateFrom(REQUESTED_DELIVERY_DATE)
				.requestedDeliveryDateTo(REQUESTED_DELIVERY_DATE.plusDays(1)).build());
		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());

		doThrow(ConflictedCodeValidationException.class).when(buildabilityService).check(any(), anyDouble(),
				anyDouble(), anyDouble(), any(), anyString(), any(), anyDouble(), anyDouble(), any(), any(),
				anyBoolean(), anyBoolean(), anyString());
		when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
		when(statusService.determineStatus(any())).thenReturn(status);
		when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(vehicleConfigDtoMock());
		when(ccsService.getBaseVehicleInformation(any(), any(), any(), any()))
				.thenReturn(salesRefConfigurationDtoMock());
		when(countryService.findByCountryCode(anyString())).thenReturn(countryMock());
		when(brandService.findByCustomerNumber("CN01")).thenReturn(brand);
		when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(PORTFOLIO_ID, ID)).thenReturn(masterDataMock());
		when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong()))
				.thenReturn(deliveryLocationMock());
		when(orderRepository.findByNumberAndBrand_CustomerNumber(anyString(), anyString()))
				.thenReturn(Optional.of(order));
		assertThrows(ConflictedCodeValidationException.class, () -> orderService.update("100", "CN01", request));
	}

  @Test
	void testFailUpdate3() {
		var order = orderMock();
		var status = orderStatusMock();
		var brand = brandMock();
		brand.setAfabAreaCode(507);
		brand.setPrebooking(true);
		var brandAddInfo = getBrandAdditionalOrderInfo();
		var request = apiV1OrderRequest();
		brandAddInfo.setBrand(brand);
		request.setVehicleContracts(VehicleContracts.builder().contractPrice(100.0d)
				.contractParty(ContractPartyDto.builder().contractPartyId("CN01").build())
				.requestedDeliveryDateFrom(REQUESTED_DELIVERY_DATE)
				.requestedDeliveryDateTo(REQUESTED_DELIVERY_DATE.plusDays(1)).build());
		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());

		doThrow(InvalidCodeFormatValidationException.class).when(buildabilityService).check(any(), anyDouble(),
				anyDouble(), anyDouble(), any(), anyString(), any(), anyDouble(), anyDouble(), any(), any(),
				anyBoolean(), anyBoolean(), anyString());
		when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
		when(statusService.determineStatus(any())).thenReturn(status);
		when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(vehicleConfigDtoMock());
		when(ccsService.getBaseVehicleInformation(any(), any(), any(), any()))
				.thenReturn(salesRefConfigurationDtoMock());
		when(countryService.findByCountryCode(anyString())).thenReturn(countryMock());
		when(brandService.findByCustomerNumber("CN01")).thenReturn(brand);
		when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(PORTFOLIO_ID, ID)).thenReturn(masterDataMock());
		when(deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(anyString(), anyString(), anyLong()))
				.thenReturn(Optional.ofNullable(deliveryLocationMock()));
		when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong()))
				.thenReturn(deliveryLocationMock());
		when(orderRepository.findByNumberAndBrand_CustomerNumber(anyString(), anyString()))
				.thenReturn(Optional.of(order));
		assertThrows(InvalidCodeFormatValidationException.class, () -> orderService.update("100", "CN01", request));
	}

  @Test
	void testFailUpdate4() {
		var order = orderMock();
		var status = orderStatusMock();
		var brand = brandMock();
		brand.setAfabAreaCode(507);
		brand.setPrebooking(true);
		var brandAddInfo = getBrandAdditionalOrderInfo();
		var request = apiV1OrderRequest();
		brandAddInfo.setBrand(brand);
		request.setVehicleContracts(VehicleContracts.builder().contractPrice(100.0d)
				.contractParty(ContractPartyDto.builder().contractPartyId("CN01").build())
				.requestedDeliveryDateFrom(REQUESTED_DELIVERY_DATE)
				.requestedDeliveryDateTo(REQUESTED_DELIVERY_DATE.plusDays(1)).build());
		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());

		doThrow(RemovedAddedCodeValidationException.class).when(buildabilityService).check(any(), anyDouble(),
				anyDouble(), anyDouble(), any(), anyString(), any(), anyDouble(), anyDouble(), any(), any(),
				anyBoolean(), anyBoolean(), anyString());
		when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
		when(statusService.determineStatus(any())).thenReturn(status);
		when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(vehicleConfigDtoMock());
		when(ccsService.getBaseVehicleInformation(any(), any(), any(), any()))
				.thenReturn(salesRefConfigurationDtoMock());
		when(countryService.findByCountryCode(anyString())).thenReturn(countryMock());
		when(brandService.findByCustomerNumber("CN01")).thenReturn(brand);
		when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(PORTFOLIO_ID, ID)).thenReturn(masterDataMock());
		when(deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(anyString(), anyString(), anyLong()))
				.thenReturn(Optional.ofNullable(deliveryLocationMock()));
		when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong()))
				.thenReturn(deliveryLocationMock());
		when(orderRepository.findByNumberAndBrand_CustomerNumber(anyString(), anyString()))
				.thenReturn(Optional.of(order));
		assertThrows(RemovedAddedCodeValidationException.class, () -> orderService.update("100", "CN01", request));
	}

  @Test
 	void testFailUpdate5() {
 		var order = orderMock();
 		var status = orderStatusMock();
 		var brand = brandMock();
 		brand.setAfabAreaCode(507);
 		brand.setPrebooking(true);
 		var brandAddInfo = getBrandAdditionalOrderInfo();
 		var request = apiV1OrderRequest();
 		brandAddInfo.setBrand(brand);
 		request.setVehicleContracts(VehicleContracts.builder().contractPrice(100.0d)
 				.contractParty(ContractPartyDto.builder().contractPartyId("CN01").build())
 				.requestedDeliveryDateFrom(REQUESTED_DELIVERY_DATE)
 				.requestedDeliveryDateTo(REQUESTED_DELIVERY_DATE.plusDays(1)).build());
 		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());

 		doThrow(RuntimeException.class).when(buildabilityService).check(any(), anyDouble(),
 				anyDouble(), anyDouble(), any(), anyString(), any(), anyDouble(), anyDouble(), any(), any(),
 				anyBoolean(), anyBoolean(), anyString());
 		when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
 	    when(statusService.determineStatus(any())).thenReturn(status);
 		when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(vehicleConfigDtoMock());
 		when(ccsService.getBaseVehicleInformation(any(), any(), any(), any()))
 				.thenReturn(salesRefConfigurationDtoMock());
 		when(countryService.findByCountryCode(anyString())).thenReturn(countryMock());
 		when(brandService.findByCustomerNumber("CN01")).thenReturn(brand);
 		when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(PORTFOLIO_ID, ID)).thenReturn(masterDataMock());
 		when(deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(anyString(), anyString(), anyLong()))
 				.thenReturn(Optional.ofNullable(deliveryLocationMock()));
 		when(orderRepository.findByNumberAndBrand_CustomerNumber(anyString(), anyString()))
 				.thenReturn(Optional.of(order));
 		assertThrows(RuntimeException.class, () -> orderService.update("100", "CN01", request));
 	}

  @Test
	void testFailUpdate6() {
		var order = orderMock();
		var status = orderStatusMock();
		var brand = brandMock();
		brand.setAfabAreaCode(507);
		brand.setPrebooking(true);
		var brandAddInfo = getBrandAdditionalOrderInfo();
		var request = apiV1OrderRequest();
		brandAddInfo.setBrand(brand);
		request.setVehicleContracts(VehicleContracts.builder().contractPrice(100.0d)
				.contractParty(ContractPartyDto.builder().contractPartyId("CN01").build())
				.requestedDeliveryDateFrom(REQUESTED_DELIVERY_DATE)
				.requestedDeliveryDateTo(REQUESTED_DELIVERY_DATE.plusDays(1)).build());
		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());

		doThrow(DuplicateCodeValidationException.class).when(buildabilityService).check(any(), anyDouble(),
				anyDouble(), anyDouble(), any(), anyString(), any(), anyDouble(), anyDouble(), any(), any(),
				anyBoolean(), anyBoolean(), anyString());
		when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
	    when(statusService.determineStatus(any())).thenReturn(status);
		when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(vehicleConfigDtoMock());
		when(ccsService.getBaseVehicleInformation(any(), any(), any(), any()))
				.thenReturn(salesRefConfigurationDtoMock());
		when(countryService.findByCountryCode(anyString())).thenReturn(countryMock());
		when(brandService.findByCustomerNumber("CN01")).thenReturn(brand);
		when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(PORTFOLIO_ID, ID)).thenReturn(masterDataMock());
		when(deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(anyString(), anyString(), anyLong()))
				.thenReturn(Optional.ofNullable(deliveryLocationMock()));
		when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong()))
				.thenReturn(deliveryLocationMock());
		when(orderRepository.findByNumberAndBrand_CustomerNumber(anyString(), anyString()))
				.thenReturn(Optional.of(order));
		assertThrows(DuplicateCodeValidationException.class, () -> orderService.update("100", "CN01", request));
	}

  @Test
	void testFailUpdate7() {
		var order = orderMock();
		var status = orderStatusMock();
		var brand = brandMock();
		brand.setAfabAreaCode(507);
		brand.setPrebooking(true);
		var brandAddInfo = getBrandAdditionalOrderInfo();
		var request = apiV1OrderRequest();
		brandAddInfo.setBrand(brand);
		request.setVehicleContracts(VehicleContracts.builder().contractPrice(100.0d)
				.contractParty(ContractPartyDto.builder().contractPartyId("CN01").build())
				.requestedDeliveryDateFrom(REQUESTED_DELIVERY_DATE)
				.requestedDeliveryDateTo(REQUESTED_DELIVERY_DATE.plusDays(1)).build());
		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());

		doThrow(PortfolioNotActiveValidationException.class).when(buildabilityService).check(any(), anyDouble(),
				anyDouble(), anyDouble(), any(), anyString(), any(), anyDouble(), anyDouble(), any(), any(),
				anyBoolean(), anyBoolean(), anyString());
		when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
	    when(statusService.determineStatus(any())).thenReturn(status);
		when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(vehicleConfigDtoMock());
		when(ccsService.getBaseVehicleInformation(any(), any(), any(), any()))
				.thenReturn(salesRefConfigurationDtoMock());
		when(countryService.findByCountryCode(anyString())).thenReturn(countryMock());
		when(brandService.findByCustomerNumber("CN01")).thenReturn(brand);
	when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(PORTFOLIO_ID, ID)).thenReturn(masterDataMock());
	when(deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(anyString(), anyString(), anyLong()))
			.thenReturn(Optional.ofNullable(deliveryLocationMock()));
	when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong()))
			.thenReturn(deliveryLocationMock());
	when(orderRepository.findByNumberAndBrand_CustomerNumber(anyString(), anyString()))
			.thenReturn(Optional.of(order));
	assertThrows(PortfolioNotActiveValidationException.class, () -> orderService.update("100", "CN01", request));
}

  @Test
	void testFailUpdate8() {
		var order = orderMock();
		var status = orderStatusMock();
		var brand = brandMock();
		brand.setAfabAreaCode(507);
		brand.setPrebooking(true);
		var brandAddInfo = getBrandAdditionalOrderInfo();
		var request = apiV1OrderRequest();
		brandAddInfo.setBrand(brand);
		request.setVehicleContracts(VehicleContracts.builder().contractPrice(100.0d)
				.contractParty(ContractPartyDto.builder().contractPartyId("CN01").build())
				.requestedDeliveryDateFrom(REQUESTED_DELIVERY_DATE)
				.requestedDeliveryDateTo(REQUESTED_DELIVERY_DATE.plusDays(1)).build());
		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());

		doThrow(PortfolioHiddenValidationException.class).when(buildabilityService).check(any(), anyDouble(),
				anyDouble(), anyDouble(), any(), anyString(), any(), anyDouble(), anyDouble(), any(), any(),
				anyBoolean(), anyBoolean(), anyString());
		when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
	    when(statusService.determineStatus(any())).thenReturn(status);
		when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(vehicleConfigDtoMock());
		when(ccsService.getBaseVehicleInformation(any(), any(), any(), any()))
				.thenReturn(salesRefConfigurationDtoMock());
		when(countryService.findByCountryCode(anyString())).thenReturn(countryMock());
		when(brandService.findByCustomerNumber("CN01")).thenReturn(brand);
		when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(PORTFOLIO_ID, ID)).thenReturn(masterDataMock());
		when(deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(anyString(), anyString(), anyLong()))
				.thenReturn(Optional.ofNullable(deliveryLocationMock()));
		when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong()))
				.thenReturn(deliveryLocationMock());
		when(orderRepository.findByNumberAndBrand_CustomerNumber(anyString(), anyString()))
				.thenReturn(Optional.of(order));
		assertThrows(PortfolioHiddenValidationException.class, () -> orderService.update("100", "CN01", request));
	}

  @Test
 	void testFailUpdate9() {
 		var order = orderMock();
 		var status = orderStatusMock();
 		var brand = brandMock();
 		brand.setAfabAreaCode(507);
 		brand.setPrebooking(true);
 		var brandAddInfo = getBrandAdditionalOrderInfo();
 		var request = apiV1OrderRequest();
 		brandAddInfo.setBrand(brand);
 		request.setVehicleContracts(VehicleContracts.builder().contractPrice(100.0d)
 				.contractParty(ContractPartyDto.builder().contractPartyId("CN01").build())
 				.requestedDeliveryDateFrom(REQUESTED_DELIVERY_DATE)
 				.requestedDeliveryDateTo(REQUESTED_DELIVERY_DATE.plusDays(1)).build());
 		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());

 		doThrow(MissingMandatoryCodeValidationException.class).when(buildabilityService).check(any(), anyDouble(),
 				anyDouble(), anyDouble(), any(), anyString(), any(), anyDouble(), anyDouble(), any(), any(),
 				anyBoolean(), anyBoolean(), anyString());
 		when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
 	    when(statusService.determineStatus(any())).thenReturn(status);
 		when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(vehicleConfigDtoMock());
 		when(ccsService.getBaseVehicleInformation(any(), any(), any(), any()))
 				.thenReturn(salesRefConfigurationDtoMock());
		when(countryService.findByCountryCode(anyString())).thenReturn(countryMock());
		when(brandService.findByCustomerNumber("CN01")).thenReturn(brand);
		when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(PORTFOLIO_ID, ID)).thenReturn(masterDataMock());
		when(deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(anyString(), anyString(), anyLong()))
				.thenReturn(Optional.ofNullable(deliveryLocationMock()));
		when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong()))
				.thenReturn(deliveryLocationMock());
		when(orderRepository.findByNumberAndBrand_CustomerNumber(anyString(), anyString()))
				.thenReturn(Optional.of(order));
		assertThrows(MissingMandatoryCodeValidationException.class, () -> orderService.update("100", "CN01", request));
 	}

  @Test
	void testFailUpdate10() {
		var order = orderMock();
		var status = orderStatusMock();
		var brand = brandMock();
		brand.setAfabAreaCode(507);
		brand.setPrebooking(true);
		var brandAddInfo = getBrandAdditionalOrderInfo();
		var request = apiV1OrderRequest();
		brandAddInfo.setBrand(brand);
		request.setVehicleContracts(VehicleContracts.builder().contractPrice(100.0d)
				.contractParty(ContractPartyDto.builder().contractPartyId("CN01").build())
				.requestedDeliveryDateFrom(REQUESTED_DELIVERY_DATE)
				.requestedDeliveryDateTo(REQUESTED_DELIVERY_DATE.plusDays(1)).build());
		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());

		doThrow(PresentInvalidCodeValidationException.class).when(buildabilityService).check(any(), anyDouble(),
				anyDouble(), anyDouble(), any(), anyString(), any(), anyDouble(), anyDouble(), any(), any(),
				anyBoolean(), anyBoolean(), anyString());
		when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
	    when(statusService.determineStatus(any())).thenReturn(status);
		when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(vehicleConfigDtoMock());
		when(ccsService.getBaseVehicleInformation(any(), any(), any(), any()))
				.thenReturn(salesRefConfigurationDtoMock());
		when(countryService.findByCountryCode(anyString())).thenReturn(countryMock());
		when(brandService.findByCustomerNumber("CN01")).thenReturn(brand);
		when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(PORTFOLIO_ID, ID)).thenReturn(masterDataMock());
		when(deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(anyString(), anyString(), anyLong()))
				.thenReturn(Optional.ofNullable(deliveryLocationMock()));
		when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong()))
				.thenReturn(deliveryLocationMock());
		when(orderRepository.findByNumberAndBrand_CustomerNumber(anyString(), anyString()))
				.thenReturn(Optional.of(order));
		assertThrows(PresentInvalidCodeValidationException.class, () -> orderService.update("100", "CN01", request));
	}

  @Test
	void testFailUpdate11() {
		var order = orderMock();
		var brand = brandMock();
		brand.setAfabAreaCode(507);
		brand.setPrebooking(true);
		var brandAddInfo = getBrandAdditionalOrderInfo();
		var request = apiV1OrderRequest();
		brandAddInfo.setBrand(brand);
		request.setVehicleContracts(VehicleContracts.builder().contractPrice(100.0d)
				.contractParty(ContractPartyDto.builder().contractPartyId(null).build())
				.requestedDeliveryDateFrom(REQUESTED_DELIVERY_DATE)
				.requestedDeliveryDateTo(REQUESTED_DELIVERY_DATE.plusDays(1)).build());
		when(orderRepository.findByNumberAndBrand_CustomerNumber(anyString(), anyString()))
				.thenReturn(Optional.of(order));
		MissingRequiredArgumentException exception=assertThrows(MissingRequiredArgumentException.class, () -> orderService.update("100", "CN01", request));
		assertEquals("contract party id is missing",exception.getMessage());
	}

  @Test
  void testAdjustCommissionNumbers() {
    List<Order> orders = List.of(orderMock(), orderMock(), orderMock());
    when(brandService.findById(anyLong())).thenReturn(brandMock());
    when(orderRepository.findByBrandIdAndPortfolioIdAndBaumusterAndActiveTrueOrderById(anyLong(), anyLong(), anyString()))
            .thenReturn(orders);
    orderService.adjustCommissionNumbers(brandMock().getId(), 101L, "44753213",555, 557);
    assertEquals("5610000555", orders.get(0).getNumber());
    assertEquals("5610000556", orders.get(1).getNumber());
    assertEquals("5610000557", orders.get(2).getNumber());
  }

  @Test
  void testProcessOrdersRPA_whenCommissionNumbersProvided() {
    var order1 = orderMock();
    var order2 = orderMock();
    var order3 = orderMock();
    order1.setNumber("5510000555");
    order2.setNumber("5510000556");
    order3.setNumber("5510000557");
    List<Order> orders = List.of(order1, order2, order3);
    when(orderRepository.findAllByBrandIdAndActiveAndNumberIn(anyLong(), anyBoolean(), anyList()))
            .thenReturn(orders);
    orderService.processOrders(brandMock().getId(), null, null, orders.stream().map(Order::getNumber).toList());
    ArgumentCaptor<AfabOrderQueue> captor = ArgumentCaptor.forClass(AfabOrderQueue.class);
    verify(afabOrderQueueRepository, times(3)).save(captor.capture());
    List<AfabOrderQueue> savedObjects = captor.getAllValues();
    assertEquals(3, savedObjects.size());
    assertEquals(QueueType.CREATION, savedObjects.get(0).getType());
    assertEquals(1, savedObjects.get(0).getExecutionDelayInMinutes());
    assertEquals(1, savedObjects.get(0).getPriority());
  }

  @Test
  void testProcessOrdersRPA_whenCommissionRangeProvided() {
    var order1 = orderMock();
    var order2 = orderMock();
    var order3 = orderMock();
    order1.setNumber("5510000555");
    order2.setNumber("5510000556");
    order3.setNumber("5510000557");
    List<Order> orders = List.of(order1, order2, order3);
    when(orderRepository.findByBrandIdAndInCommissionNumberRange(anyLong(), anyLong(), anyLong()))
            .thenReturn(orders);
    orderService.processOrders(brandMock().getId(), "5510000555", "5510000557", List.of());
    ArgumentCaptor<AfabOrderQueue> captor = ArgumentCaptor.forClass(AfabOrderQueue.class);
    verify(afabOrderQueueRepository, times(3)).save(captor.capture());
    List<AfabOrderQueue> savedObjects = captor.getAllValues();
    assertEquals(3, savedObjects.size());
    assertEquals(QueueType.CREATION, savedObjects.get(0).getType());
    assertEquals(1, savedObjects.get(0).getExecutionDelayInMinutes());
    assertEquals(1, savedObjects.get(0).getPriority());
  }

  @SuppressWarnings("unchecked")
  @Test
  void testUpdateOrdersPrice() {
    var order1 = orderMock();
    var order2 = orderMock();
    var order3 = orderMock();
    order1.setNumber("5510000555");
    order2.setNumber("5510000556");
    order3.setNumber("5510000557");
    List<Order> orders = List.of(order1, order2, order3);
    when(orderRepository.findAllByBrandIdAndActiveAndNumberIn(anyLong(), anyBoolean(), anyList()))
            .thenReturn(orders);
    orderService.updateOrders(brandMock().getId(),  orders.stream().map(Order::getNumber).toList());
    ArgumentCaptor<List<Order>> captor = ArgumentCaptor.forClass(List.class);
    verify(orderRepository, times(1)).saveAll(captor.capture());
    List<Order> savedObjects = captor.getValue();
    assertEquals( BigDecimal.valueOf(6000.0), savedObjects.get(0).getNetVehiclePrice());
  }

  @Test
  void testUpdateOrdersPrice_whenOrdersNull() {
    List<String> list = new ArrayList<>();
    when(orderRepository.findAllByBrandIdAndActive(ID, ACTIVE)).thenReturn(null);
    assertThrows(EntityNotFoundException.class, ()-> orderService.updateOrders(ID, list));
  }

  @Test
  void testCreateOrderRequest() {
    when(masterDataService.findAllByPortfolioIdAndActive(anyLong(), anyBoolean())).thenReturn(masterDataMock());
    CreateOrderRequestDto dto = orderService.createOrderRequest(123L);
    assertEquals(BLANK, dto.getExternalReferenceNumber());
    assertEquals(BigDecimal.valueOf(10.0), dto.getBaseVehiclePrice());
    assertEquals(110, dto.getTotalVehiclePrice());
    assertEquals(150, dto.getDeltaWeight());
  }

  @Test
  void testCreateOrderRequest_whenPortfolioMissing() {
    when(masterDataService.findAllByPortfolioIdAndActive(anyLong(), anyBoolean())).thenReturn(null);
    RuntimeException rt = assertThrows(EntityNotFoundException.class, ()-> orderService.createOrderRequest(123L));
    assertEquals("No active portfolio is available for the ID: 123", rt.getMessage());
  }

  @Test
  void testfindByOrderNumber() {
    when(orderRepository.findByExternalReferenceNumberAndActive(anyString(), anyBoolean()))
            .thenReturn(Optional.of(orderMock()));
    Optional<Order> order = orderService.findByOrderNumber("123");
    assertTrue(order.isPresent());
    assertEquals(ID, order.get().getId());
  }

  @Test
  void testCalculateBodybuilderWorkCost() {
    Map<String, Double> map = new HashMap<>();
    map.put("A", 100d);
    map.put("B", 100d);
    when(zwangsVerbindungService.findAllByBodyBuilderCriteria(anyList(), any(), anyString(), any()))
            .thenReturn(map);
    Double sum = orderService.calculateBodybuilderWorkCost(getOptions(), "42200101", LocalDate.now());
    assertEquals(200d, sum );
  }

  @Test
  void testGenerateCommissionNumber_whenPrefixIs420() {
    when(orderRepository.getNextSequence(List.of("420"), brandMock().getId(), 2029)).thenReturn("8910012344");
    String commissionNumber = orderService.generateCommissionNumber("4206723", brandMock(), 2029);
    assertEquals("8910012345", commissionNumber);
  }

  @Test
  void testGenerateCommissionNumber_whenPrefixIs447() {
    when(orderRepository.getNextSequence(List.of("447"), brandMock().getId(), 2029)).thenReturn("8910012344");
    String commissionNumber = orderService.generateCommissionNumber("4476723", brandMock(), 2029);
    assertEquals("5910012345", commissionNumber);
  }

  @Test
  void testGenerateCommissionNumber_whenPrefixIs907() {
    when(orderRepository.getNextSequence(List.of("907", "910"), brandMock().getId(),2029)).thenReturn("8910012344");
    String commissionNumber = orderService.generateCommissionNumber("9076723", brandMock(), 2029);
    assertEquals("7910012345", commissionNumber);
  }

  @Test
  void testGenerateCommissionNumber_whenPrefixIs910() {
    when(orderRepository.getNextSequence(List.of("907","910"), brandMock().getId(), 2029)).thenReturn("8910012344");
    String commissionNumber = orderService.generateCommissionNumber("9106723", brandMock(), 2029);
    assertEquals("7910012345", commissionNumber);
  }

  @Test
  void testGenerateCommissionNumber_whenOrderIsNotPresent() {
    String[] cn = {"012344"};
    when(orderRepository.getNextSequence(List.of("420"), brandMock().getId(), 2029)).thenReturn(null);
    when(brandRepository.findCommissionNumberRangeById(brandMock().getId())).thenReturn(cn);
    String commissionNumber = orderService.generateCommissionNumber("4206723", brandMock(), 2029);
    assertEquals("8910012344", commissionNumber);
  }

  @Test
  void testGenerateCommissionNumber_whenCNNotPresent() {
    var brand = brandMock();
    when(orderRepository.getNextSequence(List.of("420"), brandMock().getId(), 2025)).thenReturn(null);
    RuntimeException rt = assertThrows(IllegalArgumentException.class, ()-> orderService.generateCommissionNumber("999", brand, 2025));
    assertEquals("Unknown baumuster prefix: 999", rt.getMessage());
  }

  @Test
  void testUpdateSixtOrdersWithColorCodes() {
    var portfolio = masterDataMock();
    portfolio.setPortfolioId(123456L);
    var order1 = orderMock();
    order1.setPortfolioId(123456L);
    var options = order1.getVehicleConfiguration().getVehicleConfigurationEquipments().stream().peek(code -> code.setCodeType("1")).collect(Collectors.toList());
    order1.getVehicleConfiguration().setVehicleConfigurationEquipments(options);
    var orders = new ArrayList<>(List.of(order1));
    when(brandService.findByName(any())).thenReturn(brandMock());
    when(orderRepository.findAllByActiveAndBrand_Id(true, brandMock().getId())).thenReturn(orders);
    when(masterDataService.findAllPortfoliosByIds(anySet(), anyLong())).thenReturn(List.of(portfolio));
    orderService.updateSixtOrdersWithColorCodes();
    var newOptions = orders.get(0).getVehicleConfiguration().getVehicleConfigurationEquipments();
    assertEquals(3, newOptions.size());
    assertTrue(newOptions.stream().anyMatch(code -> code.getCode().equals("9147")));
  }

  @Test
  void testCreateFromMasterData() {
    when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());
    when(masterDataService.findById(anyLong())).thenReturn(masterDataMock());
    when(ccsService.getBaseVehicleInformation(any(), any(), any(), any())).thenReturn(salesRefConfigurationDtoMock());
    when(orderStatusService.determineStatus(any())).thenReturn(orderStatusMock());
    when(orderRepository.saveAll(any())).thenReturn(List.of(orderMock()));
    when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong()))
        .thenReturn(deliveryLocationMock());
    var orders = orderService.createFromMasterData(mockMasterDataOrderRequest());
    assertEquals(1, orders.size());
  }

  @Test
  void testCreate_EuraMobil_CustomerNumberMissing() {
    var rmhRequest = createRmhMockData();
    rmhRequest.setRmhData(RMHData.builder().build());
    var exception = assertThrows(RmhOrderValidationException.class, () ->
            orderService.create("123",rmhRequest));
    assertEquals("Order failed validation.", exception.getMessage());
  }

  @Test
  void testCreate_EuraMobil_CustomerValidationFailed() {
    var rmhRequest = createRmhMockData();
    var exception = assertThrows(RmhOrderValidationException.class, () ->
            orderService.create("12",rmhRequest));
    assertEquals("Order failed validation.", exception.getMessage());
  }

  @Test
  void testCreate_EuraMobil_ExternalReferenceNumberValidationFailed() {
    var rmhRequest = createRmhMockData();
    when(orderRepository.existsByExternalReferenceNumberAndStatus_StateNotIn(
            "mockValue2", List.of(StatusState.NOT_BUILDABLE, StatusState.INVALID_ORDER))
    ).thenReturn(true);
    var exception = assertThrows(RmhOrderValidationException.class, () ->
            orderService.create("123",rmhRequest));
    assertEquals("Order failed validation.", exception.getMessage());
  }

  @Test
  void testCreate_EuraMobil_DataCatalogIdMissing() {
    var rmhRequest = createRmhMockData();
    rmhRequest.getOrderData().setDataCatalogId(null);
    var brand = brandMock();
    when(orderRepository.existsByExternalReferenceNumberAndStatus_StateNotIn(
            "mockValue2", List.of(StatusState.NOT_BUILDABLE, StatusState.INVALID_ORDER))
    ).thenReturn(false);
    when(brandService.findByCustomerNumber("123"))
            .thenReturn(brand);
    var exception = assertThrows(RmhOrderValidationException.class, () ->
            orderService.create("123",rmhRequest));
    assertEquals("Order failed validation: data catalog id is missing", exception.getMessage());
  }

  @Test
  void testCreate_EuraMobil_DeliveryLocationMissing() {
    var rmhRequest = createRmhMockData();
    rmhRequest.getRmhData().setCatalogDeliveryLocations(new ArrayList<>());
    var brand = brandMock();
    var masterData = masterDataMock();
    when(orderRepository.existsByExternalReferenceNumberAndStatus_StateNotIn(
            "mockValue2", List.of(StatusState.NOT_BUILDABLE, StatusState.INVALID_ORDER))
    ).thenReturn(false);
    when(brandService.findByCustomerNumber("123"))
            .thenReturn(brand);
    when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(112L, ID))
            .thenReturn(masterData);
    when(orderOriginatorService.findByCode(ORDERING_API))
            .thenReturn(new OrderOriginator());
    var exception = assertThrows(RmhOrderValidationException.class, () ->
            orderService.create("123",rmhRequest));
    assertEquals("Order failed validation: delivery location key is missing", exception.getMessage());
  }

  @Test
  void testCreate_EuraMobil_DeliveryLocationNotValid() {
    var rmhRequest = createRmhMockData();
    rmhRequest.getRmhData().setCatalogDeliveryLocations(List.of(
            new com.mercedesbenz.om.common.dto.request.rmh.DeliveryLocation("key")
    ));
    var brand = brandMock();
    var masterData = masterDataMock();
    masterData.setDeliveryLocation(DeliveryLocation.builder()
                                          .id(623L)
                                          .tosKey("123")
                                          .baumuster("9078")
                                          .name("Test Location")
                                          .active(false)
                                          .build());
    when(orderRepository.existsByExternalReferenceNumberAndStatus_StateNotIn(
            "mockValue2", List.of(StatusState.NOT_BUILDABLE, StatusState.INVALID_ORDER))
    ).thenReturn(false);
    when(brandService.findByCustomerNumber("123"))
            .thenReturn(brand);
    when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(112L, ID))
            .thenReturn(masterData);
    when(orderOriginatorService.findByCode(ORDERING_API))
            .thenReturn(new OrderOriginator());
    when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong()))
            .thenThrow(new EntityNotFoundException("Saving not possible. Please provide the delivery location for the respective baumuster ", BAUMUSTER));
    var exception = assertThrows(RmhOrderValidationException.class, () ->
            orderService.create("123",rmhRequest));
    assertEquals("Order failed validation: Delivery location not valid", exception.getMessage());
  }

  @Test
  void testCreate_EuraMobil_BuildabilityCheckException() throws JsonProcessingException {
    var rmhRequest = createRmhMockData();
    rmhRequest.getRmhData().setCatalogDeliveryLocations(List.of(
            new com.mercedesbenz.om.common.dto.request.rmh.DeliveryLocation("key")
    ));
    var date = LocalDate.now();
    rmhRequest.getOrderData().setRequestedCustomerDeliveryDateFrom(date);
    rmhRequest.getOrderData().setRequestedCustomerDeliveryDateTo(date);

    var brand = brandMock();
    brand.setPrebooking(ACTIVE);
    brand.setAfabAreaCode(Integer.valueOf(CONSUMING_MARKET_507));
    var masterData = masterDataMock();
    masterData.setBaumuster(BAUMUSTER);

    var order = orderMock();
    var objectMapper = mock(ObjectMapper.class);
    when(orderRepository.existsByExternalReferenceNumberAndStatus_StateNotIn(
            "mockValue2", List.of(StatusState.NOT_BUILDABLE, StatusState.INVALID_ORDER))
    ).thenReturn(false);
    when(brandService.findByCustomerNumber("123"))
            .thenReturn(brand);
    when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(112L, ID))
            .thenReturn(masterData);
  when(orderOriginatorService.findByCode(ORDERING_API))
          .thenReturn(new OrderOriginator());
  when(objectMapper.writeValueAsString(any()))
          .thenReturn("");
  when(deliveryLocationService.findByBaumusterAndBrandId(BAUMUSTER, ID))
          .thenReturn(DeliveryLocation.builder()
                  .id(1L)
                  .baumuster("9078")
                  .name("Test Location")
                  .active(true)
                  .build());
  when(orderRepository.findByExternalReferenceNumberAndActive(
          "mockValue2", ACTIVE)
  ).thenReturn(Optional.empty());
  when(priceProtectionService.getPricingDate(brand, date, date))
          .thenReturn(date);
    doThrow(new BuildabilityCheckException("Test-Check")).when(buildabilityService).check(
            any(), anyDouble(), anyDouble(), anyDouble(), any(),
            anyString(), any(), anyDouble(), anyDouble(), any(),
            any(), anyBoolean(), anyBoolean(), anyString()
    );
    when(statusService.determineStatus(any()))
            .thenReturn(OrderStatus.builder().state(StatusState.CREATED).build());
    when(orderRepository.save(any()))
            .thenReturn(order);
    var exception = assertThrows(RmhBuildabilityCheckException.class, () ->
            orderService.create("123",rmhRequest));
    verify(statusService, times(1))
            .determineStatus(any());
    assertEquals("Test-Check", exception.getMessage());
  }

  @Test
  void testCreate_EuraMobil_Valid() throws JsonProcessingException {
    var rmhRequest = createRmhMockData();
    rmhRequest.getRmhData().setCatalogDeliveryLocations(List.of(
            new com.mercedesbenz.om.common.dto.request.rmh.DeliveryLocation("key")
    ));
    var date = LocalDate.now();
    rmhRequest.getOrderData().setRequestedCustomerDeliveryDateFrom(date);
    rmhRequest.getOrderData().setRequestedCustomerDeliveryDateTo(date);

    var brand = brandMock();
    brand.setPrebooking(ACTIVE);
    brand.setAfabAreaCode(Integer.valueOf(CONSUMING_MARKET_507));
    var masterData = masterDataMock();
    masterData.setBaumuster(BAUMUSTER);

    var order = orderMock();
    var objectMapper = mock(ObjectMapper.class);
    when(orderRepository.existsByExternalReferenceNumberAndStatus_StateNotIn(
            "mockValue2", List.of(StatusState.NOT_BUILDABLE, StatusState.INVALID_ORDER))
    ).thenReturn(false);
    when(brandService.findByCustomerNumber("123"))
            .thenReturn(brand);
    when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(112L, ID))
            .thenReturn(masterData);
  when(orderOriginatorService.findByCode(ORDERING_API))
          .thenReturn(new OrderOriginator());
  when(objectMapper.writeValueAsString(any()))
          .thenReturn("");
  when(deliveryLocationService.findByBaumusterAndBrandId(BAUMUSTER, ID))
          .thenReturn(DeliveryLocation.builder()
                  .id(1L)
                  .baumuster("9078")
                  .name("Test Location")
                  .active(true)
                  .build());
  when(orderRepository.findByExternalReferenceNumberAndActive(
          "mockValue2", ACTIVE)
  ).thenReturn(Optional.empty());
  when(priceProtectionService.getPricingDate(brand, date, date))
          .thenReturn(date);
    doNothing().when(buildabilityService).check(
            any(), anyDouble(), anyDouble(), anyDouble(), any(),
            anyString(), any(), anyDouble(), anyDouble(), any(),
            any(), anyBoolean(), anyBoolean(), anyString()
    );
    when(ccsService.getVehicleConfig(anyString(), any(), any()))
            .thenReturn(VehicleConfigDto.builder()
                    .vehicleComponents(new ArrayList<>())
                    .componentCategories(new ArrayList<>())
                    .basePrice(BasePriceDto.builder().build())
                    .build());
    when(ccsService.getBaseVehicleInformation(anyString(), anyString(), anyString(), anyString()))
            .thenReturn(SalesRefConfigurationDto.builder()
                    .brand(CcsBrandDto.builder().build())
                    .vehicleBody(VehicleBodyDto.builder().build())
                    .vehicleClass(VehicleClassDto.builder().build())
                    .build());
    when(brandOrderInfoService.getOrderTransmissionSettings(ID))
            .thenReturn(BrandAdditionalOrderInfo.builder()
                    .orderMatching(OrderMatching.builder()
                            .matchingCriteria(List.of(MatchingCriteria.builder()
                                            .baumuster(BAUMUSTER)
                                    .build()))
                            .deliveryDateAccuracy("test")
                            .automatedOrderMatching(ACTIVE)
                            .build())
                    .build());
    when(vanDCDataRepository.findAllByBaumusterAndOrderingMarketAndModelYearIsNullOrEmpty(
            BAUMUSTER, CONSUMING_MARKET_507, "test", date, "customerNumber",new ArrayList<>(), false
    )).thenReturn(new ArrayList<>());
    when(statusService.findStatusByState(StatusState.ORDER_MATCHING_FAILED))
            .thenReturn(OrderStatus.builder()
                    .state(StatusState.ORDER_MATCHING_FAILED)
                    .build());
    when(orderRepository.save(any()))
            .thenReturn(order);
    doNothing().when(automatedOrderTransmissionService)
            .transmitOrders(ID, List.of(order));
    var response = orderService.create("123",rmhRequest);

    assertEquals(order.getId(), response.getId());
    verify(statusService, times(1))
            .findStatusByState(StatusState.ORDER_MATCHING_FAILED);
    var captor = ArgumentCaptor.forClass(Order.class);
    verify(orderRepository, times(1))
            .save(captor.capture());
    verify(automatedOrderTransmissionService, times(1))
            .transmitOrders(ID, List.of(order));
    assertEquals(StatusState.ORDER_MATCHING_FAILED, captor.getValue().getStatus().getState());
  }

  @Test
  void testBwfps_check_whenMultipleRanges() {
    var request = apiV1BwfpsOrderRequestMock();
    when(brandService.findByCustomerNumber(anyString())).thenReturn(brandMock());
    var m1 = masterDataMock();
    var m2 = masterDataMock();
    m2.setRange("VS40");
    when(masterDataService.findAllByCustomerModelName(anyString(), anyLong())).thenReturn(List.of(m1, m2));
    RuntimeException rt = assertThrows(PortfolioValidationException.class, ()-> orderService.check("123", request));
    assertEquals("Range is ambiguous", rt.getMessage());
  }

  @Test
  void testBwfps_check() {
    when(brandService.findByCustomerNumber(anyString())).thenReturn(brandMock());
    var m1 = masterDataMock();
    when(bwfpsProperty.rcvprn()).thenReturn(1L);
    when(masterDataService.findAllByCustomerModelName(anyString(), anyLong())).thenReturn(List.of(m1));
    when(orderRequestValidationRepository.findByRangeAndBrandIdAndActive(anyString(), anyLong(), anyBoolean()))
            .thenReturn(Optional.ofNullable(OrderRequestValidation.builder().requestedDeliveryLeadTime(1L).build()));
    var orders = orderService.check("123",apiV1BwfpsOrderRequestMock());
    assertEquals("1", orders.getIdoc().getBegin());
    assertEquals(SNDPRN, orders.getIdoc().getEdiDc40().getSndprn());
    assertEquals(RCVPRN, orders.getIdoc().getEdiDc40().getRcvprn());
    assertEquals(4, orders.getIdoc().getE1edp01().getZdbmVehicleIDoc().getZdbmkText1().getTdId());
    assertEquals(5, orders.getIdoc().getE1edk01().getBelnr());

  }

  @Test
  void testBwfps_check_whenPkw() {
    when(brandService.findByCustomerNumber(anyString())).thenReturn(brandMock());
    var m1 = masterDataMock();
    when(bwfpsProperty.rcvprn()).thenReturn(1L);
    when(masterDataService.findAllByCustomerModelName(anyString(), anyLong())).thenReturn(List.of(m1));
    when(orderRequestValidationRepository.findByRangeAndBrandIdAndActive(anyString(), anyLong(), anyBoolean()))
            .thenReturn(Optional.ofNullable(OrderRequestValidation.builder().requestedDeliveryLeadTime(1L).build()));
    when(pkwEcktypeService.existsByEcktype(anyString())).thenReturn(true);
    var req = apiV1BwfpsOrderRequestMock();
    req.getIdoc().getE1edp01().setZdbmOptionsIdoc(List.of(ZdbmOption.builder()
            .zz0068("A")
            .zzk0012("B")
            .zzk0010("C").build()));
    var orders = orderService.check("123", req);
    assertEquals(10, orders.getIdoc().getE1edp01().getZdbmVehicleIDoc().getZdbmkText1().getBedarfNr());
  }

  @Test
  void bwfpsCreateOrUpdateOrderAPITest_whenPkw() throws JsonProcessingException {
    var customerNumber = "CN01";
    var request = apiV1BwfpsOrderRequestMock();
    var order = orderMock();
    var brand = brandMock();
    order.setStatus(OrderStatus.builder()
            .color(GREY)
            .active(true)
            .build());
    when(brandService.findByCustomerNumber(customerNumber))
            .thenReturn(brand);
    when(orderRepository.findAllByExternalReferenceNumber(String.valueOf(BEDARF_NUM)))
            .thenReturn(List.of(order));
    when(orderOriginatorService.findByCode(ORDERING_API))
            .thenReturn(OrderOriginator.builder()
                    .active(true)
                    .build());
    var objectMapper = mock(ObjectMapper.class);
    when(orderRepository.getNextSequence(List.of("907", "910"), brand.getId(),2024))
            .thenReturn("7490712345");
    when(objectMapper.writeValueAsString(any()))
            .thenReturn("Request");
    when(masterDataService.findAllByCustomerModelName(anyString(), anyLong()))
            .thenReturn(List.of(masterDataMock()));
    when(bwfpsProperty.rcvprn()).thenReturn(1L);
    doNothing().when(buildabilityService)
            .check(any(), anyDouble(), anyDouble(),
                    anyDouble(), any(), anyString(), any(), anyDouble(), anyDouble(), any(), any(),
                    anyBoolean(), anyBoolean(), anyString());
    when(ccsService.getVehicleConfig(anyString(), anyString(), anyString()))
            .thenReturn(vehicleConfigDtoMock());
    when(statusService.determineStatus(any())).thenReturn(orderStatusMock());
    when(orderRepository.save(any())).thenReturn(orderMock());
    when(orderRequestValidationRepository.findByRangeAndBrandIdAndActive(anyString(), anyLong(),
            anyBoolean())).thenReturn(
            Optional.ofNullable(orderRequestValidationMock()));
    when(priceProtectionService.getPricingDate(brand, LocalDate.now(), LocalDate.now()))
            .thenReturn(LocalDate.now());
    when(pkwEcktypeService.existsByEcktype(anyString())).thenReturn(true);
    request.getIdoc().getE1edp01().setZdbmOptionsIdoc(List.of(ZdbmOption.builder()
            .zz0068("A")
            .zzk0012("B")
            .zzk0010("C").build()));
    var response = orderService.create(customerNumber, request);
    assertEquals(SNDPRN, response.getSndprn());
    assertEquals(BELNR, response.getCustomerRefNo());
  }

  @Test
  void bwfpsCreateOrUpdateOrderAPITest_whenLeasing() throws JsonProcessingException {
    var customerNumber = "CN01";
    var request = apiV1BwfpsOrderRequestMock();
    var order = orderMock();
    var brand = brandMock();
    order.setStatus(OrderStatus.builder()
            .color(GREY)
            .active(true)
            .build());
    when(brandService.findByCustomerNumber(customerNumber))
            .thenReturn(brand);
    when(orderRepository.findAllByExternalReferenceNumber(String.valueOf(BEDARF_NUM)))
            .thenReturn(List.of(order));
    when(orderOriginatorService.findByCode(ORDERING_API))
            .thenReturn(OrderOriginator.builder()
                    .active(true)
                    .build());
    var objectMapper = mock(ObjectMapper.class);
    when(orderRepository.getNextSequence(List.of("907", "910"), brand.getId(), 2024))
            .thenReturn("7490712345");
    when(objectMapper.writeValueAsString(any()))
            .thenReturn("Request");
    when(masterDataService.findAllByCustomerModelName(anyString(), anyLong()))
            .thenReturn(List.of(masterDataMock()));
    when(bwfpsProperty.rcvprn()).thenReturn(1L);
    doNothing().when(buildabilityService)
            .check(any(), anyDouble(), anyDouble(),
                    anyDouble(), any(), anyString(), any(), anyDouble(), anyDouble(), any(), any(),
                    anyBoolean(), anyBoolean(), anyString());
    var ccsData = vehicleConfigDtoMock();
    ccsData.setVehicleComponents(List.of(SelectableOptionCodeDto.builder()
            .code("Code")
            .rebatable(false)
            .legacyCodeType("5")
            .build()));
    when(ccsService.getVehicleConfig(anyString(), anyString(), anyString()))
            .thenReturn(ccsData);
    when(statusService.determineStatus(any())).thenReturn(orderStatusMock());
    when(orderRepository.save(any())).thenReturn(orderMock());
    when(orderRequestValidationRepository.findByRangeAndBrandIdAndActive(anyString(), anyLong(),
            anyBoolean())).thenReturn(
            Optional.ofNullable(orderRequestValidationMock()));
    when(priceProtectionService.getPricingDate(brand, LocalDate.now(), LocalDate.now()))
            .thenReturn(LocalDate.now());
    when(pkwEcktypeService.existsByEcktype(anyString())).thenReturn(false);
    when(zwangsVerbindungService.findAllABHCodesByAbhType(any())).thenReturn(List.of("Code"));
    when(ibisNumberMappingRepository.findActiveByIbisNumberMatchCriteria(anyString(), any(), anyLong(), anyBoolean()))
            .thenReturn(List.of(IbisNumberMapping.builder().ibisNumber("ibis123").vehiclesLeft(10).build()));
    request.getIdoc().getE1edp01().setZdbmContractsIDoc(ZdbmContractsIDoc.builder().vbez("Leasing").build());
    var response = orderService.create(customerNumber, request);
    assertEquals(SNDPRN, response.getSndprn());
    assertEquals(BELNR, response.getCustomerRefNo());
  }

  public static ApiV1RmhOrderRequest createRmhMockData() {
    RMHData mockRmhData =  RMHData.builder()
            .customerNumber("123")
            
            .build();

    OrderData mockOrderData =  OrderData.builder()
            .orderId("mockValue1")
            .externalOrderId("mockValue2")
            .dataCatalogId(112L)
            .requestedCustomerDeliveryDateTo(REQUESTED_DELIVERY_DATE)  
            .requestedCustomerDeliveryDateFrom(REQUESTED_DELIVERY_DATE)    
            .build();

    return  ApiV1RmhOrderRequest.builder()
            .rmhData(mockRmhData)
            .orderData(mockOrderData)
            .build();
  }

  private MasterDataOrderRequest mockMasterDataOrderRequest(){
    return MasterDataOrderRequest.builder()
            .masterDataId(123L)
            .vehiclesToOrder(2)
            .requestedDeliveryDate(LocalDate.of(2025,3,22)).build();
  }

  private Pageable getPageableMock(){
    return PageRequest.of(1, 10, Sort.by(Sort.Direction.fromString("desc"), "sort"));
  }

  private DeliveryLocation deliveryLocationMock(){
    return DeliveryLocation.builder()
            .id(623L)
            .baumuster("9078")
            .tosKey("123")
            .name("Test Location")
            .active(true)
            .brand(brandMock())
            .build();
  }


  @SneakyThrows
  private Order orderMock() {
    return Order.builder()
                .id(ID)
                .number(NUMBER)
                .abhRelevant(ACTIVE)
                .orderingMarket(ORDERING_MARKER)
                .consumingMarket(CONSUMING_MARKET)
                .isValid(TRUE)
                .validatedOn(LocalDate.now())
                .discountEquipment(DISCOUNT_EQUIPMENT)
                .discountBaseVehicle(DISCOUNT_BASE_VEHICLE)
                .status(orderStatusMock())
                .active(TRUE)
                .brand(brandMock())
                .status(orderStatusMock())
                .createdInAfab(false)
                .visible(true)
                .portfolioId(ID)
                .deltaWeight(200.0)
                .approvedConfig(VehicleConfiguration.builder()
                        .vehicleConfigurationEquipments(getOptions())
                        .build())
                .vehicleConfiguration(VehicleConfiguration.builder()
                        .vehicleConfigurationEquipments(getOptions())
                        .build())
                .addedOptions(getAddedOptions())
                .initConfig(VehicleConfiguration.builder()
                      .vehicleConfigurationEquipments(new ArrayList<>())
                      .build())
                .baseVehiclePrice(BigDecimal.valueOf(12000))
                .build();
  }
  
	private List<VehicleConfigurationEquipmentDto> getOptions() {
		VehicleConfigurationEquipmentDto option1 = new VehicleConfigurationEquipmentDto();
		option1.setCode(CODE);
		option1.setCodeType("1");
		option1.setPriceInformation(PriceInformationDto.builder().price(30.0).netPrice(33.0).build());
		VehicleConfigurationEquipmentDto option2 = new VehicleConfigurationEquipmentDto();
		option2.setCode(CODE_2);
		option2.setCodeType(COLOR_CODE);
		option2.setPriceInformation(PriceInformationDto.builder().price(20.0).netPrice(23.0).build());
		return List.of(option1, option2);

	}

	private List<VehicleConfigurationEquipmentDto> getAddedOptions() {
		VehicleConfigurationEquipmentDto addedOptions = new VehicleConfigurationEquipmentDto();
		addedOptions.setCode(CODE);
		addedOptions.setCodeType("1");
		return List.of(addedOptions);
	}

  private OrderStatus orderStatusMock() {
    return OrderStatus.builder()
                      .id(ID_ORDER_STATUS)
                      .code("code")
                      .color(GREY)
                      .active(TRUE)
                      .state(StatusState.CREATED)
                      .build();
  }

  private ApiV1BwfpsOrderRequest apiV1BwfpsOrderRequestMock() {
    return ApiV1BwfpsOrderRequest.builder()
                                 .idoc(IDoc.builder()
                                           .e1edk01(E1edk01.builder()
                                                           .recipntNo(RECIPNT_NO)
                                                           .belnr(BELNR)
                                                           .build())
                                           .e1edka01(new ArrayList<>())
                                           .e1edp01(E1edp01.builder()
                                                           .zdbmPreisIDoc(ZdbmPreisIDoc.builder()
                                                                                       .dbmModPurcPrice(
                                                                                           10d)
                                                                                       .zdbmFleetNpFzg(
                                                                                           10d)
                                                                                       .build())
                                                           .zdbmEkpoIdoc(Zdbmekpod.builder()
                                                                                  .herstBestCode(
                                                                                      HERST_BEST_CODE)
                                                                                  .build())
                                                           .zdbmVehicleIDoc(
                                                               ZdbmVehicleIDoc.builder()
                                                                              .date(LocalDate.now())
                                                                              .upeFzg(100d)
                                                                              .npFzg(20d)
                                                                              .zdbmkText1(
                                                                                  ZdbmKText1.builder()
                                                                                            .tdId(
                                                                                                TD_ID)
                                                                                            .zdbmText2(
                                                                                                ZdbmText2.builder()
                                                                                                         .tdLine(
                                                                                                             TD_LINE)
                                                                                                         .build())
                                                                                            .build())
                                                                              .bedarfNum(BEDARF_NUM)
                                                                              .build())
                                                           .zdbmOptionsIdoc(List.of())
                                                           .build())
                                           .ediDc40(Edidc40.builder()
                                                           .sndprn(SNDPRN)
                                                           .rcvprn(RCVPRN)
                                                           .build())
                                           .build())
                                 .build();
  }

	private List<VanDCData> mockVandcData() {
		VanDCData data = new VanDCData();
		data.setCommissionNumber("7450705720");
		data.setBaumuster("ABC");
		data.setOrderConfigEquipments(getOrderConfig());
		return List.of(data);
	}

	private List<OrderConfigEquipment> getOrderConfig() {
		OrderConfigEquipment config1 = new OrderConfigEquipment();
		config1.setCode(CODE);
		config1.setCodeType(CODE_TYPE);
		OrderConfigEquipment config2 = new OrderConfigEquipment();
		config2.setCode(CODE_2);
		config2.setCodeType(COLOR_CODE);
		OrderConfigEquipment config3 = new OrderConfigEquipment();
		config3.setCode("Y51");
		config3.setCodeType(CODE_TYPE);
		return List.of(config1, config2, config3);
	}

	private BrandAdditionalOrderInfo getBrandAdditionalOrderInfo() {
		BrandAdditionalOrderInfo info = new BrandAdditionalOrderInfo();
		OrderMatching orderMatch = new OrderMatching();
		orderMatch.setDeliveryDateAccuracy(LocalDate.now().toString());
		orderMatch.setAutomatedOrderMatching(true);
		MatchingCriteria criteria = new MatchingCriteria();
		criteria.setBaumuster("ABC");
		criteria.setCode("Y50");
		MatchingCriteria criteria2 = new MatchingCriteria();
		criteria2.setBaumuster("F80");
		criteria2.setCode("S40");
		orderMatch.setMatchingCriteria(List.of(criteria, criteria2));
		info.setOrderMatching(orderMatch);
		return info;
	}

  private MasterData masterDataMock() {
    return MasterData
        .builder()
        .id(ID)
        .active(TRUE)
        .discountEquipment(DISCOUNT_EQUIPMENT)
        .discountBaseVehicle(DISCOUNT_BASE_VEHICLE)
        .availableToOrder(TRUE)
        .range("VS30")
        .deliveryLocation(DeliveryLocation.builder()
                                          .id(623L)
                                          .tosKey("123")
                                          .baumuster("9078")
                                          .name("Test Location")
                                          .active(true)
                                          .build())
        .configuration(Configuration.builder()
                                    .basePrice(10d)
                                    .options(List.of(
                                        SelectableOptionCodeDto
                                            .builder()
                                            .code("DL1")
                                            .codeType("0")
                                            .hidden(Boolean.FALSE)
                                            .selected(Boolean.FALSE)
                                            .priceInformation(PriceInformationDto.builder().netPrice(100d).build())
                                            .build(),
                                        SelectableOptionCodeDto
                                            .builder()
                                            .code("DL2")
                                            .codeType("0")
                                            .hidden(Boolean.FALSE)
                                            .selected(Boolean.FALSE)
                                            .priceInformation(PriceInformationDto.builder().netPrice(100d).build())
                                            .build(),
                                            SelectableOptionCodeDto
                                                    .builder()
                                                    .code("9147")
                                                    .codeType("2")
                                                    .hidden(Boolean.FALSE)
                                                    .selected(TRUE)
                                                    .priceInformation(PriceInformationDto.builder().netPrice(100d).build())
                                                    .build()
                                    ))
                                    .contractPrice(12000d)
                                    .active(ACTIVE)
                                    .deltaWeight(WeightDto.builder().amount(150d).build())
                                    .build())
        .baumuster(BAUMUSTER)
        .nst(NATIONAL_SALES_TYPE)
        .isValid(true)
        .validFrom(LocalDate.now()
                            .minusDays(2))
        .validTo(LocalDate.now()
                          .plusDays(2))
        .country(Country.builder()
                        .isoCountryCode(GERMANY_ISO_CODE)
                        .build())
        .portfolioId(ID)
        .brand(brandMock())
        .build();
  }

  private Country countryMock() {
	 return Country.builder()
      .isoCountryCode(GERMANY_ISO_CODE)
      .build();
  }

  private Brand brandMock() {
    return Brand.builder()
                .id(ID)
                .name("BWFPS")
                .targetMarket(CONSUMING_MARKET)
                .active(ACTIVE)
                .afabAreaCode(100)
                .enhancedPrebooking(false)
                .plausibilityRules(false)
                .prebooking(false)
                .customerNumber("customerNumber")
                .organization(orgMock())
                .build();
  }
  
  private Organization orgMock() {
		return Organization.builder()
				.organizationLevel(OrganizationLevel.DE)
				.build();
	}

  private OrderRequestValidation orderRequestValidationMock() {
    return OrderRequestValidation.builder()
                                 .id(ID)
                                 .active(ACTIVE)
                                 .brand(brandMock())
                                 .range("VS30")
                                 .buildabilityCheckLeadTime(0L)
                                 .requestedDeliveryLeadTime(0L)
                                 .build();
  }

  private ApiV1OrderRequest apiV1OrderRequest() {
    return ApiV1OrderRequest
        .builder()
        .portfolioId(PORTFOLIO_ID)
        .orderNumber(ORDER_NUMBER)
        .orderingMarket(ORDERING_MARKER)
        .consumingMarket(CONSUMING_MARKET)
        .plantId("123")
        .orderIsValid(TRUE)
        .orderStatus(OrderStatusDto.builder()
                                   .id(ID_ORDER_STATUS)
                                   .code("code")
                                   .color("GREY")
                                   .active(TRUE)
                                   .build())
        .deliveryLocation(OrderDeliveryLocation.builder()
                                               .tosKey("AH123")
                                               .locationName("name")
                                               .build())
        .vehicleContracts(VehicleContracts.builder()
                                          .contractPrice(100.0d)
                                          .contractParty(ContractPartyDto.builder()
                                                                         .contractPartyId("adc123")
                                                                         .build())
                                          .requestedDeliveryDateFrom(REQUESTED_DELIVERY_DATE)
                                          .requestedDeliveryDateTo(
                                              REQUESTED_DELIVERY_DATE.plusDays(1))
                                          .build())
        .vehicleConfiguration(VehicleConfiguration.builder()
                                                  .vehicleConfigurationEquipments(
                                                      List.of(VehicleConfigurationEquipmentDto
                                                          .builder()
                                                          .code("AD1")
                                                          .codeType("0")
                                                          .hidden(Boolean.FALSE)
                                                          .priceInformation(PriceInformationDto
                                                              .builder()
                                                              .netPrice(PRICE)
                                                              .build())
                                                          .build()))
                                                  .build())
        .vin("123")
        .totalVehiclePrice(100.0d)
        .baseVehiclePrice(80.0d)
        .isLeasing(Boolean.FALSE)
        .deltaWeight(ZERO)
        .build();
  }

  private VehicleConfigDto vehicleConfigDtoMock() {
    return VehicleConfigDto
        .builder()
        .basePrice(BasePriceDto.builder()
                               .netPrice(PRICE)
                               .price(PRICE)
                               .build())
        .vehicleComponents(List.of(SelectableOptionCodeDto.builder()
                                                          .code("Code")
                                                          .rebatable(false)
                                                          .legacyCodeType("C")
                                                          .build()))
        .healingInformation(HealingInformationDto.builder()
                                                 .addedComponents(List.of(
                                                     HealingComponentDto
                                                         .builder()
                                                         .code(CODE)
                                                         .codeType(CODE_TYPE)
                                                         .build()
                                                 ))
                                                 .removedComponents(Collections.emptyList())
                                                 .healed(true)
                                                 .build())
        .componentCategories(List.of(ComponentCategoryDto.builder()
                                                         .categoryName("SPECIAL_EQUIPMENT")
                                                         .categorySortId(0)
                                                         .subcategories(List.of())
                                                         .build()))
        .build();
  }

  private SalesRefConfigurationDto salesRefConfigurationDtoMock() {
    return SalesRefConfigurationDto
        .builder()
        .productGroup("abc")
        .brand(CcsBrandDto.builder()
                          .name("brand")
                          .build())
        .vehicleBody(VehicleBodyDto.builder()
                                   .bodyName("name")
                                   .build())
        .vehicleClass(VehicleClassDto.builder()
                                     .className("name")
                                     .build())
        .modelYear("2022")
        .name("name")
        .baureihe("baureihe")
        .build();
  }
  
  private OrderConfirmationStatus mockConfimationStatus() {
		return OrderConfirmationStatus.builder()
				.id(2l)
				.confirmationStatus("Request sent")
				.build();
}

  // Utility - reconcileOrderConfigs
  @Test
  void reconcileOrderConfigs_shouldSkipOrder_whenOrderNotFound() {
    // given
    String commissionNumber = "UNKNOWN_001";
    when(orderRepository.findByNumberAndActiveTrue(commissionNumber)).thenReturn(Optional.empty());

    // when – should not throw; exception is caught and logged as warning
    orderService.reconcileOrderConfigs(List.of(commissionNumber));

    // then
    verify(orderRepository, times(1)).findByNumberAndActiveTrue(commissionNumber);
    verify(orderRepository, times(0)).save(any());
  }

  @Test
  void reconcileOrderConfigs_shouldSkipCcsCall_whenNoAddedCodes() {
    // given – initConfig and vehicleConfiguration contain exactly the same codes
    String commissionNumber = "COMM_003";
    VehicleConfigurationEquipmentDto sharedOption = VehicleConfigurationEquipmentDto.builder()
        .code("A50").codeType("0").build();

    Order order = Order.builder()
        .id(1L)
        .number(commissionNumber)
        .active(true)
        .brand(brandMock())
        .vehicleConfiguration(VehicleConfiguration.builder()
            .vehicleConfigurationEquipments(List.of(sharedOption))
            .build())
        .initConfig(VehicleConfiguration.builder()
            .vehicleConfigurationEquipments(List.of(sharedOption))
            .build())
        .vehicleContracts(VehicleContracts.builder()
            .requestedDeliveryDateFrom(LocalDate.now().plusDays(30))
            .build())
        .build();

    when(orderRepository.findByNumberAndActiveTrue(commissionNumber)).thenReturn(Optional.of(order));

    // when
    orderService.reconcileOrderConfigs(List.of(commissionNumber));

    // then – no CCS call, no save
    verify(ccsService, times(0)).getVehicleConfig(anyString(), anyString(), anyString());
    verify(orderRepository, times(0)).save(any());
  }

  @Test
  void reconcileOrderConfigs_shouldSave_whenPriceDifferenceDetected() {
    // given – "B50" is an added code; CCS returns a different price
    String commissionNumber = "COMM_005";
    double oldPrice = 500.0;
    double newPrice = 600.0;

    VehicleConfigurationEquipmentDto initOption = VehicleConfigurationEquipmentDto.builder()
        .code("A50").codeType("0")
        .selected(true)
        .priceInformation(PriceInformationDto.builder().netPrice(0.0).build())
        .build();
    VehicleConfigurationEquipmentDto addedOption = VehicleConfigurationEquipmentDto.builder()
        .code("B50").codeType("0")
        .selected(true)
        .priceInformation(PriceInformationDto.builder().netPrice(oldPrice).build())
        .build();

    Brand brand = Brand.builder()
        .id(ID)
        .name("TEST_BRAND")
        .targetMarket(CONSUMING_MARKET)
        .active(ACTIVE)
        .organization(orgMock())
        .build();

    LocalDate deliveryDate = LocalDate.now().plusDays(30);
    Order order = Order.builder()
        .id(1L)
        .number(commissionNumber)
        .active(true)
        .brand(brand)
        .baumuster(BAUMUSTER)
        .nst(NATIONAL_SALES_TYPE)
        .pricingDate(deliveryDate)
        .requestedDeliveryDateFrom(deliveryDate)
        .vehicleContracts(VehicleContracts.builder()
            .requestedDeliveryDateFrom(deliveryDate)
            .build())
        .vehicleConfiguration(VehicleConfiguration.builder()
            .vehicleConfigurationEquipments(new ArrayList<>(List.of(initOption, addedOption)))
            .build())
        .initConfig(VehicleConfiguration.builder()
            .vehicleConfigurationEquipments(List.of(initOption))
            .build())
        .baseVehiclePrice(BigDecimal.valueOf(12000))
        .discountBaseVehicle(0.0)
        .discountEquipment(0.0)
        .build();

    PriceInformationDto newPriceInfo = PriceInformationDto.builder().netPrice(newPrice).build();
    VehicleConfigDto ccsConfig = VehicleConfigDto.builder()
        .vehicleComponents(List.of(
            SelectableOptionCodeDto.builder()
                .code("B50")
                .priceInformation(newPriceInfo)
                .build()))
        .build();

    when(orderRepository.findByNumberAndActiveTrue(commissionNumber)).thenReturn(Optional.of(order));
    when(ccsService.getVehicleConfig(anyString(), anyString(), anyString())).thenReturn(ccsConfig);
    when(orderRepository.save(any(Order.class))).thenReturn(order);

    // when
    orderService.reconcileOrderConfigs(List.of(commissionNumber));

    // then – price changed → save must be called once
    verify(orderRepository, times(1)).save(any(Order.class));
  }

  @Test
  void reconcileOrderConfigs_shouldNotSave_whenNoPriceDifferenceDetected() {
    // given – "B50" is an added code; CCS returns the same price
    String commissionNumber = "COMM_004";
    double existingPrice = 500.0;

    VehicleConfigurationEquipmentDto initOption = VehicleConfigurationEquipmentDto.builder()
        .code("A50").codeType("0").build();
    VehicleConfigurationEquipmentDto addedOption = VehicleConfigurationEquipmentDto.builder()
        .code("B50").codeType("0")
        .priceInformation(PriceInformationDto.builder().netPrice(existingPrice).build()).build();

    Order order = Order.builder()
        .id(1L).number(commissionNumber).active(true).brand(brandMock())
        .baumuster(BAUMUSTER).nst(NATIONAL_SALES_TYPE)
        .pricingDate(LocalDate.now().plusDays(30))
        .vehicleContracts(VehicleContracts.builder()
            .requestedDeliveryDateFrom(LocalDate.now().plusDays(30)).build())
        .vehicleConfiguration(VehicleConfiguration.builder()
            .vehicleConfigurationEquipments(List.of(initOption, addedOption)).build())
        .initConfig(VehicleConfiguration.builder()
            .vehicleConfigurationEquipments(List.of(initOption)).build())
        .baseVehiclePrice(BigDecimal.valueOf(12000))
        .discountBaseVehicle(0.0).discountEquipment(0.0).build();

    VehicleConfigDto ccsConfig = VehicleConfigDto.builder()
        .vehicleComponents(List.of(SelectableOptionCodeDto.builder()
            .code("B50")
            .priceInformation(PriceInformationDto.builder().netPrice(existingPrice).build()).build()))
        .build();

    when(orderRepository.findByNumberAndActiveTrue(commissionNumber)).thenReturn(Optional.of(order));
    when(ccsService.getVehicleConfig(anyString(), anyString(), anyString())).thenReturn(ccsConfig);

    // when
    orderService.reconcileOrderConfigs(List.of(commissionNumber));

    // then – price unchanged → no save
    verify(orderRepository, times(0)).save(any());
  }


  @Test
  void resetStatusOfOrder_shouldResetAllFieldsToNull_andSetNewStatus() {
    // given
    Order order = orderMock();
    order.setCreatedInAfab(true);
    order.setAfabProcessCount(5L);
    order.setOrderMatched(true);
    order.setNumber("12345");
    order.setErrorReason("some error");
    order.setApprovedConfig(VehicleConfiguration.builder().build());

    OrderStatus newStatus = OrderStatus.builder()
        .state(StatusState.NEW_ORDER_REQUEST_RECEIVED).build();
    when(statusService.findStatusByState(StatusState.NEW_ORDER_REQUEST_RECEIVED))
        .thenReturn(newStatus);

    // when – package-private method invoked via ReflectionTestUtils
    ReflectionTestUtils.invokeMethod(orderService, "resetStatusOfOrder", order);

    // then
    assertFalse(order.getCreatedInAfab());
    assertEquals(0L, order.getAfabProcessCount());
    assertNull(order.getNumber());
    assertNull(order.getErrorReason());
    assertNull(order.getApprovedConfig());
    assertEquals(newStatus, order.getStatus());
  }

  @Test
  void executeOrderMatching_shouldSaveAllOrders_afterProcessing() {
    // given
    Order order = orderMock();
    Brand brand = brandMock(); // prebooking=false → loop body skipped
    order.setBrand(brand);
    List<Long> orderIds = List.of(order.getId());

    when(orderRepository.findByIdIn(orderIds)).thenReturn(List.of(order));
    when(orderRepository.saveAll(anyList())).thenReturn(List.of(order));

    // when
    orderService.executeOrderMatching(orderIds);

    // then
    verify(orderRepository, times(1)).findByIdIn(orderIds);
    verify(orderRepository, times(1)).saveAll(anyList());
  }

  @Test
  void getForCommissionNumberActive_shouldReturnOrder_whenFound() {
    // given
    Order order = orderMock();
    when(orderRepository.findByNumberAndActiveTrue(NUMBER)).thenReturn(Optional.of(order));

    // when
    Optional<Order> result = orderService.getForCommissionNumberActive(NUMBER);

    // then
    assertTrue(result.isPresent());
    assertEquals(order.getId(), result.get().getId());
    verify(orderRepository, times(1)).findByNumberAndActiveTrue(NUMBER);
  }

  // ===== setStatusAndInsert =====

  @Test
  void setStatusAndInsert_shouldDetermineStatusAndInsertViaStatelessSession() {
    // given
    Order order = orderMock();
    OrderStatus determinedStatus = orderStatusMock();
    when(sessionFactory.openStatelessSession()).thenReturn(statelessSession);
    when(statelessSession.beginTransaction()).thenReturn(hibernateTransaction);
    when(statusService.determineStatus(order)).thenReturn(determinedStatus);

    // when
    Order result = ReflectionTestUtils.invokeMethod(orderService, "setStatusAndInsert", order);

    // then
    assertNotNull(result);
    assertEquals(determinedStatus, result.getStatus());
    verify(statelessSession, times(1)).insert(order);
    verify(hibernateTransaction, times(1)).commit();
    verify(statelessSession, times(1)).close();
  }


  @Test
  void setStatusAndInsertForFailure_shouldInsertOrderWithoutChangingStatus() {
    // given
    Order order = orderMock();
    order.setErrorReason("matching failed");
    when(sessionFactory.openStatelessSession()).thenReturn(statelessSession);
    when(statelessSession.beginTransaction()).thenReturn(hibernateTransaction);

    // when
    Order result = ReflectionTestUtils.invokeMethod(orderService, "setStatusAndInsertForFailure", order);

    // then
    assertNotNull(result);
    // status must NOT be changed by determineStatus
    verify(statusService, times(0)).determineStatus(any());
    verify(statelessSession, times(1)).insert(order);
    verify(hibernateTransaction, times(1)).commit();
    verify(statelessSession, times(1)).close();
  }

  @Test
  void getAllOrdersFromOrderDate_shouldReturnOrdersForGivenDates() {
    // given
    List<LocalDate> dates = List.of(LocalDate.now());
    Order order = orderMock();
    when(orderRepository.findByOrderDateAndActiveTrue(dates, ID)).thenReturn(List.of(order));

    // when
    List<Order> result = orderService.getAllOrdersFromOrderDate(dates, ID);

    // then
    assertNotNull(result);
    assertEquals(1, result.size());
    verify(orderRepository, times(1)).findByOrderDateAndActiveTrue(dates, ID);
  }

  @Test
  void getAllOrdersFromExtOrderId_shouldReturnOrdersForGivenExtOrderIds() {
    // given
    List<String> extOrderIds = List.of("EXT001", "EXT002");
    Order order = orderMock();
    when(orderRepository.findByExtOrderIdndActiveTrue(extOrderIds, ID)).thenReturn(List.of(order));

    // when
    List<Order> result = orderService.getAllOrdersFromExtOrderId(extOrderIds, ID);

    // then
    assertNotNull(result);
    assertEquals(1, result.size());
    verify(orderRepository, times(1)).findByExtOrderIdndActiveTrue(extOrderIds, ID);
  }
  
  @Test
  void getAllOrdersFromCommissionNumber_shouldReturnOrdersForGivenCommissionNumbers() {
    // given
    List<String> commissionNumbers = List.of("CN001", "CN002");
    Order order = orderMock();
    when(orderRepository.findByNumbersAndActiveTrue(commissionNumbers, ID)).thenReturn(List.of(order));

    // when
    List<Order> result = orderService.getAllOrdersFromCommissionNumber(commissionNumbers, ID);

    // then
    assertNotNull(result);
    assertEquals(1, result.size());
    verify(orderRepository, times(1)).findByNumbersAndActiveTrue(commissionNumbers, ID);
  }
}
