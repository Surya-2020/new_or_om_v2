package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.AFAB_FAILURE_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.MANUAL;
import static com.mercedesbenz.om.common.util.OmConstants.ORDER_CONFIRMATION_KEY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.mercedesbenz.om.common.dto.CommissionNumberRange;
import com.mercedesbenz.om.common.dto.ExternalOrderId;
import com.mercedesbenz.om.common.dto.OrderDateRange;
import com.mercedesbenz.om.common.dto.orderconfirmation.OrderConfirmationRequestDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Contact;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderConfirmationRequest;
import com.mercedesbenz.om.common.entity.OrderConfirmationStatus;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.enumeration.OrderConfirmationOriginEnum;
import com.mercedesbenz.om.common.exception.ValidationException;
import com.mercedesbenz.om.common.repository.OrderConfirmationRequestRepository;
import com.mercedesbenz.om.common.repository.OrderConfirmationStatusRepository;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.ContactService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.util.OrderConfirmationUtils;

@ExtendWith(MockitoExtension.class)
class OrderConfirmationServiceImplTest {

    @Mock
    private OrderService orderService;

    @Mock
    private OrderVanBdiAmendmentServiceImpl orderVanBdiAmendmentServiceImpl;

    @Mock
    private SessionFactory sessionFactory;

    @Mock
    private AuthorityHelper authorityHelper;

    @Mock
    private OrderConfirmationRequestRepository orderConfirmationRepo;

    @Mock
    private ContactService contactService;

    @InjectMocks
    private OrderConfirmationServiceImpl orderConfirmationService;
    
    @Mock
    private OrderConfirmationStatusRepository orderConfirmationStatusRepository;
    private static final String source = "Manual";

    // Test triggerOrderConfirmation method - Commission Number Range
    @Test
    void testTriggerOrderConfirmation_CommissionNumberRange() {
        // Given
        OrderConfirmationOriginEnum originEnum = OrderConfirmationOriginEnum.COMMISSION_NUMBER_RANGE;
        OrderConfirmationRequestDto request = new OrderConfirmationRequestDto();
        Long brandId = 1L;

        CommissionNumberRange commissionRange = new CommissionNumberRange("12345", "12346");
        request.setCommissionNumRange(List.of(commissionRange));

        List<String> commissionNumbers = Arrays.asList("12345", "12346");
        List<Order> orders = createMockOrders();

        // Mock static method and service calls
        try (MockedStatic<OrderConfirmationUtils> mockedUtils = Mockito.mockStatic(OrderConfirmationUtils.class)) {
            mockedUtils.when(() -> OrderConfirmationUtils.expandCommissionNumRange(any())).thenReturn(commissionNumbers);

            when(orderService.getAllOrdersFromCommissionNumber(commissionNumbers, brandId)).thenReturn(orders);
            when(contactService.findAllContactsByBrandId(anySet())).thenReturn(createMockContacts());

            // When
            Long result = orderConfirmationService.triggerOrderConfirmation(originEnum, request, brandId);

            // Then
            assertEquals(brandId, result);
            verify(orderService).getAllOrdersFromCommissionNumber(commissionNumbers, brandId);
            verify(contactService).findAllContactsByBrandId(anySet());
        }
    }

    // Test triggerOrderConfirmation method - External Order ID Range
    @Test
    void testTriggerOrderConfirmation_ExternalOrderIdRange() {
        // Given
        OrderConfirmationOriginEnum originEnum = OrderConfirmationOriginEnum.EXTERNAL_ORDER_ID_RANGE;
        OrderConfirmationRequestDto request = new OrderConfirmationRequestDto();
        Long brandId = 1L;

        ExternalOrderId extOrderId = new ExternalOrderId("EXT001", "EXT002");
        request.setExternalOrderId(List.of(extOrderId));

        List<String> extOrderIds = Arrays.asList("EXT001", "EXT002");
        List<Order> orders = createMockOrders();

        // Mock static method and service calls
        try (MockedStatic<OrderConfirmationUtils> mockedUtils = Mockito.mockStatic(OrderConfirmationUtils.class)) {
            mockedUtils.when(() -> OrderConfirmationUtils.expandExtOrderIdRange(any())).thenReturn(extOrderIds);
         
            when(orderService.getAllOrdersFromExtOrderId(extOrderIds, brandId)).thenReturn(orders);
            when(contactService.findAllContactsByBrandId(anySet())).thenReturn(createMockContacts());

            // When
            Long result = orderConfirmationService.triggerOrderConfirmation(originEnum, request, brandId);

            // Then
            assertEquals(brandId, result);
            verify(orderService).getAllOrdersFromExtOrderId(extOrderIds, brandId);
            verify(contactService).findAllContactsByBrandId(anySet());
        }
    }

    // Test triggerOrderConfirmation method - Order Date Range
    @Test
    void testTriggerOrderConfirmation_OrderDateRange() {
        // Given
        OrderConfirmationOriginEnum originEnum = OrderConfirmationOriginEnum.ORDER_DATE_RANGE;
        OrderConfirmationRequestDto request = new OrderConfirmationRequestDto();
        Long brandId = 1L;

        OrderDateRange orderDateRange = new OrderDateRange(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2));
        request.setOrderDateRange(orderDateRange);

        List<LocalDate> orderDates = Arrays.asList(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2));
        List<Order> orders = createMockOrders();

        // Mock static method and service calls
        try (MockedStatic<OrderConfirmationUtils> mockedUtils = Mockito.mockStatic(OrderConfirmationUtils.class)) {
            mockedUtils.when(() -> OrderConfirmationUtils.expandOrderDateRanges(any())).thenReturn(orderDates);

            when(orderService.getAllOrdersFromOrderDate(orderDates, brandId)).thenReturn(orders);
            when(contactService.findAllContactsByBrandId(anySet())).thenReturn(createMockContacts());

            // When
            Long result = orderConfirmationService.triggerOrderConfirmation(originEnum, request, brandId);

            // Then
            assertEquals(brandId, result);
            verify(orderService).getAllOrdersFromOrderDate(orderDates, brandId);
            verify(contactService).findAllContactsByBrandId(anySet());
        }
    }

    // Test triggerOrderConfirmation method - No matching enum
    @Test
    void testTriggerOrderConfirmation_NoMatchingEnum() {
        // Given
        OrderConfirmationOriginEnum originEnum = null;
        OrderConfirmationRequestDto request = new OrderConfirmationRequestDto();
        Long brandId = 1L;

        // When
        Long result = orderConfirmationService.triggerOrderConfirmation(originEnum, request, brandId);

        // Then
        assertEquals(brandId, result);
        verify(orderService, never()).getAllOrdersFromCommissionNumber(any(), anyLong());
        verify(orderService, never()).getAllOrdersFromExtOrderId(any(), anyLong());
        verify(orderService, never()).getAllOrdersFromOrderDate(any(), anyLong());
    }

    // Test getActiveOrderConfirmationRequest method
    @Test
    void testGetActiveOrderConfirmationRequest() {
        // Given
        List<OrderConfirmationRequest> expectedRequests = createMockOrderConfirmationRequests();
        when(orderConfirmationRepo.getAllActiveOrderConfirmationRequest()).thenReturn(expectedRequests);

        // When
        List<OrderConfirmationRequest> result = orderConfirmationService.getActiveOrderConfirmationRequest();

        // Then
        assertEquals(expectedRequests, result);
        verify(orderConfirmationRepo).getAllActiveOrderConfirmationRequest();
    }

    // Test saveOrderConfirmationRequest method
    @Test
    void testSaveOrderConfirmationRequest() {
        // Given
        OrderConfirmationRequest request = new OrderConfirmationRequest();

        // When
        orderConfirmationService.saveOrderConfirmationRequest(request);

        // Then
        verify(orderConfirmationRepo).save(request);
    }

    // Test getAllContactsFromBrand method
    @Test
    void testGetAllContactsFromBrand() {
        // Given
        Long brandId = 1L;
        List<Contact> expectedContacts = createMockContacts();
        when(contactService.all(brandId)).thenReturn(expectedContacts);

        // When
        List<Contact> result = orderConfirmationService.getAllContactsFromBrand(brandId);

        // Then
        assertEquals(expectedContacts, result);
        verify(contactService).all(brandId);
    }

    // Test processOrderDateRangeOrders private method - Single date
    @Test
    void testProcessOrderDateRangeOrders_SingleDate() throws Exception {
        // Given
        OrderConfirmationRequestDto request = new OrderConfirmationRequestDto();
        OrderDateRange orderDateRange = new OrderDateRange(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 1));
        request.setOrderDateRange(orderDateRange);

        Long brandId = 1L;
        List<LocalDate> orderDates = Arrays.asList(LocalDate.now());
        List<Order> orders = createMockOrders();

        try (MockedStatic<OrderConfirmationUtils> mockedUtils = Mockito.mockStatic(OrderConfirmationUtils.class)) {
            mockedUtils.when(() -> OrderConfirmationUtils.expandOrderDateRanges(any())).thenReturn(orderDates);

            when(orderService.getAllOrdersFromOrderDate(orderDates, brandId)).thenReturn(orders);
            when(contactService.findAllContactsByBrandId(anySet())).thenReturn(createMockContacts());

            // When
            ReflectionTestUtils.invokeMethod(orderConfirmationService, "processOrderDateRangeOrders", request, brandId);

            // Then
            verify(orderService).getAllOrdersFromOrderDate(orderDates, brandId);
            verify(contactService).findAllContactsByBrandId(anySet());
        }
    }

    // Test processOrderDateRangeOrders private method - Date range
    @Test
    void testProcessOrderDateRangeOrders_DateRange() throws Exception {
        // Given
        OrderConfirmationRequestDto request = new OrderConfirmationRequestDto();
        OrderDateRange orderDateRange = new OrderDateRange(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2));
        request.setOrderDateRange(orderDateRange);

        Long brandId = 1L;
        List<LocalDate> orderDates = Arrays.asList(LocalDate.now(), LocalDate.now());
        List<Order> orders = createMockOrders();

        try (MockedStatic<OrderConfirmationUtils> mockedUtils = Mockito.mockStatic(OrderConfirmationUtils.class)) {
            mockedUtils.when(() -> OrderConfirmationUtils.expandOrderDateRanges(any())).thenReturn(orderDates);

            when(orderService.getAllOrdersFromOrderDate(orderDates, brandId)).thenReturn(orders);
            when(contactService.findAllContactsByBrandId(anySet())).thenReturn(createMockContacts());

            // When
            ReflectionTestUtils.invokeMethod(orderConfirmationService, "processOrderDateRangeOrders", request, brandId);

            // Then
            verify(orderService).getAllOrdersFromOrderDate(orderDates, brandId);
            verify(contactService).findAllContactsByBrandId(anySet());
        }
    }

    // Test processExtOrderIdRangeOrders private method - Single ID
    @Test
    void testProcessExtOrderIdRangeOrders_SingleId() throws Exception {
        // Given
        OrderConfirmationRequestDto request = new OrderConfirmationRequestDto();
        ExternalOrderId extOrderIdRange = new ExternalOrderId("EXT001", "EXT001");
        request.setExternalOrderId(List.of(extOrderIdRange));

        Long brandId = 1L;
        List<String> extOrderIds = Arrays.asList("EXT001");
        List<Order> orders = createMockOrders();

        try (MockedStatic<OrderConfirmationUtils> mockedUtils = Mockito.mockStatic(OrderConfirmationUtils.class)) {
            mockedUtils.when(() -> OrderConfirmationUtils.expandExtOrderIdRange(any())).thenReturn(extOrderIds);

            when(orderService.getAllOrdersFromExtOrderId(extOrderIds, brandId)).thenReturn(orders);
            when(contactService.findAllContactsByBrandId(anySet())).thenReturn(createMockContacts());

            // When
            ReflectionTestUtils.invokeMethod(orderConfirmationService, "processExtOrderIdRangeOrders", request, brandId);

            // Then
            verify(orderService).getAllOrdersFromExtOrderId(extOrderIds, brandId);
            verify(contactService).findAllContactsByBrandId(anySet());
        }
    }

    // Test processExtOrderIdRangeOrders private method - Range
    @Test
    void testProcessExtOrderIdRangeOrders_Range() throws Exception {
        // Given
        OrderConfirmationRequestDto request = new OrderConfirmationRequestDto();
        ExternalOrderId extOrderIdRange = new ExternalOrderId("EXT001", "EXT002");
        request.setExternalOrderId(List.of(extOrderIdRange));

        Long brandId = 1L;
        List<String> extOrderIds = Arrays.asList("EXT001", "EXT002");
        List<Order> orders = createMockOrders();

        try (MockedStatic<OrderConfirmationUtils> mockedUtils = Mockito.mockStatic(OrderConfirmationUtils.class)) {
            mockedUtils.when(() -> OrderConfirmationUtils.expandExtOrderIdRange(any())).thenReturn(extOrderIds);

            when(orderService.getAllOrdersFromExtOrderId(extOrderIds, brandId)).thenReturn(orders);
            when(contactService.findAllContactsByBrandId(anySet())).thenReturn(createMockContacts());

            // When
            ReflectionTestUtils.invokeMethod(orderConfirmationService, "processExtOrderIdRangeOrders", request, brandId);

            // Then
            verify(orderService).getAllOrdersFromExtOrderId(extOrderIds, brandId);
            verify(contactService).findAllContactsByBrandId(anySet());
        }
    }

    // Test processCNRangeOrders private method - Single number
    @Test
    void testProcessCNRangeOrders_SingleNumber() throws Exception {
        // Given
        OrderConfirmationRequestDto request = new OrderConfirmationRequestDto();
        CommissionNumberRange commissionRange = new CommissionNumberRange("12345", "12345");
        request.setCommissionNumRange(List.of(commissionRange));

        Long brandId = 1L;
        List<String> commissionNumbers = Arrays.asList("12345");
        List<Order> orders = createMockOrders();

        try (MockedStatic<OrderConfirmationUtils> mockedUtils = Mockito.mockStatic(OrderConfirmationUtils.class)) {
            mockedUtils.when(() -> OrderConfirmationUtils.expandCommissionNumRange(any())).thenReturn(commissionNumbers);

            when(orderService.getAllOrdersFromCommissionNumber(commissionNumbers, brandId)).thenReturn(orders);
            when(contactService.findAllContactsByBrandId(anySet())).thenReturn(createMockContacts());

            // When
            ReflectionTestUtils.invokeMethod(orderConfirmationService, "processCNRangeOrders", request, brandId);

            // Then
            verify(orderService).getAllOrdersFromCommissionNumber(commissionNumbers, brandId);
            verify(contactService).findAllContactsByBrandId(anySet());
        }
    }

    // Test processCNRangeOrders private method - Range
    @Test
    void testProcessCNRangeOrders_Range() throws Exception {
        // Given
        OrderConfirmationRequestDto request = new OrderConfirmationRequestDto();
        CommissionNumberRange commissionRange = new CommissionNumberRange("12345", "12347");
        request.setCommissionNumRange(List.of(commissionRange));

        Long brandId = 1L;
        List<String> commissionNumbers = Arrays.asList("12345", "12346", "12347");
        List<Order> orders = createMockOrders();

        try (MockedStatic<OrderConfirmationUtils> mockedUtils = Mockito.mockStatic(OrderConfirmationUtils.class)) {
            mockedUtils.when(() -> OrderConfirmationUtils.expandCommissionNumRange(any())).thenReturn(commissionNumbers);

            when(orderService.getAllOrdersFromCommissionNumber(commissionNumbers, brandId)).thenReturn(orders);
            when(contactService.findAllContactsByBrandId(anySet())).thenReturn(createMockContacts());
            when(orderConfirmationStatusRepository.findByConfirmationStatus(any())).thenReturn(mockConfimationStatus());
            // When
            ReflectionTestUtils.invokeMethod(orderConfirmationService, "processCNRangeOrders", request, brandId);

            // Then
            verify(orderService).getAllOrdersFromCommissionNumber(commissionNumbers, brandId);
            verify(contactService).findAllContactsByBrandId(anySet());
        }
    }

    // Test validateContactInfo private method - Valid contacts
    @Test
    void testValidateContactInfo_ValidContacts() throws Exception {
        // Given
        List<Order> orders = createMockOrders();
        List<Contact> contacts = createMockContacts();
        when(contactService.findAllContactsByBrandId(anySet())).thenReturn(contacts);

        // When & Then (should not throw exception)
        ReflectionTestUtils.invokeMethod(orderConfirmationService, "validateContactInfo", orders);

        verify(contactService).findAllContactsByBrandId(anySet());
    }

    // Test validateContactInfo private method - No contacts
    @Test
    void testValidateContactInfo_NoContacts() throws Exception {
        // Given
        List<Order> orders = createMockOrders();
        when(contactService.findAllContactsByBrandId(anySet())).thenReturn(Collections.emptyList());

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            ReflectionTestUtils.invokeMethod(orderConfirmationService, "validateContactInfo", orders);
        });

        assertEquals("Contact info is missing. Please update the Contact info.", exception.getMessage());
    }

    // Test validateContactInfo private method - Missing email
    @Test
    void testValidateContactInfo_MissingEmail() throws Exception {
        // Given
        List<Order> orders = createMockOrders();
        List<Contact> contacts = createMockContactsWithoutEmail();
        when(contactService.findAllContactsByBrandId(anySet())).thenReturn(contacts);

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            ReflectionTestUtils.invokeMethod(orderConfirmationService, "validateContactInfo", orders);
        });

        assertTrue(exception.getMessage().contains("Contact info is missing. Please update the Contact info for the following brands"));
    }

    // Test getOrdersMap private method
    @Test
    void testGetOrdersMap() throws Exception {
        // Given
        List<Order> orders = createMockOrders();

        // When
        Map<String, List<String>> result = (Map<String, List<String>>) ReflectionTestUtils.invokeMethod(orderConfirmationService, "getOrdersMap", orders);

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("FACTORY_ORDER_CONFIRMED"));
        assertEquals(2, result.get("FACTORY_ORDER_CONFIRMED").size());
    }

    // Test getBrand private method
    @Test
    void testGetBrand() throws Exception {
        // Given
        List<Order> orders = createMockOrders();

        // When
        Set<Long> result = (Set<Long>) ReflectionTestUtils.invokeMethod(orderConfirmationService, "getBrand", orders);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(1L));
    }

    // Test triggerOrderConfirmationAndSave private method
    @Test
    void testTriggerOrderConfirmationAndSave() throws Exception {
        // Given
        List<Order> orders = createMockOrdersForEligibility();

        // When
        ReflectionTestUtils.invokeMethod(orderConfirmationService, "triggerOrderConfirmationAndSave", orders, source);

        // Then - Verify that BDI service is called for eligible orders
        verify(orderVanBdiAmendmentServiceImpl, times(1)).amend(any(Order.class));
    }

    // Test triggerBdi public method
    @Test
    void testTriggerBdi() {
        // Given
        Order order = createMockOrder();

        // When
        orderConfirmationService.triggerBdi(order);

        // Then
        verify(orderVanBdiAmendmentServiceImpl).amend(order);
    }

    // Test isEligibleForOrderConfirmation private method - Eligible order
    @Test
    void testIsEligibleForOrderConfirmation_Eligible() throws Exception {
        // Given
        Order order = createMockOrderWithStatus(StatusState.FACTORY_ORDER_CONFIRMED);

        // When
        boolean result = (boolean) ReflectionTestUtils.invokeMethod(orderConfirmationService, "isEligibleForOrderConfirmation", order);

        // Then
        assertTrue(result);
    }

    // Test isEligibleForOrderConfirmation private method - Not eligible order
    @Test
    void testIsEligibleForOrderConfirmation_NotEligible() throws Exception {
        // Given
        Order order = createMockOrderWithStatus(StatusState.CREATION_REQUEST_SENT);

        // When
        boolean result = (boolean) ReflectionTestUtils.invokeMethod(orderConfirmationService, "isEligibleForOrderConfirmation", order);

        // Then
        assertFalse(result);
    }


    // Test setMetaData public method - Null metadata
    @Test
    void testSetMetaData_NullMetadata() {
        // Given
        Order order = new Order();
        order.setMetadata(null);

        // When
        orderConfirmationService.setMetaData(order);

        // Then
        assertNotNull(order.getMetadata());
        assertEquals("true", order.getMetadata().get(ORDER_CONFIRMATION_KEY));
    }

    // Test setMetaData public method - Existing metadata
    @Test
    void testSetMetaData_ExistingMetadata() {
        // Given
        Order order = new Order();
        Map<String, String> existingMetadata = new HashMap<>();
        existingMetadata.put("existing", "value");
        order.setMetadata(existingMetadata);

        // When
        orderConfirmationService.setMetaData(order);

        // Then
        assertEquals("true", order.getMetadata().get(ORDER_CONFIRMATION_KEY));
        assertEquals("value", order.getMetadata().get("existing"));
    }

    // Test saveOrderConfirmationRequest private method - Success
    @Test
    void testSaveOrderConfirmationRequest_Success() throws Exception {
        // Given
        List<Order> orders = createMockOrders();
        
        StatelessSession statelessSession = mock(StatelessSession.class);
        Transaction transaction = mock(Transaction.class);

        when(sessionFactory.openStatelessSession()).thenReturn(statelessSession);
        when(statelessSession.beginTransaction()).thenReturn(transaction);
        when(authorityHelper.extractUser()).thenReturn("testUser");

        // When
        ReflectionTestUtils.invokeMethod(orderConfirmationService, "saveOrderConfirmationRequest", orders, source);

        // Then
        verify(sessionFactory).openStatelessSession();
        verify(statelessSession).beginTransaction();
        verify(transaction).commit();
        verify(statelessSession).close();
        verify(statelessSession, times(2)).insert(any(OrderConfirmationRequest.class));
        verify(statelessSession, times(2)).update(any(Order.class));
    }

    // Test saveOrderConfirmationRequest private method - Exception handling
    @Test
    void testSaveOrderConfirmationRequest_ExceptionHandling() throws Exception {
        // Given
        List<Order> orders = createMockOrders();
        StatelessSession statelessSession = mock(StatelessSession.class);
        Transaction transaction = mock(Transaction.class);

        when(sessionFactory.openStatelessSession()).thenReturn(statelessSession);
        when(statelessSession.beginTransaction()).thenReturn(transaction);
        when(authorityHelper.extractUser()).thenReturn("testUser");
        doThrow(new RuntimeException("Test exception")).when(statelessSession).insert(any());

        // When
        ReflectionTestUtils.invokeMethod(orderConfirmationService, "saveOrderConfirmationRequest", orders, source);

        // Then
        verify(transaction).rollback();
        verify(statelessSession).close();
    }

    // Test saveOrderConfirmationRequest private method - Session close exception
    @Test
    void testSaveOrderConfirmationRequest_SessionCloseException() throws Exception {
        // Given
        List<Order> orders = createMockOrders();
        StatelessSession statelessSession = mock(StatelessSession.class);
        Transaction transaction = mock(Transaction.class);

        when(sessionFactory.openStatelessSession()).thenReturn(statelessSession);
        when(statelessSession.beginTransaction()).thenReturn(transaction);
        when(authorityHelper.extractUser()).thenReturn("testUser");
        doThrow(new RuntimeException("Close exception")).when(statelessSession).close();

        // When
        ReflectionTestUtils.invokeMethod(orderConfirmationService, "saveOrderConfirmationRequest", orders, source);

        // Then
        verify(transaction).commit();
    }

    // Test updateOrder private method
    @Test
    void testUpdateOrder() throws Exception {
        // Given
        Order order = createMockOrder();
        StatelessSession statelessSession = mock(StatelessSession.class);
        when(authorityHelper.extractUser()).thenReturn("testUser");

        // When
        ReflectionTestUtils.invokeMethod(orderConfirmationService, "updateOrder", order, statelessSession);

        // Then
        assertNotNull(order.getLastModifiedBy());
        assertNotNull(order.getLastModifiedDate());
        assertEquals("testUser", order.getLastModifiedBy());
        verify(statelessSession).update(order);
    }

    // Test getOrderConfirmationRequest private method - With AFAB failure
    @Test
    void testGetOrderConfirmationRequest_WithAfabFailure() throws Exception {
        // Given
        Order order = createMockOrder();
        order.setTransmissionFailure(true);

        // When
        OrderConfirmationRequest result = (OrderConfirmationRequest) ReflectionTestUtils.invokeMethod(orderConfirmationService, "getOrderConfirmationRequest", order, source);

        // Then
        assertNotNull(result);
        assertEquals(MANUAL, result.getSourceOfTrigger());
        assertEquals(order.getNumber(), result.getCommissionNumber());
        assertFalse(result.getAfabStatus());
        assertEquals(AFAB_FAILURE_MSG, result.getErrorAfab());
        assertTrue(result.getIsActive());
        assertEquals(order, result.getOrder());
        assertEquals(order.getBrand(), result.getBrand());
        assertEquals(1, result.getAfabRetryCount());
    }

    // Test getOrderConfirmationRequest private method - Without AFAB failure
    @Test
    void testGetOrderConfirmationRequest_WithoutAfabFailure() throws Exception {
        // Given
        Order order = createMockOrder();
        order.setTransmissionFailure(false);

        // When
        OrderConfirmationRequest result = (OrderConfirmationRequest) ReflectionTestUtils.invokeMethod(orderConfirmationService, "getOrderConfirmationRequest", order, source);

        // Then
        assertNotNull(result);
        assertEquals(MANUAL, result.getSourceOfTrigger());
        assertEquals(order.getNumber(), result.getCommissionNumber());
        assertTrue(result.getAfabStatus());
        assertEquals(null, result.getErrorAfab());
        assertTrue(result.getIsActive());
        assertEquals(order, result.getOrder());
        assertEquals(order.getBrand(), result.getBrand());
     
    }

    // Helper methods for creating mock objects
    private List<Order> createMockOrders() {
        Order order1 = createMockOrderWithStatus(StatusState.FACTORY_ORDER_CONFIRMED);
        order1.setNumber("12345");
        order1.setExternalOrderId("EXT001");

        Order order2 = createMockOrderWithStatus(StatusState.FACTORY_ORDER_CONFIRMED);
        order2.setNumber("12346");
        order2.setExternalOrderId("EXT002");

        return Arrays.asList(order1, order2);
    }

    private List<Order> createMockOrdersForEligibility() {
        Order order1 = createMockOrderWithStatus(StatusState.FACTORY_ORDER_CONFIRMED);
        order1.setNumber("12345");

        Order order2 = createMockOrderWithStatus(StatusState.CREATED);
        order2.setNumber("12346");

        return Arrays.asList(order1, order2);
    }

    private Order createMockOrder() {
        Order order = new Order();
        order.setNumber("12345");
        order.setExternalOrderId("EXT001");

        Brand brand = new Brand();
        brand.setId(1L);
        brand.setName("Mercedes");        
        Organization organization = new Organization();
        organization.setOrganizationLevel(OrganizationLevel.DE);
        brand.setOrganization(organization);
        order.setBrand(brand);

        return order;
    }

    private Order createMockOrderWithStatus(StatusState statusState) {
        Order order = createMockOrder();

        OrderStatus status = new OrderStatus();
        status.setState(statusState);
        order.setStatus(status);

        return order;
    }

    private List<Contact> createMockContacts() {
        Contact contact = new Contact();
        contact.setEmail("test@test.com");

        Brand brand = new Brand();
        brand.setId(1L);
        brand.setName("Mercedes");
        contact.setBrand(brand);

        return Arrays.asList(contact);
    }

    private List<Contact> createMockContactsWithoutEmail() {
        Contact contact = new Contact();
        contact.setEmail(""); // Empty email

        Brand brand = new Brand();
        brand.setId(1L);
        brand.setName("Mercedes");
        contact.setBrand(brand);

        return Arrays.asList(contact);
    }

    private List<OrderConfirmationRequest> createMockOrderConfirmationRequests() {
        OrderConfirmationRequest request1 = new OrderConfirmationRequest();
        request1.setCommissionNumber("12345");
        request1.setIsActive(true);

        OrderConfirmationRequest request2 = new OrderConfirmationRequest();
        request2.setCommissionNumber("12346");
        request2.setIsActive(true);

        return Arrays.asList(request1, request2);
    }
    
    private OrderConfirmationStatus mockConfimationStatus() {
		return OrderConfirmationStatus.builder()
				.id(2l)
				.confirmationStatus("Request sent")
				.build();
}
    
}
