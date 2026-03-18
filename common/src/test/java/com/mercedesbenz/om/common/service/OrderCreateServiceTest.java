package com.mercedesbenz.om.common.service;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mercedesbenz.om.common.dto.ExternalOrderId;
import com.mercedesbenz.om.common.dto.SessionOrderRequest;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.CcsBrandDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SalesRefConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.VehicleBodyDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.VehicleClassDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.contingency.LocalPriceDto;
import com.mercedesbenz.om.common.dto.ordertransmission.MatchingCriteria;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderMatching;
import com.mercedesbenz.om.common.dto.vandc.OrderConfigEquipment;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderConfirmationStatus;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.Session;
import com.mercedesbenz.om.common.entity.VanDCData;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.exception.IncompleteCustomerInfoException;
import com.mercedesbenz.om.common.exception.OrderValidationException;
import com.mercedesbenz.om.common.exception.PayloadCreationException;
import com.mercedesbenz.om.common.exception.PortfolioHiddenValidationException;
import com.mercedesbenz.om.common.exception.PortfolioModelArchivedException;
import com.mercedesbenz.om.common.kafka.producer.BaseKafkaProducer;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty;
import com.mercedesbenz.om.common.property.BwfpsProperty;
import com.mercedesbenz.om.common.repository.CustomerInfoRepository;
import com.mercedesbenz.om.common.repository.DeliveryLocationRepository;
import com.mercedesbenz.om.common.repository.OrderConfirmationStatusRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.repository.PriceProtectionRepository;
import com.mercedesbenz.om.common.repository.VanDCDataRepository;
import com.mercedesbenz.om.common.service.impl.OrderServiceImpl;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderCreateServiceTest {

	@Mock
	private OrderRepository repository;
	@Mock
	private PriceProtectionRepository priceProtectionRepository;
	@Mock
	private BaseKafkaProducer producer;
	@Mock
	private BrandService brandService;
	@Mock
	private MasterDataService masterDataService;
	@Mock
	private SessionService sessionService;
	@Mock
	private OrderOriginatorService orderOriginatorService;
	@Mock
	private OrderStatusService orderStatusService;
	@Mock
	private AutomatedOrderTransmissionService automatedOrderTransmissionService;
	@Mock
	private CustomerInfoRepository customerInfoRepository;
	@Mock
	private BrandOrderInfoService brandOrderInfoService;
	@Mock
	DeliveryLocationService deliveryLocationService;
	@Mock
	private DeliveryLocationRepository deliveryLocationRepository;
	@Mock
	private AbhScopeService abhScopeService;
	@Mock
	private BwfpsProperty bwfpsProperty;
	@Mock
	KafkaProperty kafkaProperty;
	@Mock
	private BuildabilityService buildabilityService;
	@Mock
	VanDCDataRepository vanDCDataRepository;
	@Mock
	private PriceProtectionService priceProtectionService;

	@Mock
	private CcsService ccsService;

	@InjectMocks
	private OrderServiceImpl orderService;
	
	@Mock
	private OrderConfirmationStatusRepository orderConfirmationStatusRepository;

	private static final String CODE = "A50";
	private static final String CODE_TYPE = "0";
	private static final String GB = "GB";
	private static final String DE = "DE";
	private static final String CODE_3="1600";
	private static final String CODE_2 = "RL7";
	private static final String COLOR_CODE = "2";
	private static final String SELLING_ORGANIZATION_MOC = "MOC Direct Sales";

	@Test
	void testOrderCreateFromSessionForUk() {
		var session = mockSession(GB);
		session.setDeltaWeight(WeightDto.builder().amount(200.0).build());
		
		when(ccsService.getBaseVehicleInformation(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(getSalesRefConfig());	
		when(sessionService.findById(anyLong())).thenReturn(session);
		when(customerInfoRepository.findByBrandId(anyLong())).thenReturn(mockCustomerInfo());
		when(orderStatusService.determineStatus(any(Order.class))).thenReturn(getOrderStatus());
		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());

		KafkaProperty.Produce produceMock = mock(KafkaProperty.Produce.class);
		KafkaProperty.Produce.Cesar cesarMock = mock(KafkaProperty.Produce.Cesar.class);
		when(kafkaProperty.produce()).thenReturn(produceMock);
		when(produceMock.cesar()).thenReturn(cesarMock);
		when(cesarMock.topic()).thenReturn("someTopic"); 
		RecordMetadata recordMetadataMock = mock(RecordMetadata.class);
		when(producer.produce(any(), anyString(), any(), any())).thenReturn(recordMetadataMock);
		when(brandOrderInfoService.getOrderTransmissionSettings(anyLong())).thenReturn(getBrandAdditionalOrderInfo());
		when(orderConfirmationStatusRepository.findByConfirmationStatus(any())).thenReturn(mockConfimationStatus());
		List<Order> orders = orderService.create(mockRequest(GB));
		assertNotNull(orders);
		assertEquals(1, orders.size());
		assertEquals("test", orders.get(0).getSalesReferenceName());
		assertEquals("ABC", orders.get(0).getBaumuster());
	}
	
	@Test
	void testOrderCreateFromSessionForUk2() {
		var session = mockSession(GB);
		var masterData=session.getMasterData();
		masterData.setSalesReferenceName(null);
		when(ccsService.getBaseVehicleInformation(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(getSalesRefConfig());
		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now());
		when(sessionService.findById(anyLong())).thenReturn(session);
		when(customerInfoRepository.findByBrandId(anyLong())).thenReturn(mockCustomerInfo());
		when(orderStatusService.determineStatus(any(Order.class))).thenReturn(getOrderStatus());

		PayloadCreationException exception = assertThrows(PayloadCreationException.class, () -> {
			orderService.create(mockRequest(GB));
		});
		assertEquals("Missing mandatory field(s) while preparing Order Request payload to Cesar.", exception.getMessage());	
	}
	

	@Test
	void testOrderCreateFromSessionForDE1() {
		var session = mockSession(DE);
		var order = mockOrder(DE);

		when(ccsService.getBaseVehicleInformation(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(getSalesRefConfig());
		when(sessionService.findById(anyLong())).thenReturn(session);	
		when(repository.save(any())).thenReturn(order);
		when(orderStatusService.determineStatus(any(Order.class))).thenReturn(getOrderStatus());
		when(vanDCDataRepository.findAllByBaumusterAndOrderingMarketAndModelYearIsNullOrEmpty(anyString(), anyString(),
				anyString(), any(LocalDate.class), anyString(), anyList(), anyBoolean())).thenReturn(mockVandcData());
		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now().plusDays(4));
		when(brandOrderInfoService.getOrderTransmissionSettings(anyLong())).thenReturn(getBrandAdditionalOrderInfo());

		List<Order> orders = orderService.create(mockRequest(DE));
		assertNotNull(orders);
		assertEquals(1, orders.size());
		assertEquals("ABC", orders.get(0).getBaumuster());

	}
	
	@Test
	void testOrderCreateFromSessionForDE2() {
		var session = mockSession(DE);
		var brand=session.getBrand();
		brand.setName("BWFPS");
		var masterData=session.getMasterData();
		masterData.setBaumuster("123456789");
		masterData.setDeliveryLocation(null);
		var order = mockOrder(DE);

		when(ccsService.getBaseVehicleInformation(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(getSalesRefConfig());
		when(sessionService.findById(anyLong())).thenReturn(session);
		when(deliveryLocationRepository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(anyLong(), anyString())).thenReturn(List.of(mockDeliveryLocation(DE)));
		when(abhScopeService.create(any(), any())).thenReturn(true);
		when(repository.save(any())).thenReturn(order);
		when(orderStatusService.determineStatus(any(Order.class))).thenReturn(getOrderStatus());
		when(vanDCDataRepository.findAllByBaumusterAndOrderingMarketAndModelYearIsNullOrEmpty(anyString(), anyString(),
				anyString(), any(LocalDate.class), anyString(), anyList(), anyBoolean())).thenReturn(mockVandcData());
		when(priceProtectionService.getPricingDate(any(), any(), any())).thenReturn(LocalDate.now().plusDays(4));
		when(brandOrderInfoService.getOrderTransmissionSettings(anyLong())).thenReturn(getBrandAdditionalOrderInfo());
		when(deliveryLocationService.findByBaumusterAndBrandId(anyString(), anyLong())).thenReturn(DeliveryLocation.builder().baumuster("9102").active(true).build());
		List<Order> orders = orderService.create(mockRequest(DE));
		assertNotNull(orders);
		assertEquals(1, orders.size());
		assertEquals("ABC", orders.get(0).getBaumuster());

	}
	
	@Test
	void testFailExternalOrderId() {
		when(repository.countAllByExternalOrderIdIn(anyList())).thenReturn(2l);
		OrderValidationException exception = assertThrows(OrderValidationException.class, () -> {
			orderService.create(mockRequest(GB));
		});
		assertEquals("External Order ID(s) already exist(s) in the system", exception.getMessage());
		verify(repository, times(1)).countAllByExternalOrderIdIn(anyList());
	}
	
	@Test
	void testFailMismatchExtOrderId() {
		var request=mockRequest(GB);
		request.setVehiclesToOrder(10);
		OrderValidationException exception = assertThrows(OrderValidationException.class, () -> {
			orderService.create(request);
		});
		assertEquals("Mismatch between External Order ID(s) and volume", exception.getMessage());
	}
	
	@Test
	void testFailTemplatePortfolioArchived() {
		var request=mockRequest(GB);
		var session = mockSession(GB);
		var masterData=session.getMasterData();
		masterData.setParentMasterData(MasterData.builder().active(false).build());
		when(sessionService.findById(anyLong())).thenReturn(session);
		PortfolioModelArchivedException exception = assertThrows(PortfolioModelArchivedException.class, () -> {
			orderService.create(request);
		});
		assertEquals("The Portfolio Model has been archived", exception.getMessage());

	}
	
	@Test
	void testFailTemplatePortfolioDeactivated() {
		var request=mockRequest(GB);
		var session = mockSession(GB);
		var masterData=session.getMasterData();
		masterData.setHidden(true);
		masterData.setParentMasterData(MasterData.builder().active(true).build());
		when(sessionService.findById(anyLong())).thenReturn(session);
		PortfolioHiddenValidationException exception = assertThrows(PortfolioHiddenValidationException.class, () -> {
			orderService.create(request);
		});
		assertEquals("The Portfolio Model has been deactivated", exception.getMessage());

	}
	
	@Test
	void testFailSalesTypePortfolioArchived() {
		var request=mockRequest(GB);
		var session = mockSession(GB);
		var masterData=session.getMasterData();
		masterData.setType(1);
		masterData.setActive(false);
		when(sessionService.findById(anyLong())).thenReturn(session);
		PortfolioModelArchivedException exception = assertThrows(PortfolioModelArchivedException.class, () -> {
			orderService.create(request);
		});
		assertEquals("The Portfolio Model has been archived", exception.getMessage());

	}

	@Test
	void testFailSalesTypePortfolioDeactivated() {
		var request=mockRequest(GB);
		var session = mockSession(GB);
		var masterData=session.getMasterData();
		masterData.setType(1);
		masterData.setActive(true);
		masterData.setHidden(true);
		when(sessionService.findById(anyLong())).thenReturn(session);
		PortfolioHiddenValidationException exception = assertThrows(PortfolioHiddenValidationException.class, () -> {
			orderService.create(request);
		});
		assertEquals("The Portfolio Model has been deactivated", exception.getMessage());

	}
	
	@Test
	void testFailCustomerInfo1() {
		var request=mockRequest(GB);
		var session = mockSession(GB);
		when(sessionService.findById(anyLong())).thenReturn(session);
		when(customerInfoRepository.findByBrandId(anyLong())).thenReturn(null);
		IncompleteCustomerInfoException exception = assertThrows(IncompleteCustomerInfoException.class, () -> {
			orderService.create(request);
		});
		assertEquals("Customer information is incomplete. Please contact your key account manager", exception.getMessage());

	}

	@Test
	void testFailCustomerInfo2() {
		var request=mockRequest(GB);
		var session = mockSession(GB);
		var customerInfo=mockCustomerInfo();
		customerInfo.setVehicleUsage("");
		when(sessionService.findById(anyLong())).thenReturn(session);
		when(customerInfoRepository.findByBrandId(anyLong())).thenReturn(customerInfo);
		IncompleteCustomerInfoException exception = assertThrows(IncompleteCustomerInfoException.class, () -> {
			orderService.create(request);
		});
		assertEquals("Customer information is incomplete. Please contact your key account manager", exception.getMessage());

	}
	
	@Test
	void testFailCustomerInfo3() {
		var request=mockRequest(GB);
		var session = mockSession(GB);
		var customerInfo=mockCustomerInfo();
		customerInfo.setBillingAccount("");
		when(sessionService.findById(anyLong())).thenReturn(session);
		when(customerInfoRepository.findByBrandId(anyLong())).thenReturn(customerInfo);
		IncompleteCustomerInfoException exception = assertThrows(IncompleteCustomerInfoException.class, () -> {
			orderService.create(request);
		});
		assertEquals("Customer information is incomplete. Please contact your key account manager", exception.getMessage());

	}

	@Test
	void testFailCustomerInfo4() {
		var request=mockRequest(GB);
		var session = mockSession(GB);
		var customerInfo=mockCustomerInfo();
		customerInfo.setFinalDestination("");
		when(sessionService.findById(anyLong())).thenReturn(session);
		when(customerInfoRepository.findByBrandId(anyLong())).thenReturn(customerInfo);
		IncompleteCustomerInfoException exception = assertThrows(IncompleteCustomerInfoException.class, () -> {
			orderService.create(request);
		});
		assertEquals("Customer information is incomplete. Please contact your key account manager", exception.getMessage());

	}

	@Test
	void testFailCustomerInfo5() {
		var request=mockRequest(GB);
		var session = mockSession(GB);
		var customerInfo=mockCustomerInfo();
		customerInfo.setDealer("");
		when(sessionService.findById(anyLong())).thenReturn(session);
		when(customerInfoRepository.findByBrandId(anyLong())).thenReturn(customerInfo);
		IncompleteCustomerInfoException exception = assertThrows(IncompleteCustomerInfoException.class, () -> {
			orderService.create(request);
		});
		assertEquals("Customer information is incomplete. Please contact your key account manager", exception.getMessage());

	}
	

	@Test
	void testFailOrderValidation() {
		var request=mockRequest(GB);
		request.setVehiclesToOrder(1);
		var session = mockSession(GB);
		var masterData=session.getMasterData();
		masterData.setPlannedVolume(3l);
		masterData.setConsumedVolume(11l);	
		when(sessionService.findById(anyLong())).thenReturn(session);
		when(customerInfoRepository.findByBrandId(anyLong())).thenReturn(mockCustomerInfo());
	
		OrderValidationException exception = assertThrows(OrderValidationException.class, () -> {
			orderService.create(request);
		});
		assertEquals("Order failed: No volumes left for the current portfolio model. Please contact your key account manager.", exception.getMessage());

	}
	
	

	
	private CustomerInfo mockCustomerInfo() {
		CustomerInfo customerInfo = new CustomerInfo();
		customerInfo.setBillingAccount("12345");
		customerInfo.setFinalDestination("345");
		customerInfo.setVehicleUsage("12");
		customerInfo.setDealer("456");
		return customerInfo;
	}

	private Order mockOrder(String brandCountry) {
		Order order = new Order();
		order.setId(1L);
		order.setBaumuster("ABC");
		order.setStatus(getOrderStatus());
		order.setBrand(mockBrand(brandCountry));
		VehicleConfiguration config = new VehicleConfiguration();
		config.setVehicleConfigurationEquipments(getOptions());
		order.setInitConfig(config);
		order.setVehicleConfiguration(config);
		return order;
	}

	private Session mockSession(String brandCountry) {
		Session session = new Session();
		session.setBaseVehiclePrice(2000.0);
		session.setNetVehiclePrice(2300.0);
		session.setId(1L);
		session.setOptions(getSessionOptions());
		session.setMasterData(mockMasterData(brandCountry));
		session.setRequestDeliveryDate(LocalDate.now());
		session.setBrand(mockBrand(brandCountry));
		return session;
	}
	
	private DeliveryLocation mockDeliveryLocation(String brandCountry) {
		return DeliveryLocation.builder().name("test-location").baumuster("ABC")
		.brand(mockBrand(brandCountry)).build();
	}

	private MasterData mockMasterData(String brandCountry) {

		MasterData masterData = new MasterData();
		masterData.setId(1L);
		masterData.setBaumuster("ABC");
		masterData.setNst("NST");
		masterData.setType(2);
		masterData.setActive(true);
		masterData.setDeliveryLocation(mockDeliveryLocation(brandCountry));
		LocalPriceDto price = new LocalPriceDto();
		price.setTotalOptionsCost(2300.0);
		price.setTotalVehicleCostWithDiscount(1900.0);
		price.setTotalVehicleCostWithDiscountWithFittedOptions(1800.0);
		price.setTotalVehicleCostWithoutDiscount(2350.0);

		masterData.setLocalPrice(price);
		masterData.setPortfolioId(1L);
		Country country = new Country();
		country.setIsoCountryCode(GB);
		masterData.setCountry(country);
		masterData.setParentMasterData(masterData);
		masterData.setPricingDate(LocalDate.now());
		masterData.setPlannedVolume(20l);
		masterData.setSalesReferenceName("test");
		masterData.setConsumedVolume(2l);
		Configuration conf = new Configuration();
		conf.setBasePrice(2000.0);
		masterData.setConfiguration(conf);
		masterData.setConfigurationDate(LocalDate.now());
		masterData.setBrand(mockBrand(brandCountry));
		return masterData;

	}

	private Brand mockBrand(String brandCountry) {
		Brand brand = new Brand();
		if (brandCountry.equals(GB)) {
			brand.setId(1L);
			brand.setTargetMarket("GB");
			brand.setPrebooking(false);
			brand.setName("Global");
			brand.setAfabAreaCode(537);
			brand.setCustomerNumber("test");

			brand.setOrganization(Organization.builder().organizationLevel(OrganizationLevel.GB)
					.sellingOrganizationLevel(SELLING_ORGANIZATION_MOC).build());

		} else {
			brand.setId(1L);
			brand.setTargetMarket("DE");
			brand.setPrebooking(true);
			brand.setName("Hymer");
			brand.setAfabAreaCode(507);
			brand.setCustomerNumber("507109");

			brand.setOrganization(Organization.builder().organizationLevel(OrganizationLevel.DE).build());

		}
		return brand;
	}

	private SessionOrderRequest mockRequest(String brandCountry) {
		SessionOrderRequest request = new SessionOrderRequest();
		request.setId(1L);
		request.setLanguage(brandCountry);
		request.setVehiclesToOrder(1);
		request.setExternalOrderId(List.of(new ExternalOrderId("1", "1")));
		return request;
	}

	private List<SelectableOptionCodeDto> getSessionOptions() {
		SelectableOptionCodeDto option1 = new SelectableOptionCodeDto();
		option1.setCode(CODE);
		option1.setSelected(true);
		option1.setStandard(true);
		option1.setLegacyCodeType("6");
		option1.setCodeType(CODE_TYPE);
		PriceInformationDto price1 = new PriceInformationDto();
		price1.setPrice(20.0);
		price1.setCurrency("€");
		price1.setNetPrice(30.0);
		option1.setPriceInformation(price1);
		SelectableOptionCodeDto option2 = new SelectableOptionCodeDto();
		PriceInformationDto price2 = new PriceInformationDto();
		price2.setPrice(30.0);
		price2.setCurrency("€");
		price2.setNetPrice(40.0);
		option2.setSelected(true);
		option2.setStandard(false);
		option2.setLegacyCodeType("8");
		option2.setPriceInformation(price2);
		option2.setCode(CODE_3);
		option2.setCodeType(COLOR_CODE);
		
		SelectableOptionCodeDto option3 = new SelectableOptionCodeDto();
		PriceInformationDto price3 = new PriceInformationDto();
		price3.setPrice(30.0);
		price3.setCurrency("€");
		price3.setNetPrice(40.0);
		option3.setSelected(true);
		option3.setLegacyCodeType("7");
		option3.setStandard(true);
		option3.setPriceInformation(price2);
		option3.setCode(CODE_2);
		option3.setCodeType(CODE_TYPE);
		return List.of(option1, option2,option3);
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

	private OrderStatus getOrderStatus() {
		OrderStatus orderStatus = new OrderStatus();
		orderStatus.setState(StatusState.FACTORY_ORDER_CONFIRMED);
		return orderStatus;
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

	private SalesRefConfigurationDto getSalesRefConfig() {
		SalesRefConfigurationDto dto = new SalesRefConfigurationDto();
		dto.setProductGroup("test-group");
		CcsBrandDto brand = new CcsBrandDto();
		brand.setName("test-brand");
		VehicleBodyDto body = new VehicleBodyDto();
		body.setBodyName("test-body");
		dto.setBrand(brand);
		dto.setVehicleBody(body);
		VehicleClassDto classDto = new VehicleClassDto();
		classDto.setClassName("test-class");
		dto.setVehicleClass(classDto);
		dto.setModelId("11");
		dto.setModelYear("2025");
		dto.setName("test");
		dto.setBaureihe("126");
		return dto;
	}

	private List<VehicleConfigurationEquipmentDto> getOptions() {
		VehicleConfigurationEquipmentDto option1 = new VehicleConfigurationEquipmentDto();
		option1.setCode(CODE);
		option1.setCodeType(CODE_TYPE);
		PriceInformationDto price1 = new PriceInformationDto();
		price1.setPrice(20.0);

		option1.setPriceInformation(price1);
		VehicleConfigurationEquipmentDto option2 = new VehicleConfigurationEquipmentDto();
		PriceInformationDto price2 = new PriceInformationDto();
		price2.setPrice(30.0);
		option2.setPriceInformation(price2);
		option2.setCode(CODE_2);
		option2.setCodeType(COLOR_CODE);
		return List.of(option1, option2);

	}
	
	private OrderConfirmationStatus mockConfimationStatus() {
		return OrderConfirmationStatus.builder()
				.id(2l)
				.confirmationStatus("Request sent")
				.build();
    }
}
