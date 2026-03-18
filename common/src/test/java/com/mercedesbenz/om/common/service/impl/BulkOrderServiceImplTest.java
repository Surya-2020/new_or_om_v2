package com.mercedesbenz.om.common.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import com.mercedesbenz.om.common.dto.bulkorder.BulkOrderDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BulkOrderDetails;
import com.mercedesbenz.om.common.entity.BulkOrderMaster;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.Session;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.exception.BulkOrderFileException;
import com.mercedesbenz.om.common.repository.BulkOrderDetailsRepository;
import com.mercedesbenz.om.common.repository.BulkOrderMasterRepository;
import com.mercedesbenz.om.common.repository.CustomerInfoRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.AutomatedOrderTransmissionService;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.BuildabilityService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.DeliveryLocationService;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.NotificationSettingService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.OrderStatusService;
import com.mercedesbenz.om.common.service.PriceProtectionService;
import com.mercedesbenz.om.common.service.SessionService;
import com.mercedesbenz.om.common.service.UserNotificationService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BulkOrderServiceImplTest {

	@Mock
	private BulkOrderMasterRepository bulkOrderMasterRepository;

	@Mock
	private BulkOrderDetailsRepository bulkOrderDetailsRepository;

	@Mock
	private OrderServiceImpl orderServiceImpl;

	@Mock
	private OrderRepository orderRepository;

	@Mock
	private BuildabilityService buildabilityService;

	@Mock
	private BrandService brandService;

	@Mock
	private SessionService sessionService;

	@Mock
	private MasterDataService masterDataService;

	@Mock
	private CountryService countryService;

	@Mock
	private NotificationSettingService notificationSettingService;

	@Mock
	private SessionFactory sessionFactory;

	@Mock
	private AuthorityHelper authorityHelper;

	@Mock
	private DeliveryLocationService deliveryLocationService;

	@Mock
	private OrderStatusService statusService;

	@Mock
	private PriceProtectionService priceProtectionService;

	@Mock
	private CustomerInfoRepository customerInfoRepository;

	@Mock
	private BulkOrderCreationServiceImpl bulkOrderCreationServiceImpl;

	@Mock
	private OrderService orderService;

	@Mock
	private UserNotificationService userNotificationService;

	@Mock
	private AutomatedOrderTransmissionService automatedOrderTransmissionService;

	@InjectMocks
	private BulkOrderServiceImpl bulkOrderService;



	@BeforeEach
	void setUp() {
		ReflectionTestUtils.setField(bulkOrderService, "sessionFactory", sessionFactory);
	}



	@Test
	void testProcessExcel_WithInvalidFile() throws Exception {
		// Given
		MultipartFile mockFile = mock(MultipartFile.class);
		when(mockFile.getOriginalFilename()).thenReturn("test.txt");

		// When & Then
		assertThrows(BulkOrderFileException.class, () -> {
			bulkOrderService.processExcel(mockFile, 1L, "en", "testUser");
		});
	}


	@Test
	void testGetUploadStatus_WithNoActiveBulkOrder() {
		// Given
		when(bulkOrderMasterRepository.findByBrandIdAndIsActiveTrue(anyLong())).thenReturn(Optional.empty());

		// When
		BulkOrderDto result = bulkOrderService.getUploadStatus(1L);

		// Then
		assertNotNull(result);
		assertTrue(result.getBulkOrderDetailsDto().isEmpty());
	}

	@Test
	void testIsBuildable_WithValidDate() {
		// Given
		BulkOrderMaster master = mock(BulkOrderMaster.class);
		when(master.getLastBuildabilityCheckDate()).thenReturn(ZonedDateTime.now());
		when(master.getCreatedDate()).thenReturn(ZonedDateTime.now());

		// When
		boolean result = bulkOrderService.isBuildable(master);

		// Then
		assertTrue(result);
	}

	@Test
	void testDeleteDetail_WithValidId() {
		// Given
		BulkOrderDetails details = mock(BulkOrderDetails.class);
		BulkOrderMaster master = mock(BulkOrderMaster.class);

		when(bulkOrderDetailsRepository.findById(anyLong())).thenReturn(Optional.of(details));
		when(details.getBulkOrderMaster()).thenReturn(master);

		// When
		BulkOrderMaster result = bulkOrderService.deleteDetail(1L);

		// Then
		assertNotNull(result);
		verify(details).setIsActive(false);
		verify(bulkOrderDetailsRepository).save(details);
	}

	@Test
	void testProcessBuildabilityCheck_WithValidData() {
		// Given
		var details = mockBulkOrderDetails().get(0);
		var bulkOrderMaster = mockBulkOrderMaster();

		StatelessSession mockSession = mock(StatelessSession.class);
		when(sessionFactory.openStatelessSession()).thenReturn(mockSession);

		// When
		bulkOrderService.processBuildabilityCheck(details, bulkOrderMaster);

		// Then
		verify(mockSession).beginTransaction();
		verify(mockSession).close();
	}

	@Test
	void testPlaceBulkOrders_WithValidBrandId() {
		// Given
		BulkOrderMaster master = mock(BulkOrderMaster.class);
		when(bulkOrderMasterRepository.getBulkOrderMasterFromBrandId(anyLong())).thenReturn(master);

		// When
		Long result = bulkOrderService.placeBulkOrders(1L);

		// Then
		assertNotNull(result);
		verify(bulkOrderMasterRepository).getBulkOrderMasterFromBrandId(anyLong());
		verify(bulkOrderDetailsRepository).updateOrderStatusToPlaced(anyLong(), anyString());
	}

	@Test
	void testRefreshBuildabilityCheck_WithValidData() {
		// Given
		var details =List.of( mockBulkOrderDetails().get(0));
		StatelessSession mockSession = mock(StatelessSession.class);
		when(sessionFactory.openStatelessSession()).thenReturn(mockSession);
        Transaction mockTx = mock(Transaction.class);
        when(mockSession.beginTransaction()).thenReturn(mockTx);
		// When
		bulkOrderService.refreshBuildabilityCheck(details);

		// Then
		verify(mockSession).beginTransaction();
		verify(mockSession).close();
	}

	@Test
	void testProcessBulkOrderPlacement_WithValidData() {
		// Given
		var details = mockBulkOrderDetails().get(0);
		var bulkOrderMaster = mockBulkOrderMaster();

		
		List<Order> orderList = mockOrder();

		when(bulkOrderCreationServiceImpl.createBulkOrdersForDE(any())).thenReturn(orderList);
		when(bulkOrderCreationServiceImpl.createBulkOrdersForMOC(any())).thenReturn(orderList);
		
		StatelessSession mockSession = mock(StatelessSession.class);
		when(sessionFactory.openStatelessSession()).thenReturn(mockSession);
        Transaction mockTx = mock(Transaction.class);
        when(mockSession.beginTransaction()).thenReturn(mockTx);
		// When
		
			bulkOrderService.processBulkOrderPlacement(details, bulkOrderMaster);	

		// Then	
		assertNotNull(details);
	}

	@Test
	void testSaveLastBuildabilityCheckDate() {
		// Given
		BulkOrderMaster master = mock(BulkOrderMaster.class);

		// When
		bulkOrderService.saveLastBuildabilityCheckDate(master);

		// Then
		verify(master).setLastBuildabilityCheckDate(any());
		verify(bulkOrderMasterRepository).save(master);
	}

	@Test
	void testSaveErrorMessageForBuildabilityCheck() {
		// Given
		BulkOrderDetails details = mockBulkOrderDetails().get(0);
		String errorMsg = "Test error";

		// When
		bulkOrderService.saveErrorMessageForBuildabilityCheck(details, errorMsg);

		// Then
	     assertNotNull(details);
	}



	@Test
	void testGetBulkOrderDetailsByMasterId() {
		// Given
		List<BulkOrderDetails> detailsList = new ArrayList<>();
		when(bulkOrderDetailsRepository.findByBulkOrderMasterIdAndActiveTrue(anyLong())).thenReturn(detailsList);

		// When
		List<BulkOrderDetails> result = bulkOrderService.getBulkOrderDetailsByMasterId(1L);

		// Then
		assertEquals(detailsList, result);
	}

	@Test
	void testGetBulkOrderMasterFromBrandId() {
		// Given
		BulkOrderMaster master = mock(BulkOrderMaster.class);
		when(bulkOrderMasterRepository.getBulkOrderMasterFromBrandId(anyLong())).thenReturn(master);

		// When
		BulkOrderMaster result = bulkOrderService.getBulkOrderMasterFromBrandId(1L);

		// Then
		assertEquals(master, result);
	}

	@Test
	void testGetBulkOrderDetailsForBuildabilityCheck() {
		// Given
		List<BulkOrderDetails> detailsList = new ArrayList<>();
		when(bulkOrderDetailsRepository.getBulkOrderDetailsForBuildabilityCheck()).thenReturn(detailsList);

		// When
		List<BulkOrderDetails> result = bulkOrderService.getBulkOrderDetailsForBuildabilityCheck();

		// Then
		assertEquals(detailsList, result);
	}

	@Test
	void testAreAllBulkOrderDetailsInGreen_WithAllGreen() {
		// Given
		Long masterId = 1L;
		when(bulkOrderDetailsRepository.getDetailCountForAllGreen(eq(masterId), anyString())).thenReturn(2L);
		when(bulkOrderDetailsRepository.getBulkOrderDetailsCountAndActive(eq(masterId))).thenReturn(2L);

		// When
		boolean result = bulkOrderService.areAllBulkOrderDetailsInGreen(masterId);

		// Then
		assertTrue(result);
	}

	@Test
	void testGetBulkOrderDetails_WithValidMasterId() {
		// Given
		List<BulkOrderDetails> detailsList = new ArrayList<>();
		when(bulkOrderDetailsRepository.findByBulkOrderMasterIdAndActiveTrue(anyLong())).thenReturn(detailsList);

		// When
		List<BulkOrderDetails> result = bulkOrderService.getBulkOrderDetails(1L);

		// Then
		assertEquals(detailsList, result);
	}

	@Test
	void testGetBulkOrderDetailsCountAndActive() {
		// Given
		Long masterId = 1L;
		when(bulkOrderDetailsRepository.getBulkOrderDetailsCountAndActive(eq(masterId))).thenReturn(5L);

		// When
		long result = bulkOrderService.getBulkOrderDetailsCountAndActive(masterId);

		// Then
		assertEquals(5L, result);
	}

	@Test
	void testGetCountForBulkOrderDetailsProcessed() {
		// Given
		Long masterId = 1L;
		when(bulkOrderDetailsRepository.getCountForBulkOrderDetailsProcessed(eq(masterId), anyList())).thenReturn(3L);

		// When
		long result = bulkOrderService.getCountForBulkOrderDetailsProcessed(masterId);

		// Then
		assertEquals(3L, result);
	}

	@Test
	void testGetBulkDetail_WithValidId() {
		// Given
		BulkOrderDetails details = mock(BulkOrderDetails.class);
		when(bulkOrderDetailsRepository.findByIdAndIsActiveTrue(anyLong())).thenReturn(Optional.of(details));

		// When
		Optional<BulkOrderDetails> result = bulkOrderService.getBulkDetail(1L);

		// Then
		assertTrue(result.isPresent());
		assertEquals(details, result.get());
	}

	@Test
	void testGetOrderStatus_WithValidData() {
		// Given
	
		when(bulkOrderMasterRepository.findById(anyLong())).thenReturn(Optional.of(mockBulkOrderMaster() ));

		List<BulkOrderDetails> detailsList = mockBulkOrderDetails();
		when(bulkOrderDetailsRepository.findProcessedBulkOrderDetails(anyLong(), anyString())).thenReturn(detailsList);

		// When
		BulkOrderDto result = bulkOrderService.getOrderStatus(1L, 1L);

		// Then
		assertNotNull(result);
	}

	@Test
	void testGetBulkOrderMasterFromMasterId() {
		// Given
		BulkOrderMaster master = mock(BulkOrderMaster.class);
		when(bulkOrderMasterRepository.findById(anyLong())).thenReturn(Optional.of(master));

		// When
		Optional<BulkOrderMaster> result = bulkOrderService.getBulkOrderMasterFromMasterId(1L);

		// Then
		assertTrue(result.isPresent());
		assertEquals(master, result.get());
	}



	private List<BulkOrderDetails> mockBulkOrderDetails() {
		List<BulkOrderDetails> bulkOrderDetails = List.of(
				BulkOrderDetails.builder().orderingVolume(10).session(Session.builder().id(1l).build()).id(9l)
						.orderIds(List.of(2l)).requestedDeliveryDate(LocalDate.now() ).masterData(MasterData.builder().salesReferenceName("test").baumuster("test12").nst("ab").id(1l).portfolioId(2l).build()).country(Country.builder().countryName("test").countryCode("80").build() ).bulkOrderMaster(mockBulkOrderMaster()).codes(List.of("123", "234")).build(),
				BulkOrderDetails.builder().id(5l).orderingVolume(5).session(Session.builder().id(2l).build())
				.orderIds(List.of(3l)).requestedDeliveryDate(LocalDate.now() ).masterData(MasterData.builder().salesReferenceName("test").baumuster("test12").nst("ab").id(1l).portfolioId(2l).build()).country(Country.builder().countryName("test").countryCode("80").build() ).bulkOrderMaster(mockBulkOrderMaster()).codes(List.of("123", "567")).build());
		return bulkOrderDetails;

	}

	private BulkOrderMaster mockBulkOrderMaster() {
		BulkOrderMaster bulkOrderMaster = new BulkOrderMaster();
		bulkOrderMaster.setId(2L);
		bulkOrderMaster.setBrand(Brand.builder().id(1l).organization(Organization.builder().organizationLevel(OrganizationLevel.DE).build()) .build());

		return bulkOrderMaster;
	}
	
	private List<Order> mockOrder() {

		Order order1 = new Order();
		order1.setId(1l);
		order1.setStatus(OrderStatus.builder().state(StatusState.FACTORY_ORDER_CONFIRMED).build());
		Order order2 = new Order();
		order2.setStatus(OrderStatus.builder().state(StatusState.ORDER_MATCHING_FAILED).build());
		order2.setId(2l);

		List<Order> orders = List.of(order1, order2);
		return orders;
	}	


}
