package com.mercedesbenz.om.common.service.impl;


import com.mercedesbenz.om.common.OrderAmendmentSessionRequest;
import com.mercedesbenz.om.common.dto.SessionPriceProtectionDto;
import com.mercedesbenz.om.common.dto.bbc.*;
import com.mercedesbenz.om.common.dto.ccsconfiguration.*;
import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.enumeration.AmendmentSessionOrigin;
import com.mercedesbenz.om.common.repository.OrderAmendmentSessionRepository;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.mercedesbenz.om.common.dto.amend.AmendOrderRequest;
import com.mercedesbenz.om.common.dto.amend.OrderRequestId;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.dto.session.SessionChangeOption;
import com.mercedesbenz.om.common.dto.session.SessionChangeOptions;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderAmendmentSession;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.enumeration.AmendmentSessionOrigin;
import com.mercedesbenz.om.common.exception.ConfigurationNotFoundException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.exception.RegularBadRequestException;
import com.mercedesbenz.om.common.repository.OrderAmendmentRepository;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.CcsSessionService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.OrderAmendmentSettingsService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.OrderTransferService;
import com.mercedesbenz.om.common.service.PriceProtectionService;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.CcsSessionService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.OrderAmendmentSettingsService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.PriceProtectionService;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.validator.OrderAmendmentValidator;

@ExtendWith(MockitoExtension.class)
public class OrderAmendmentSessionServiceImplTest {

	@Mock
	private CountryService countryService;

	@Mock
	private CcsService ccsService;

	@Mock
	private OrderService orderService;

	@Mock
	private OrderAmendmentRepository orderAmendmentRepository;
	@Mock
	private OrderTransferService orderTransferService;

	@Mock
	private MasterDataService masterDataService;

	@Mock
	private PriceProtectionService priceProtectionService;

	@Mock
	private ApplicationContextUtil applicationContextUtil;

	@Mock
	private OrderAmendmentSessionRepository orderAmendmentRepo;
	@Mock
	private CcsSessionService ccsSessionService;
	@Mock
	private OrderAmendmentSettingsService orderAmendmentSettingsService;
	@Mock
	private OrderAmendmentValidator orderAmendmentValidator;

	@InjectMocks
	private OrderAmendmentSessionServiceImpl orderAmendmentSessionService;


	@Test
	void testInit() {

		OrderAmendmentSessionRequest request = new OrderAmendmentSessionRequest();
		request.setOrderId(1L);
		request.setMasterDataId(1L);
		request.setOrigin(AmendmentSessionOrigin.CONFIG_CHANGE);
		request.setLanguage("EN");

		Order order = new Order();
		order.setConsumingMarket("DE");
		order.setOrderingMarket("DE");
		order.setStatus(mockStatus());
		order.setConfigurationDate(LocalDate.now());
		order.setDeltaWeight(100.0);

		MasterData portfolio = new MasterData();
		portfolio.setSalesReferenceName("SalesRef");
		portfolio.setBaumuster("Baumuster");
		portfolio.setNst("NST");
		portfolio.setTypeRestrictions(List.of("TypeRestrictions"));
		portfolio.setRange("Range");
		portfolio.setConfiguration(Configuration.builder().options(
				List.of(SelectableOptionCodeDto.builder().code("ABC").locked(false).build()))
				.build());
		portfolio.setBrand(Brand.builder().targetMarket("de_DE-RM").organization(Organization.builder().organizationLevel(OrganizationLevel.DE).build()).build());

		when(orderService.findById(request.getOrderId())).thenReturn(order);
		when(masterDataService.findPortfolioByPortfolioId(request.getMasterDataId())).thenReturn(portfolio);
		when(countryService.findByCountryCode(order.getOrderingMarket())).thenReturn(Country.builder().isoCountryCode("DE").build());
		when(orderAmendmentRepo.save(any(OrderAmendmentSession.class))).thenAnswer(invocation -> {
			OrderAmendmentSession session = invocation.getArgument(0);
			session.setId(1L);
			return session;
		});
		when(ccsService.getTechnicalConfig(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(TechnicalConfigurationDto.builder().vehicleId("vehicleId").basePrice(PriceInformationDto.builder().price(100d).build())
						.build());
		Long sessionId = orderAmendmentSessionService.init(request);

		assertNotNull(sessionId);
		assertEquals(1L, sessionId);
		verify(orderService).findById(request.getOrderId());
		verify(masterDataService).findPortfolioByPortfolioId(request.getMasterDataId());
		verify(countryService).findByCountryCode(order.getOrderingMarket());
		verify(orderAmendmentRepo).save(any(OrderAmendmentSession.class));
	}

	@Test
	void testInit2() {
		when(ccsService.getTechnicalConfig(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(TechnicalConfigurationDto.builder().vehicleId("vehicleId").basePrice(PriceInformationDto.builder().price(100d).build())
						.build());
		OrderAmendmentSessionRequest request = new OrderAmendmentSessionRequest();
		request.setOrderId(1L);
		request.setMasterDataId(1L);
		request.setOrigin(AmendmentSessionOrigin.CONFIG_CHANGE);
		request.setLanguage("EN");

		Order order = new Order();
		order.setId(1l);
		order.setConsumingMarket("DE");
		order.setOrderingMarket("DE");
		var orderStatus=mockStatus();
		orderStatus.setState(StatusState.AMENDMENT_CONFIRMED);
		order.setStatus(orderStatus);
		order.setConfigurationDate(LocalDate.now());
		order.setDeltaWeight(100.0);

		MasterData portfolio = new MasterData();
		portfolio.setSalesReferenceName("SalesRef");
		portfolio.setBaumuster("Baumuster");
		portfolio.setNst("NST");
		portfolio.setTypeRestrictions(List.of("TypeRestrictions"));
		portfolio.setRange("Range");
		portfolio.setConfiguration(Configuration.builder().options(
				List.of(SelectableOptionCodeDto.builder().code("ABC").locked(false).build()))
				.build());
		portfolio.setBrand(Brand.builder().targetMarket("de_DE-RM").organization(Organization.builder().organizationLevel(OrganizationLevel.DE).build()).build());

		when(orderService.findById(request.getOrderId())).thenReturn(order);
		when(masterDataService.findPortfolioByPortfolioId(request.getMasterDataId())).thenReturn(portfolio);
		when(orderAmendmentRepository.getOrderAmendmentByOrderId(1l))
		.thenReturn(Optional.of(OrderAmendment.builder().id(1l).version(2l).build()));
		when(countryService.findByCountryCode(order.getOrderingMarket())).thenReturn(Country.builder().isoCountryCode("DE").build());
		when(orderAmendmentRepo.save(any(OrderAmendmentSession.class))).thenAnswer(invocation -> {
			OrderAmendmentSession session = invocation.getArgument(0);
			session.setId(1L);
			return session;
		});
		Long sessionId = orderAmendmentSessionService.init(request);

		assertNotNull(sessionId);
		assertEquals(1L, sessionId);
		verify(orderService).findById(request.getOrderId());
		verify(masterDataService).findPortfolioByPortfolioId(request.getMasterDataId());
		verify(countryService).findByCountryCode(order.getOrderingMarket());
		verify(orderAmendmentRepo).save(any(OrderAmendmentSession.class));
	}

	@Test
	void testInit3() {
		OrderAmendmentSessionRequest request = getAmendmentInitRequestMock();
		Order order = orderWithStatusMock();
		MasterData portfolio = masterDataMock();
		when(orderService.findById(request.getOrderId())).thenReturn(order);
		when(masterDataService.findPortfolioByPortfolioId(request.getMasterDataId())).thenReturn(portfolio);
		when(orderAmendmentRepository.getOrderAmendmentByOrderId(1l))
				.thenReturn(Optional.of(OrderAmendment.builder().id(1l).version(2l).build()));
		when(countryService.findByCountryCode(anyString())).thenReturn(Country.builder().isoCountryCode("EN").build());
		when(orderAmendmentRepo.save(any(OrderAmendmentSession.class))).thenAnswer(invocation -> {
			OrderAmendmentSession session = invocation.getArgument(0);
			session.setId(1L);
			return session;
		});
		when(ccsService.getTechnicalConfig(any(),any(),any(),any())).thenReturn(mockTechnicalInfo());
		Long sessionId = orderAmendmentSessionService.init(request);
		assertNotNull(sessionId);
		assertEquals(1, sessionId);
		verify(orderService).findById(request.getOrderId());
		verify(masterDataService).findPortfolioByPortfolioId(request.getMasterDataId());
		verify(countryService).findByCountryCode("EN");
		verify(orderAmendmentRepo).save(any(OrderAmendmentSession.class));
	}

	private MasterData masterDataMock() {
		MasterData portfolio = new MasterData();
		portfolio.setSalesReferenceName("SalesRef");
		portfolio.setBaumuster("Baumuster");
		portfolio.setNst("NST");
		portfolio.setTypeRestrictions(List.of("TypeRestrictions"));
		portfolio.setRange("Range");
		portfolio.setConfiguration(Configuration.builder().options(
						List.of(SelectableOptionCodeDto.builder().code("ABC").locked(false).build()))
				.build());
		portfolio.setBrand(Brand.builder().targetMarket("de_DE-RM").organization(Organization.builder().organizationLevel(OrganizationLevel.DE).build()).build());
		return portfolio;
	}

	private OrderAmendmentSessionRequest getAmendmentInitRequestMock() {
		OrderAmendmentSessionRequest request = new OrderAmendmentSessionRequest();
		request.setOrderId(1L);
		request.setMasterDataId(1L);
		request.setNewTargetCountry("EN");
		request.setOrigin(AmendmentSessionOrigin.TARGET_COUNTRY_CHANGE);
		request.setLanguage("EN");
		return request;
	}

	private Order orderWithStatusMock() {
		Order order = new Order();
		order.setId(1l);
		order.setConsumingMarket("DE");
		order.setOrderingMarket("DE");
		var orderStatus=mockStatus();
		orderStatus.setState(StatusState.AMENDMENT_CONFIRMED);
		order.setStatus(orderStatus);
		order.setConfigurationDate(LocalDate.now());
		order.setDeltaWeight(100.0);
		return order;
	}

	private TechnicalConfigurationDto mockTechnicalInfo() {
	return TechnicalConfigurationDto.builder().vehicleId("test").basePrice(null).build();
	}

	private OrderStatus mockStatus() {
		OrderStatus status=new OrderStatus();
		status.setState(StatusState.FACTORY_ORDER_CONFIRMED);
		return status;
	}

	@Test
	void testRetrieve() {
		var order=mockOrder();
		Brand brand =mockBrand();

		MasterData portfolio = new MasterData();
		portfolio.setPortfolioId(1L);
		portfolio.setSalesReferenceName("SalesRef");
		portfolio.setBaumuster("Baumuster");
		portfolio.setNst("NST");
		portfolio.setTypeRestrictions(List.of("TypeRestrictions"));
		portfolio.setRange("Range");
		portfolio.setBrand(brand);
		Configuration config = new Configuration();
		config.setOptions(mockOptions());
		portfolio.setConfiguration(config);
		Country country = new Country();
		country.setIsoCountryCode("DE");

		TargetCountry targetCountry = TargetCountry.builder().countryCode("DE").build();
		WeightDto deltaWeight = WeightDto.builder().amount(100.0).unit("kg").build();

		var session = OrderAmendmentSession.builder().order(order).masterData(portfolio)
				.configurationDate(order.getConfigurationDate()).salesReferenceName(portfolio.getSalesReferenceName())
				.dataLanguage("en").baumuster(portfolio.getBaumuster()).nst(portfolio.getNst())
				.typeRestrictions(portfolio.getTypeRestrictions()).range(portfolio.getRange())
				.targetCountry(List.of(targetCountry)).country(country).active(true)
				.requestDeliveryDate(order.getConfigurationDate()).brand(portfolio.getBrand()).user(null).origin(1)
				.deltaWeight(deltaWeight).options(null).id(12l)
				.basePrice(PriceInformationDto.builder().netPrice(100d).build())
				.options(List.of(SelectableOptionCodeDto.builder().code("ABC").locked(false).selected(true).valid(true).hidden(false).codeType("2").build())).build();
		when(priceProtectionService.getPriceProtectionDetails(any(), any(), any()))
				.thenReturn(new SessionPriceProtectionDto());
		when(ccsService.getOptionsWithSecondLevelAttr(any())).thenReturn(mockOptions());
		when(ccsSessionService.buildabilityCheck(any(), any(), any(), any(), any(), any(), any(), any()))
				.thenReturn(SessionAlternatives.builder()
						.alternatives(List.of(SessionAlternative.builder()
								.addedComponents(List.of(SelectableOptionCodeDto.builder().code("XYZ").build()))
								.removedComponents(List.of(SelectableOptionCodeDto.builder().code("ABC").build()))
								.build()))
						.build());
		when(applicationContextUtil.isExternalApp()).thenReturn(false);

		when(orderAmendmentRepo.getReferenceById(12l)).thenReturn(session);
		when(orderAmendmentSettingsService.getOrderAmendmentSettings(1l)).thenReturn(mockOrderAmendSettings());
		var sessionView=orderAmendmentSessionService.retrieve(12l, "en", true);
		assertNotNull(sessionView);
		assertEquals(LocalDate.now().toString(),sessionView.getConfigurationDate());
		assertEquals("XYZ",sessionView.getAlternatives().getAlternatives().get(0).getAddedComponents().get(0).getCode());
        assertEquals("ABC",sessionView.getAlternatives().getAlternatives().get(0).getRemovedComponents().get(0).getCode());
	}

	@Test
	void testAlternatives() {
		when(orderAmendmentRepo.getReferenceById(anyLong())).thenReturn(OrderAmendmentSession.builder()
				.id(1L)
				.order(mockOrder())
				.baumuster("baum")
				.nst("nst")
				.dataLanguage("en")
				.brand(mockBrand())
				.country(Country.builder().isoCountryCode("de").build())
				.options(List.of(SelectableOptionCodeDto.builder().code("A").valid(true).locked(false).selected(false).build())).build());

		when(ccsSessionService.getAlternatives(anyString(), anyString(), any(), any(), anyString(), any(),
				anySet(), anySet())).thenReturn(SessionAlternatives.builder()
				.alternatives(List.of(SessionAlternative.builder()
						.addedComponents(List.of(SelectableOptionCodeDto.builder().code("A").build())).build())).build());

		var result = orderAmendmentSessionService.alternatives(1L, SessionChangeOptions.builder()
				.options(List.of(SessionChangeOption.builder().build())).build());
		assertEquals("A", result.getAlternatives().get(0).getAddedComponents().get(0).getCode());
		assertEquals(1, result.getAlternatives().size());
	}

	@Test
	void test_update_configuration() {
		when(orderAmendmentRepo.getReferenceById(anyLong())).thenReturn(OrderAmendmentSession.builder()
						.id(1L)
						.order(mockOrder())
						.baumuster("baum")
						.nst("nst")
						.dataLanguage("en")
						.brand(mockBrand())
						.deltaOptions(List.of(SelectableOptionCodeDto.builder().code("B").selected(true).build()))
						.country(Country.builder().isoCountryCode("de").build())
				.options(List.of(SelectableOptionCodeDto.builder().code("A").selected(false).build(),SelectableOptionCodeDto.builder().code("B").selected(false).build())).build());
		when(orderAmendmentRepo.save(any(OrderAmendmentSession.class))).thenAnswer(invocation -> {
			OrderAmendmentSession session = invocation.getArgument(0);
			session.setId(1L);
			return session;
		});
		Long sessionId = orderAmendmentSessionService.updateConfigurationId(1, SessionAlternative.builder()
				.addedComponents(List.of(SelectableOptionCodeDto.builder().code("A").build())).build());
		assertNotNull(sessionId);
		assertEquals(1, sessionId);
	}


	@Test
	void testFailUpdateConfiguration1() {
		when(orderAmendmentRepo.getReferenceById(anyLong())).thenReturn(OrderAmendmentSession.builder()
				.id(1L)
				.order(mockOrder())
				.baumuster("baum")
				.nst("nst")
				.dataLanguage("en")
				.brand(mockBrand())
				.deltaOptions(List.of(SelectableOptionCodeDto.builder().code("B").selected(true).build()))
				.country(Country.builder().isoCountryCode("de").build())
		.options(List.of(SelectableOptionCodeDto.builder().code("A").selected(false).build(),SelectableOptionCodeDto.builder().code("B").selected(false).build())).build());

		var exception = assertThrows(RegularBadRequestException.class,
				() -> orderAmendmentSessionService.updateConfigurationId(1l, SessionAlternative.builder()
						.addedComponents(List.of(SelectableOptionCodeDto.builder().code("A").build())).build()));
		assertEquals("Error occurred while applying alternatives", exception.getMessage());
	}

	@Test
	void testFailUpdateConfiguration2() {
		doThrow(EntityNotFoundException.class ).when(orderAmendmentRepo).getReferenceById(anyLong());
		var exception = assertThrows(EntityNotFoundException.class,
				() -> orderAmendmentSessionService.updateConfigurationId(1l, SessionAlternative.builder()
						.addedComponents(List.of(SelectableOptionCodeDto.builder().code("A").build())).build()));
		assertEquals("Entity not found by id 1", exception.getMessage());
	}

	@Test
	void testFailUpdateConfiguration3() {
		doThrow(ConfigurationNotFoundException.class ).when(orderAmendmentRepo).getReferenceById(anyLong());
		var exception = assertThrows(RegularBadRequestException.class,
				() -> orderAmendmentSessionService.updateConfigurationId(1l, SessionAlternative.builder()
						.addedComponents(List.of(SelectableOptionCodeDto.builder().code("A").build())).build()));
		assertEquals("CCS call failed for session with id: 1", exception.getMessage());
	}


	@Test
	void test_update_deltaWeight() {
		when(orderAmendmentRepo.getReferenceById(anyLong())).thenReturn(OrderAmendmentSession.builder()
				.id(1L)
				.order(mockOrder())
				.baumuster("baum")
				.nst("nst")
				.dataLanguage("en")
				.brand(mockBrand())
				.country(Country.builder().isoCountryCode("de").build())
				.options(List.of(SelectableOptionCodeDto.builder().code("A").selected(false).build())).build());
		WeightDto weightDto = WeightDto.builder().amount(1000d).unit("Kg").build();
		when(orderAmendmentRepo.save(any(OrderAmendmentSession.class))).thenAnswer(invocation -> {
			OrderAmendmentSession session = invocation.getArgument(0);
			session.setDeltaWeight(weightDto);
			return session;
		});
		Long sessionId = orderAmendmentSessionService.updateDeltaWeight(1, weightDto);
		assertNotNull(sessionId);
		assertEquals(1, sessionId);
	}

	@Test
	void testAmendOrder_whenNotInGreenState() {
		var order = mockOrder();
		order.setStatus(OrderStatus.builder().state(StatusState.NEW_ORDER_REQUEST_RECEIVED).build());
		when(orderAmendmentRepo.getReferenceById(anyLong())).thenReturn(OrderAmendmentSession.builder()
				.id(1L)
				.order(order)
				.baumuster("baum")
				.nst("nst")
				.dataLanguage("en")
				.brand(mockBrand())
				.country(Country.builder().isoCountryCode("de").build())
				.options(List.of(SelectableOptionCodeDto.builder().code("A").selected(false).build())).build());
		when(orderAmendmentRepo.save(any(OrderAmendmentSession.class))).thenAnswer(invocation -> {
			OrderAmendmentSession session = invocation.getArgument(0);
			session.setId(1L);
			return session;
		});
		Long sessionId = orderAmendmentSessionService.amendOrder(AmendOrderRequest.builder()
						.id(1L)
				.externalOrderId("123").build());
        assertNull(sessionId);
	}

	@Test
	void testAmendOrder_whenGreenState() {
		var order = mockOrder();
		order.setApprovedConfig(VehicleConfiguration.builder()
						.vehicleConfigurationEquipments(new ArrayList<>())
				.build());
		order.setStatus(OrderStatus.builder().state(StatusState.FACTORY_ORDER_CONFIRMED).build());
		when(orderAmendmentRepo.getReferenceById(anyLong())).thenReturn(OrderAmendmentSession.builder()
				.id(1L)
				.order(order)
				.baumuster("baum")
				.baseVehiclePrice(2000.0)
				.totalVehiclePrice(2500.0)
				.additionalOptionsPrice(2400.0)
				.netVehiclePrice(2600.0)
				.deltaWeight(WeightDto.builder().amount(1000d).unit("Kg").build())
				.masterData(MasterData.builder().customerModelName("Name").build())
				.nst("nst")
				.baseVehiclePrice(2000.0)
				.totalVehiclePrice(2500.0)
				.additionalOptionsPrice(2400.0)
				.netVehiclePrice(2600.0)
				.dataLanguage("en")
				.brand(mockBrand())
				.country(Country.builder().isoCountryCode("de").build())
				.options(List.of(SelectableOptionCodeDto.builder().code("A").selected(false).priceInformation(PriceInformationDto.builder().netPrice(30.0).build() ).build(),SelectableOptionCodeDto.builder().code("B").selected(true).priceInformation(PriceInformationDto.builder().netPrice(50.0).build()).build())).build());
		when(orderAmendmentRepository.getOrderAmendmentBySessionId(anyLong()))
				.thenReturn(OrderAmendment.builder().id(999L).amendmentType(1L).build());
		when(orderAmendmentRepo.save(any(OrderAmendmentSession.class))).thenAnswer(invocation -> {
			OrderAmendmentSession session = invocation.getArgument(0);
			session.setId(1L);
			return session;
		});
		Long id = orderAmendmentSessionService.amendOrder(AmendOrderRequest.builder()
				.id(1L)
				.externalOrderId("123").build());
		assertEquals(999L, id);
	}


	@Test
	void testRestoreOrder() {
		var orderAmendment=mockOrderAmendment();
		when(orderAmendmentRepository.getPreviousOrderState(1l))
		.thenReturn(orderAmendment);

		orderAmendmentSessionService.restoreOrder(OrderRequestId.builder().orderId(1l).build());
		assertEquals(1,orderAmendment.getOrder().getId());
	}

	@Test
	void testUpdateExternalOrderId() {
		var order=mockOrder();
		order.setStatus(mockStatus());
		when(orderService.findById(1l)).thenReturn(order);
		orderAmendmentSessionService.updateExternalOrderId(AmendOrderRequest.builder().id(1l).origin(AmendmentSessionOrigin.AMEND_EXT_ORD_ID).externalOrderId("ABC123").build());
		assertEquals("ABC123",order.getExternalOrderId());
	}


	private OrderAmendment mockOrderAmendment() {
		return OrderAmendment.builder().isAmended(false).id(1l).version(2l).order(mockOrder())
				.baseVehiclePrice(BigDecimal.valueOf(2000.0))
				.vehicleConfiguration(VehicleConfiguration.builder().vehicleConfigurationEquipments(mockOrderOptions() ).build())
				.netVehiclePrice(BigDecimal.valueOf(2600.0))
				.build();
	}

	private Brand mockBrand() {
		Brand brand = new Brand();
		brand.setId(1l);
		brand.setTargetMarket("de_DE-OR");
		return brand;
	}

	private OrderAmendmentSettings mockOrderAmendSettings() {
		return OrderAmendmentSettings.builder().deltaWeightChange(false).colorCodeChange(true).optionsCodeChange(false).brand(mockBrand()).build();		
	}

	private Order mockOrder() {
		Order order = new Order();
		order.setId(1L);
		order.setExternalOrderId("ABC123");
		order.setConsumingMarket("US");
		order.setConfigurationDate(LocalDate.now());
		order.setVehicleContracts(VehicleContracts.builder().contractPrice(2000.0).build());
		VehicleConfiguration vehicleConfiguration = new VehicleConfiguration();
		vehicleConfiguration.setVehicleConfigurationEquipments(mockOrderOptions());
		order.setVehicleConfiguration(vehicleConfiguration);
		order.setPricingDate(LocalDate.now().minusDays(1));
		order.setDeltaWeight(100.0);
		order.setMetadata(new HashMap<>());
		return order;
	}

	private TechnicalConfigurationDto mockTechnicalConfig() {
		 TechnicalConfigurationDto dto=new TechnicalConfigurationDto();
		 dto.setBasePrice(PriceInformationDto.builder().currency("€").price(2300.0).netPrice(300.0).build());
		return dto;
	}

	private VehicleConfigDto mockVehicleConfig() {
		return VehicleConfigDto.builder().vehicleId("V12345").basePrice(new BasePriceDto(1200.0, 1300.0, "€"))
				.vehicleComponents(mockOptions())
				.componentCategories(List.of(ComponentCategoryDto.builder().categoryId("12").categoryName("test")
						.categorySortId(23).componentIds(List.of("34", "45"))
						.subcategories(List.of(ComponentCategoryDto.builder().categoryId("2").categoryName("test")
								.categorySortId(23).componentIds(List.of("34", "45")).subcategories(null).build()))
						.build()))
				.healingInformation(mockHealingInfo()).build();	
	}

	private HealingInformationDto mockHealingInfo() {
		HealingInformationDto healingInfo = new HealingInformationDto();

		HealingComponentDto added = new HealingComponentDto();
		added.setCode("XYZ");
		added.setCodeType("0");
		added.setId("1");
		added.setName("Healing option1");
		added.setPriceInformation(PriceInformationDto.builder().currency("€").price(200.0).netPrice(300.0).build());
		healingInfo.setAddedComponents(List.of(added));

		HealingComponentDto removed = new HealingComponentDto();
		removed.setCode("ABC");
		removed.setCodeType("0");
		removed.setId("1");
		removed.setName("test Option 1");
		removed.setPriceInformation(new PriceInformationDto(100.0, 90.0, "€", null));
		healingInfo.setRemovedComponents(List.of(removed));
		healingInfo.setHealed(true);
		return healingInfo;
	}

	private List<VehicleConfigurationEquipmentDto> mockOrderOptions() {
		List<VehicleConfigurationEquipmentDto> equipmentList = new ArrayList<>();

		VehicleConfigurationEquipmentDto equipment1 = VehicleConfigurationEquipmentDto.builder().code("ABC")
				.codeType("0").source("Source1").serialType("SerialType1").packageInformation("PackageInfo1")
				.categoryName("Category1").subCategoryStr("SubCategory1").name("test Option 1")
				.bodyMountingWeightType("WeightType1").bodyMountingWeight(10.0)
				.priceInformation(new PriceInformationDto(100.0, 90.0, "€", null))
				.secondLevelCategoryName("SecondCategory1").secondLevelCategorySortId(1).standard(true).selected(true)
				.fixed(true).hidden(false).pseudoCode(false).rebatable(true).legacyCodeType("LegacyType1")
				.configurationStatus(null).componentType("ComponentType1").build();

		VehicleConfigurationEquipmentDto equipment2 = VehicleConfigurationEquipmentDto.builder().code("DEF")
				.codeType("0").source("Source2").serialType("SerialType2").packageInformation("PackageInfo2")
				.categoryName("Category2").subCategoryStr("SubCategory2").name("test Option 2")
				.bodyMountingWeightType("WeightType2").bodyMountingWeight(20.0)
				.priceInformation(new PriceInformationDto(200.0, 180.0, "€", null))
				.secondLevelCategoryName("SecondCategory2").secondLevelCategorySortId(2).standard(false).selected(true)
				.fixed(false).hidden(false).pseudoCode(true).rebatable(false).legacyCodeType("LegacyType2")
				.configurationStatus(null).componentType("ComponentType2").build();

		VehicleConfigurationEquipmentDto equipment3 = VehicleConfigurationEquipmentDto.builder().code("FGH")
				.codeType("0").source("Source2").serialType("SerialType2").packageInformation("PackageInfo2")
				.categoryName("Category2").subCategoryStr("SubCategory2").name("test Option 3")
				.bodyMountingWeightType("WeightType2").bodyMountingWeight(20.0)
				.priceInformation(new PriceInformationDto(300.0, 180.0, "€", null))
				.secondLevelCategoryName("SecondCategory2").secondLevelCategorySortId(2).standard(false).selected(true)
				.fixed(false).hidden(false).pseudoCode(true).rebatable(false).legacyCodeType("LegacyType2")
				.configurationStatus(null).componentType("ComponentType2").build();

		equipmentList.add(equipment1);
		equipmentList.add(equipment2);
		equipmentList.add(equipment3);
		return equipmentList;
	}

	private List<SelectableOptionCodeDto> mockOptions() {
		List<SelectableOptionCodeDto> options = new ArrayList<>();

		SelectableOptionCodeDto option1 = SelectableOptionCodeDto.builder().id("1").componentSortId(1).codeType("0")
				.legacyCodeType("LegacyType1").code("ABC").name("test Option 1").description("Description 1")
				.componentType("ComponentType1").weight(new WeightDto(10.0, "kg")).secondLevelCategoryName("Category1")
				.secondLevelCategorySortId(1).priceInformation(new PriceInformationDto(100.0, 90.0, "€", null))
				.standard(false).selected(true).fixed(false).hidden(false).pseudoCode(false).rebatable(false)
				.ralColorCode("RAL1").salesReference("SalesRef1").locked(false).valid(false).existing(true).build();

		SelectableOptionCodeDto option2 = SelectableOptionCodeDto.builder().id("2").componentSortId(2).codeType("0")
				.legacyCodeType("LegacyType2").code("DEF").name("test Option 2").description("Description 2")
				.componentType("ComponentType2").weight(new WeightDto(20.0, "kg")).secondLevelCategoryName("Category2")
				.secondLevelCategorySortId(2).priceInformation(new PriceInformationDto(200.0, 180.0, "€", null))
				.standard(true).selected(true).fixed(true).hidden(false).pseudoCode(true).rebatable(true)
				.ralColorCode("RAL2").salesReference("SalesRef2").locked(true).valid(true).existing(false).build();

		options.add(option1);
		options.add(option2);

		return options;
	}
}
