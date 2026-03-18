package com.mercedesbenz.om.internal.scheduler.process;

import static com.mercedesbenz.om.common.util.OmConstants.AFAB_FAILURE_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.DELAS_ERROR_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.ORDER_CONFIRMATION_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.PROCESSED;
import static com.mercedesbenz.om.common.util.OmConstants.RETRY_LIMIT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import com.mercedesbenz.om.common.dto.cusmes.ErrorObject;
import com.mercedesbenz.om.common.dto.cusmes.MessageRequestEnvelope;
import com.mercedesbenz.om.common.dto.cusmes.MessageResponseEnvelope;
import com.mercedesbenz.om.common.dto.cusmes.PdfMap;
import com.mercedesbenz.om.common.dto.cusmes.ResponseStatusData;
import com.mercedesbenz.om.common.dto.cusmes.SingleMessageResponseData;
import com.mercedesbenz.om.common.dto.delas.OrderConfirmationRequestDTO;
import com.mercedesbenz.om.common.dto.delas.OrderConfirmationResponse;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Contact;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderConfirmationRequest;
import com.mercedesbenz.om.common.entity.OrderConfirmationStatus;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.property.CusmesProperty;
import com.mercedesbenz.om.common.property.DelasProperty;
import com.mercedesbenz.om.common.repository.OrderConfirmationStatusRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.service.CusmesService;
import com.mercedesbenz.om.common.service.DelasService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.impl.OrderConfirmationServiceImpl;
import com.mercedesbenz.om.common.util.RequestPayloadUtils;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderConfirmationProcessHelperTest {

    @Mock
    private OrderConfirmationServiceImpl orderConfirmationService;

    @Mock
    private DelasService delasService;

    @Mock
    private OrderService orderService;

    @Mock
    private CusmesService cusmesService;

    @Mock
    private DelasProperty delasProperty;
    
    @Mock
    private CusmesProperty cusmesProperty;

    @InjectMocks
    private OrderConfirmationProcessHelper orderConfirmationProcessHelper;
    @Mock
    private OrderConfirmationStatusRepository orderConfirmationStatusRepository;
    @Mock
	private OrderRepository orderRepository;
    
    private static final Long BRAND_ID = 1L;
    
    @BeforeEach
    void init() {
    	  when(cusmesProperty.retryLimit()).thenReturn("2");
    }

    // Test processOrderConfirmation - Empty request list
    @Test
    void testProcessOrderConfirmation_EmptyRequestList() {
        // Given
        when(orderConfirmationService.getActiveOrderConfirmationRequest()).thenReturn(Collections.emptyList());

        // When
        orderConfirmationProcessHelper.processOrderConfirmation();

        // Then
        verify(orderConfirmationService).getActiveOrderConfirmationRequest();
        // No further service interactions should occur with empty list
        verify(orderService, never()).findByCommissionNumber(anyString());
        verify(delasService, never()).getOrderConfirmationPdfDocument(any());
        verify(cusmesService, never()).getCusmesResponse(any());
    }

    // Test processOrderConfirmation - With AFAB failed requests only
   /* @Test
    void testProcessOrderConfirmation_OnlyAfabFailedRequests() {
        // Given
        List<OrderConfirmationRequest> requestList = createMockOrderConfirmationRequests();
        requestList.get(0).setAfabStatus(false); // Make first request AFAB failed
        requestList.get(0).setAfabRetryCount(1L); // Under retry limit
        requestList.get(1).setAfabStatus(false); // Make second request AFAB failed
        requestList.get(1).setAfabRetryCount(1L); // Under retry limit

        Order mockOrder1 = createMockOrder("CN001");
        Order mockOrder2 = createMockOrder("CN002");

        when(orderConfirmationService.getActiveOrderConfirmationRequest()).thenReturn(requestList);
        when(orderService.findByCommissionNumber("CN001")).thenReturn(Optional.of(mockOrder1));
        when(orderService.findByCommissionNumber("CN002")).thenReturn(Optional.of(mockOrder2));
        when(orderService.save(any())).thenReturn(new Order());

        // When
        orderConfirmationProcessHelper.processOrderConfirmation();

        // Then
        verify(orderConfirmationService).getActiveOrderConfirmationRequest();
        verify(orderService).findByCommissionNumber("CN001");
        verify(orderService).findByCommissionNumber("CN002");
        verify(orderConfirmationService).setMetaData(mockOrder1);
        verify(orderConfirmationService).setMetaData(mockOrder2);
        verify(orderConfirmationService).triggerBdi(mockOrder1);
        verify(orderConfirmationService).triggerBdi(mockOrder2);
        // Should not process DELAS/CusMes since all are AFAB failed
        verify(delasService, never()).getOrderConfirmationPdfDocument(any());
    }

    // Test processOrderConfirmation - With successful AFAB requests
    @Test
    void testProcessOrderConfirmation_SuccessfulAfabRequests() {
        // Given
        List<OrderConfirmationRequest> requestList = createMockOrderConfirmationRequests();
        requestList.get(0).setAfabStatus(true); // Make requests successful
        requestList.get(1).setAfabStatus(true);

        OrderConfirmationResponse delasResponse = new OrderConfirmationResponse();
        delasResponse.setPdfDocument("mock-pdf-content");

        MessageResponseEnvelope cusmesResponse = createMockSuccessfulCusmesResponse();
        List<Contact> contacts = createMockContacts();

        try (MockedStatic<RequestPayloadUtils> mockedUtils = Mockito.mockStatic(RequestPayloadUtils.class)) {
            mockedUtils.when(() -> RequestPayloadUtils.buildDelasRequestPayload(any(), anyString()))
                     .thenReturn(mock(OrderConfirmationRequestDTO.class));
            mockedUtils.when(() -> RequestPayloadUtils.getRequestForCusmes(any()))
                     .thenReturn(mock(MessageRequestEnvelope.class));

            when(orderConfirmationService.getActiveOrderConfirmationRequest()).thenReturn(requestList);
            when(delasProperty.techUser()).thenReturn("techUser");
            when(delasService.getOrderConfirmationPdfDocument(any())).thenReturn(delasResponse);
            when(orderConfirmationService.getAllContactsFromBrand(anyLong())).thenReturn(contacts);
            when(cusmesService.getCusmesResponse(any())).thenReturn(cusmesResponse);

            // When
            orderConfirmationProcessHelper.processOrderConfirmation();

            // Then
            verify(orderConfirmationService).getActiveOrderConfirmationRequest();
            verify(delasService, times(2)).getOrderConfirmationPdfDocument(any());
            verify(cusmesService).getCusmesResponse(any());
            // Should not retry AFAB since all are successful
            verify(orderService, never()).findByCommissionNumber(anyString());
        }
    }

    // Test processOrderConfirmation - Mixed AFAB success and failed requests
    /*@Test
    void testProcessOrderConfirmation_MixedAfabRequests() {
        // Given
        List<OrderConfirmationRequest> requestList = createMockOrderConfirmationRequests();
        requestList.get(0).setAfabStatus(false); // Failed
        requestList.get(0).setAfabRetryCount(1l); // Under retry limit
        requestList.get(1).setAfabStatus(true);  // Successful

        Order mockOrder = createMockOrder("CN001");
        OrderConfirmationResponse delasResponse = new OrderConfirmationResponse();
        delasResponse.setPdfDocument("mock-pdf-content");

        MessageResponseEnvelope cusmesResponse = createMockSuccessfulCusmesResponse();
        List<Contact> contacts = createMockContacts();

        try (MockedStatic<RequestPayloadUtils> mockedUtils = Mockito.mockStatic(RequestPayloadUtils.class)) {
            mockedUtils.when(() -> RequestPayloadUtils.buildDelasRequestPayload(any(), anyString()))
                     .thenReturn(mock(OrderConfirmationRequestDTO.class));
            mockedUtils.when(() -> RequestPayloadUtils.getRequestForCusmes(any()))
                     .thenReturn(mock(MessageRequestEnvelope.class));

            when(orderConfirmationService.getActiveOrderConfirmationRequest()).thenReturn(requestList);
            when(orderService.findByCommissionNumber("CN001")).thenReturn(Optional.of(mockOrder));
            when(delasProperty.techUser()).thenReturn("techUser");
            when(delasService.getOrderConfirmationPdfDocument(any())).thenReturn(delasResponse);
            when(orderConfirmationService.getAllContactsFromBrand(anyLong())).thenReturn(contacts);
            when(cusmesService.getCusmesResponse(any())).thenReturn(cusmesResponse);
            when(orderService.save(any())).thenReturn(new Order());

            // When
            orderConfirmationProcessHelper.processOrderConfirmation();

            // Then
            verify(orderConfirmationService).getActiveOrderConfirmationRequest();
            // Should retry AFAB for failed request
            verify(orderService).findByCommissionNumber("CN001");
            verify(orderConfirmationService).setMetaData(mockOrder);
            verify(orderConfirmationService).triggerBdi(mockOrder);
            // Should process DELAS/CusMes for successful request
            verify(delasService, times(1)).getOrderConfirmationPdfDocument(any());
            verify(cusmesService).getCusmesResponse(any());
        }
    }*/

    // Test processDelasAndCusmesRequests - Empty request list
    @Test
    void testProcessDelasAndCusmesRequests_EmptyList() throws Exception {
        // Given
        List<OrderConfirmationRequest> emptyList = Collections.emptyList();
        Map<Long, Set<String>> failureMap = new HashMap<>();

        // When
        ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "processDelasAndCusmesRequests", emptyList,2, failureMap);

        // Then
        verify(delasService, never()).getOrderConfirmationPdfDocument(any());
    }

    // Test processDelasAndCusmesRequests - With requests
    @Test
    void testProcessDelasAndCusmesRequests_WithRequests() throws Exception {
        // Given
        List<OrderConfirmationRequest> requestList = createMockOrderConfirmationRequests();

        OrderConfirmationResponse delasResponse = new OrderConfirmationResponse();
        delasResponse.setPdfDocument("mock-pdf-content");

        MessageResponseEnvelope cusmesResponse = createMockSuccessfulCusmesResponse();
        List<Contact> contacts = createMockContacts();
        Map<Long, Set<String>> failureMap = new HashMap<>();

        try (MockedStatic<RequestPayloadUtils> mockedUtils = Mockito.mockStatic(RequestPayloadUtils.class)) {
            mockedUtils.when(() -> RequestPayloadUtils.buildDelasRequestPayload(any(), anyString(), anyString()))
                     .thenReturn(mock(OrderConfirmationRequestDTO.class));
            mockedUtils.when(() -> RequestPayloadUtils.getRequestForCusmes(any()))
                     .thenReturn(mock(MessageRequestEnvelope.class));

            when(delasProperty.techUser()).thenReturn("techUser");
            when(cusmesProperty.chunksize()).thenReturn("20");
          //  when(cusmesProperty.retryLimit()).thenReturn("2");
            when(delasService.getOrderConfirmationPdfDocument(any())).thenReturn(delasResponse);
            when(orderConfirmationService.getAllContactsFromBrand(anyLong())).thenReturn(contacts);
            when(cusmesService.getCusmesResponse(any())).thenReturn(cusmesResponse);
            when(orderConfirmationStatusRepository.findByConfirmationStatus(any()))
            .thenReturn(mockConfimationStatus());

            // When
            ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "processDelasAndCusmesRequests", requestList,2, failureMap);

            // Then
            verify(delasService, times(2)).getOrderConfirmationPdfDocument(any());
            verify(cusmesService).getCusmesResponse(any());
        }
    }

    // Test fetchPdfStringFromDelas - Successful DELAS response
    @Test
    void testFetchPdfStringFromDelas_SuccessfulDelasResponse() throws Exception {
        // Given
        List<OrderConfirmationRequest> requestChunk = Arrays.asList(createMockOrderConfirmationRequest("CN001", 1L));
        List<OrderConfirmationRequest> reqForCusMes = new ArrayList<>();
        List<OrderConfirmationRequest> initialReqList = Arrays.asList(createMockOrderConfirmationRequest("CN001", 1L));
        Map<String, PdfMap> pdfMap = new HashMap<>();
        Map<Long, Set<String>> failureMap = new HashMap<>();

        OrderConfirmationResponse delasResponse = new OrderConfirmationResponse();
        delasResponse.setPdfDocument("mock-pdf-content");

        try (MockedStatic<RequestPayloadUtils> mockedUtils = Mockito.mockStatic(RequestPayloadUtils.class)) {
            mockedUtils.when(() -> RequestPayloadUtils.buildDelasRequestPayload(any(), anyString(),anyString()))
                     .thenReturn(mock(OrderConfirmationRequestDTO.class));

            when(delasProperty.techUser()).thenReturn("techUser");
            when(delasService.getOrderConfirmationPdfDocument(any())).thenReturn(delasResponse);

            // When
            ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "fetchPdfStringFromDelas", requestChunk, reqForCusMes, pdfMap, 2, initialReqList,failureMap);

            // Then
            verify(delasService).getOrderConfirmationPdfDocument(any());
            verify(orderConfirmationService).saveOrderConfirmationRequest(any());
           }
    }

    // Test fetchPdfStringFromDelas - Null DELAS response
    @Test
    void testFetchPdfStringFromDelas_NullDelasResponse() throws Exception {
        // Given
        OrderConfirmationRequest request = createMockOrderConfirmationRequest("CN002", 1L);
        List<OrderConfirmationRequest> requestChunk = Arrays.asList(request);
        List<OrderConfirmationRequest> reqForCusMes = Arrays.asList();
        List<OrderConfirmationRequest> initialReqList = Arrays.asList(request);
        Map<String, PdfMap> pdfMap = new HashMap<>();
        Map<Long, Set<String>> failureMap = new HashMap<>();

        try (MockedStatic<RequestPayloadUtils> mockedUtils = Mockito.mockStatic(RequestPayloadUtils.class)) {
            mockedUtils.when(() -> RequestPayloadUtils.buildDelasRequestPayload(any(), anyString(),anyString()))
                     .thenReturn(mock(OrderConfirmationRequestDTO.class));

            when(delasProperty.techUser()).thenReturn("techUser");
            when(delasService.getOrderConfirmationPdfDocument(any())).thenReturn(null);
            when(orderConfirmationStatusRepository.findByConfirmationStatus(any()))
            .thenReturn(mockConfimationStatus());

            // When
            ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "fetchPdfStringFromDelas", requestChunk, reqForCusMes, pdfMap,2, initialReqList, failureMap);

            // Then
            verify(delasService).getOrderConfirmationPdfDocument(any());
            verify(orderConfirmationService).saveOrderConfirmationRequest(any());
            assertFalse(request.getDelasStatus());
            assertEquals(DELAS_ERROR_MSG, request.getErrorDelas());
        }
    }

    // Test fetchPdfStringFromDelas - DELAS exception
    @Test
    void testFetchPdfStringFromDelas_DelasException() throws Exception {
        // Given
        OrderConfirmationRequest request = createMockOrderConfirmationRequest("CN003", 1L);
        List<OrderConfirmationRequest> requestChunk = Arrays.asList(request);
        List<OrderConfirmationRequest> reqForCusMes = Arrays.asList();
        List<OrderConfirmationRequest> initialReqList = Arrays.asList(request);
        Map<String, PdfMap> pdfMap = new HashMap<>();
        Map<Long, Set<String>> failureMap = new HashMap<>();

        RuntimeException testException = new RuntimeException("DELAS service error");

        try (MockedStatic<RequestPayloadUtils> mockedUtils = Mockito.mockStatic(RequestPayloadUtils.class)) {
            mockedUtils.when(() -> RequestPayloadUtils.buildDelasRequestPayload(any(), anyString(),anyString()))
                     .thenReturn(mock(OrderConfirmationRequestDTO.class));

            when(delasProperty.techUser()).thenReturn("techUser");

            when(delasService.getOrderConfirmationPdfDocument(any())).thenThrow(testException);
            when(orderConfirmationStatusRepository.findByConfirmationStatus(any()))
            .thenReturn(mockConfimationStatus());

            // When
            ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "fetchPdfStringFromDelas", requestChunk, reqForCusMes, pdfMap,2,initialReqList, failureMap);

            // Then
            verify(delasService).getOrderConfirmationPdfDocument(any());
            verify(orderConfirmationService).saveOrderConfirmationRequest(any());
            assertFalse(request.getDelasStatus());
            assertEquals("DELAS service error", request.getErrorDelas());
        }
    }

    // Test fetchPdfStringFromDelas - Retry limit exceeded
    @Test
    void testFetchPdfStringFromDelas_RetryLimitExceeded() throws Exception {
        // Given
        OrderConfirmationRequest request = createMockOrderConfirmationRequest("CN004", 1L);
        request.setDelasRetryCount(RETRY_LIMIT); // Exceed retry limit
        List<OrderConfirmationRequest> requestChunk = Arrays.asList(request);
        List<OrderConfirmationRequest> reqForCusMes = Arrays.asList();
        List<OrderConfirmationRequest> initialReqList = Arrays.asList(request);
        Map<String, PdfMap> pdfMap = new HashMap<>();
        Map<Long, Set<String>> failureMap = new HashMap<>();

        // When
        ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "fetchPdfStringFromDelas", requestChunk, reqForCusMes, pdfMap,2, initialReqList, failureMap);

        // Then
        verify(delasService, never()).getOrderConfirmationPdfDocument(any());
        assertTrue(request.getAfabStatus());
    }

    // Test isRetryUnderLimit - Under limit
    @Test
    void testIsRetryUnderLimit_UnderLimit() throws Exception {
        // Given
        OrderConfirmationRequest request = createMockOrderConfirmationRequest("CN005", 1L);
        request.setDelasRetryCount(1l);
        request.setCusmesRetryCount(1l);

        // When
        boolean result = (boolean) ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "isRetryUnderLimit", request,2);

        // Then
        assertTrue(result);
    }

    // Test isRetryUnderLimit - Over limit
    @Test
    void testIsRetryUnderLimit_OverLimit() throws Exception {
        // Given
        OrderConfirmationRequest request = createMockOrderConfirmationRequest("CN006", 1L);
        request.setDelasRetryCount(RETRY_LIMIT);
        request.setCusmesRetryCount(RETRY_LIMIT);

        // When
        boolean result = (boolean) ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "isRetryUnderLimit", request, 2);

        // Then
        assertFalse(result);
    }

    // Test isRetryUnderLimit - Null counts
    @Test
    void testIsRetryUnderLimit_NullCounts() throws Exception {
        // Given
        OrderConfirmationRequest request = createMockOrderConfirmationRequest("CN007", 1L);
        request.setDelasRetryCount(null);
        request.setCusmesRetryCount(null);

        // When
        boolean result = (boolean) ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "isRetryUnderLimit", request,2);

        // Then
        assertTrue(result);
    }

    // Test sendEmailNotificationRequestThroughCusmes - Successful response
//    @Test
//    void testSendEmailNotificationRequestThroughCusmes_Success() throws Exception {
//        // Given
//        Map<String, PdfMap> pdfMap = createMockPdfMap();
//        Map<Long, List<OrderConfirmationRequest>> brandReqMap = createMockBrandReqMap();
//
//        MessageResponseEnvelope cusmesResponse = createMockSuccessfulCusmesResponse();
//        List<Contact> contacts = createMockContacts();
//
//        try (MockedStatic<RequestPayloadUtils> mockedUtils = Mockito.mockStatic(RequestPayloadUtils.class)) {
//            mockedUtils.when(() -> RequestPayloadUtils.getRequestForCusmes(any()))
//                     .thenReturn(mock(MessageRequestEnvelope.class));
//
//            when(orderConfirmationService.getAllContactsFromBrand(1L)).thenReturn(contacts);
//            when(cusmesService.getCusmesResponse(any())).thenReturn(cusmesResponse);
//
//            // When
//            ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "sendEmailNotificationRequestThroughCusmes", pdfMap, brandReqMap);
//
//            // Then
//            verify(cusmesService).getCusmesResponse(any());
//        }
//    }
//
    // Test sendEmailNotificationRequestThroughCusmes - Error response
    @Test
    void testSendEmailNotificationRequestThroughCusmes_ErrorResponse() throws Exception {
        // Given
        Map<String, PdfMap> pdfMap = createMockPdfMap();
        Map<Long, List<OrderConfirmationRequest>> brandReqMap = createMockBrandReqMap();
        List<OrderConfirmationRequest> request = new ArrayList<>(
            Arrays.asList(createMockOrderConfirmationRequest("CN001", 1L))
        );

        MessageResponseEnvelope cusmesResponse = createMockErrorCusmesResponse();
        List<Contact> contacts = createMockContacts();
        Map<Long, Set<String>> failureMap = new HashMap<>();

        try (MockedStatic<RequestPayloadUtils> mockedUtils = Mockito.mockStatic(RequestPayloadUtils.class)) {
            mockedUtils.when(() -> RequestPayloadUtils.getRequestForCusmes(any()))
                     .thenReturn(mock(MessageRequestEnvelope.class));

            when(orderConfirmationService.getAllContactsFromBrand(1L)).thenReturn(contacts);
            when(cusmesService.getCusmesResponse(any())).thenReturn(cusmesResponse);
            when(orderConfirmationStatusRepository.findByConfirmationStatus(any()))
            .thenReturn(mockConfimationStatus());
            // When
            ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "sendEmailNotificationRequestThroughCusmes", pdfMap, request, 2, failureMap, BRAND_ID);

            // Then
            verify(cusmesService).getCusmesResponse(any());
            verify(orderConfirmationService, times(1)).saveOrderConfirmationRequest(any());
        }
    }

    // Test sendEmailNotificationRequestThroughCusmes - Exception
    @Test
    void testSendEmailNotificationRequestThroughCusmes_Exception() throws Exception {
        // Given
        Map<String, PdfMap> pdfMap = createMockPdfMap();
        Map<Long, List<OrderConfirmationRequest>> brandReqMap = createMockBrandReqMap();
        Map<Long, Set<String>> failureMap = new HashMap<>();
        List<OrderConfirmationRequest> request = new ArrayList<>(
            Arrays.asList(createMockOrderConfirmationRequest("CN001", 1L))
        );

        List<Contact> contacts = createMockContacts();
        RuntimeException testException = new RuntimeException("CusMes service error");

        try (MockedStatic<RequestPayloadUtils> mockedUtils = Mockito.mockStatic(RequestPayloadUtils.class)) {
            mockedUtils.when(() -> RequestPayloadUtils.getRequestForCusmes(any()))
                     .thenReturn(mock(MessageRequestEnvelope.class));

            when(orderConfirmationService.getAllContactsFromBrand(1L)).thenReturn(contacts);
            when(cusmesService.getCusmesResponse(any())).thenThrow(testException);
            when(orderConfirmationStatusRepository.findByConfirmationStatus(any()))
            .thenReturn(mockConfimationStatus());
            // When
            ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "sendEmailNotificationRequestThroughCusmes", pdfMap, request, 2,failureMap, BRAND_ID);

            // Then
            verify(cusmesService).getCusmesResponse(any());
            verify(orderConfirmationService, times(1)).saveOrderConfirmationRequest(any());
        }
    }

    // Test retryFailedAfabRequests - Empty list
    @Test
    void testRetryFailedAfabRequests_EmptyList() throws Exception {
        // Given
        List<OrderConfirmationRequest> emptyList = Collections.emptyList();
        Map<Long, Set<String>> failureMap = new HashMap<>();

        // When
        ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "retryFailedAfabRequests", emptyList,2, failureMap);

        // Then
        verify(orderService, never()).findByCommissionNumber(anyString());
    }

    // Test retryFailedAfabRequests - Under retry limit
    @Test
    void testRetryFailedAfabRequests_UnderRetryLimit() throws Exception {
        // Given
        OrderConfirmationRequest request = createMockOrderConfirmationRequest("CN008", 1L);
        request.setAfabRetryCount(1l); // Under limit
        List<OrderConfirmationRequest> afabFailedRequests = Arrays.asList(request);
        Map<Long, Set<String>> failureMap = new HashMap<>();

        Order mockOrder = createMockOrder("CN008");
        when(orderService.findByCommissionNumber("CN008")).thenReturn(Optional.of(mockOrder));
        when(orderService.save(any())).thenReturn(new Order());

        // When
        ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "retryFailedAfabRequests", afabFailedRequests,2, failureMap);

        // Then
        verify(orderService).findByCommissionNumber("CN008");
        verify(orderConfirmationService).setMetaData(mockOrder);
        verify(orderConfirmationService).triggerBdi(mockOrder);
        verify(orderConfirmationService).saveOrderConfirmationRequest(any());
        verify(orderService).save(any());
    }

    // Test retryFailedAfabRequests - Retry limit exceeded
    @Test
    void testRetryFailedAfabRequests_RetryLimitExceeded() throws Exception {
        // Given
        OrderConfirmationRequest request = createMockOrderConfirmationRequest("CN009", 1L);
        request.setAfabRetryCount(RETRY_LIMIT); // At limit
        List<OrderConfirmationRequest> afabFailedRequests = Arrays.asList(request);
        Map<Long, Set<String>> failureMap = new HashMap<>();


        // When
        ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "retryFailedAfabRequests", afabFailedRequests,2, failureMap);

        // Then
        verify(orderConfirmationService, never()).saveOrderConfirmationRequest(request);
        verify(orderService, never()).findByCommissionNumber(anyString());
    }

    // Test updateAfabRequestStatus - AFAB success
    @Test
    void testUpdateAfabRequestStatus_AfabSuccess() throws Exception {
        // Given
        Order order = createMockOrder("CN010");
        order.setTransmissionFailure(false);
        OrderConfirmationRequest request = createMockOrderConfirmationRequest("CN010", 1L);
        List<OrderConfirmationRequest> requestChunk = Arrays.asList(request);
        Map<Long, Set<String>> failureMap = new HashMap<>();

        when(orderService.save(order)).thenReturn(order);

        // When
        ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "updateAfabRequestStatus", order, requestChunk,2, failureMap);

        // Then
        assertTrue(request.getAfabStatus());
        verify(orderConfirmationService).saveOrderConfirmationRequest(request);
        verify(orderService).save(order);
    }

    // Test updateAfabRequestStatus - AFAB failure
    @Test
    void testUpdateAfabRequestStatus_AfabFailure() throws Exception {
        // Given
        Order order = createMockOrder("CN011");
        order.setTransmissionFailure(true);
        OrderConfirmationRequest request = createMockOrderConfirmationRequest("CN011", 1L);
        List<OrderConfirmationRequest> requestChunk = Arrays.asList(request);
        Map<Long, Set<String>> failureMap = new HashMap<>();

        when(orderService.save(order)).thenReturn(order);
        when(orderConfirmationStatusRepository.findByConfirmationStatus(any()))
        .thenReturn(mockConfimationStatus());
        // When
        ReflectionTestUtils.invokeMethod(orderConfirmationProcessHelper, "updateAfabRequestStatus", order, requestChunk,2, failureMap);

        // Then
        assertFalse(request.getAfabStatus());
        assertEquals(AFAB_FAILURE_MSG, request.getErrorAfab());
        verify(orderConfirmationService).saveOrderConfirmationRequest(request);
        verify(orderService).save(order);
    }

    // Helper methods to create mock objects
    private List<OrderConfirmationRequest> createMockOrderConfirmationRequests() {
        return Arrays.asList(
            createMockOrderConfirmationRequest("CN001", 1L),
            createMockOrderConfirmationRequest("CN002", 1L)
        );
    }

    private OrderConfirmationRequest createMockOrderConfirmationRequest(String commissionNumber, Long brandId) {
        OrderConfirmationRequest request = new OrderConfirmationRequest();
        request.setCommissionNumber(commissionNumber);
        request.setAfabStatus(true);
        request.setDelasStatus(true);
        request.setCusmesStatus(true);
        request.setDelasRetryCount(1l);
        request.setCusmesRetryCount(1l);
        request.setAfabRetryCount(1l);
        request.setIsActive(true);

        Brand brand = new Brand();
        brand.setId(brandId);
        brand.setName("Mercedes");
        request.setBrand(brand);

        Order order = createMockOrder(commissionNumber);
        order.setBrand(brand);
        request.setOrder(order);

        return request;
    }

    private Order createMockOrder(String commissionNumber) {
        Order order = new Order();
        order.setNumber(commissionNumber);
        order.setExternalOrderId("EXT-" + commissionNumber);
        order.setTransmissionFailure(false);

        Map<String, String> metadata = new HashMap<>();
        metadata.put(ORDER_CONFIRMATION_KEY, "true");
        order.setMetadata(metadata);

        OrderStatus status = new OrderStatus();
        status.setState(StatusState.FACTORY_ORDER_CONFIRMED);
        order.setStatus(status);

        return order;
    }

    private List<Contact> createMockContacts() {
        Contact contact = new Contact();
        contact.setEmail("test@mercedes.com");

        Brand brand = new Brand();
        brand.setId(1L);
        brand.setName("Mercedes");
        contact.setBrand(brand);

        return Arrays.asList(contact);
    }

    private Map<String, PdfMap> createMockPdfMap() {
        Map<String, PdfMap> pdfMap = new HashMap<>();
        pdfMap.put("CN001", PdfMap.builder()
                .pdfString("mock-pdf-content")
                .externalOrderId("EXT-CN001")
                .build());
        return pdfMap;
    }

    private Map<Long, List<OrderConfirmationRequest>> createMockBrandReqMap() {
        Map<Long, List<OrderConfirmationRequest>> brandReqMap = new HashMap<>();
        brandReqMap.put(1L, Arrays.asList(createMockOrderConfirmationRequest("CN001", 1L)));
        return brandReqMap;
    }

    private MessageResponseEnvelope createMockSuccessfulCusmesResponse() {
        MessageResponseEnvelope response = new MessageResponseEnvelope();

        SingleMessageResponseData responseData = new SingleMessageResponseData();
        ResponseStatusData status = new ResponseStatusData();
        status.setStatusState(PROCESSED);
        responseData.setStatus(status);

        response.setSingleMessageResponseDataList(Arrays.asList(responseData));
        return response;
    }

    private MessageResponseEnvelope createMockErrorCusmesResponse() {
        MessageResponseEnvelope response = new MessageResponseEnvelope();

        SingleMessageResponseData responseData = new SingleMessageResponseData();
        ResponseStatusData status = new ResponseStatusData();
        status.setStatusState("ERROR");

        ErrorObject errorObject = new ErrorObject();
        errorObject.setErrorDesc("CusMes Error");
        status.setErrorObject(errorObject);

        responseData.setStatus(status);
        response.setSingleMessageResponseDataList(Arrays.asList(responseData));
        return response;
    }
    
	private OrderConfirmationStatus mockConfimationStatus() {
		return OrderConfirmationStatus.builder()
				.id(2l)
				.confirmationStatus("Request sent")
				.build();
    }
}