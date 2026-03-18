package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.BULK_ORDER_REQUEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.ordertransmission.OrderTransmission;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.exception.CesarMandatoryFieldException;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import com.mercedesbenz.om.common.service.OrderStatusService;
import com.mercedesbenz.om.common.service.OrderTransferService;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AutomatedOrderTransmissionServiceTest {

  private static final Long BRAND_ID = 1L;

  @Mock private OrderTransferService orderTransferService;
  @Mock private OrderStatusService orderStatusService;
  @Mock private BrandOrderInfoService brandOrderInfoService;
  @Mock private SessionFactory sessionFactory;
  @Mock private StatelessSession statelessSession;
  @Mock private Transaction transaction;
  @Mock private AuthorityHelper authorityHelper;

  @InjectMocks
  private AutomatedOrderTransmissionServiceImpl service;

  @BeforeEach
  void setUp() {
    lenient().when(sessionFactory.openStatelessSession()).thenReturn(statelessSession);
    lenient().when(statelessSession.beginTransaction()).thenReturn(transaction);
    lenient().when(authorityHelper.extractUser()).thenReturn("test-user");
    lenient().when(orderStatusService.determineStatus(any()))
        .thenReturn(OrderStatus.builder().state(StatusState.CREATED).build());
  }

  @Test
  void filterAFABOrdersForAutomatedTransmission_shouldKeepOnlyEligibleOrders() {
    var eligible          = order(101L, "A",  null,        false, StatusState.NEW_ORDER_REQUEST_RECEIVED);
    var nullOrder         = (Order) null;
    var alreadySent       = order(102L, "B",  Instant.now(), false, StatusState.NEW_ORDER_REQUEST_RECEIVED);
    var abhRelevantTrue   = order(103L, "C",  null,        true,  StatusState.NEW_ORDER_REQUEST_RECEIVED);
    var blankNumber       = order(104L, "  ", null,        false, StatusState.NEW_ORDER_REQUEST_RECEIVED);
    var wrongState        = order(105L, "D",  null,        false, StatusState.TRANSMISSION_FAILED);

    // List.of() does not allow null — use Arrays.asList() instead
    var result = service.filterAFABOrdersForAutomatedTransmission(
        Arrays.asList(nullOrder, eligible, alreadySent, abhRelevantTrue, blankNumber, wrongState));

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(101L, result.get(0).getId());
  }

  @Test
  void filterAFABOrdersForAutomatedTransmission_whenAbhRelevantIsNull_shouldBeEligible() {
    var eligible = order(1L, "A", null, null, StatusState.NEW_ORDER_REQUEST_RECEIVED);
    var result = service.filterAFABOrdersForAutomatedTransmission(List.of(eligible));
    assertEquals(1, result.size());
  }

  @Test
  void transmitOrders_whenTransmissionNull_shouldDoNothing() {
    when(brandOrderInfoService.getOrderTransmissionSettings(BRAND_ID)).thenReturn(null);

    service.transmitOrders(BRAND_ID, List.of(order(1L, "A", null, false, StatusState.NEW_ORDER_REQUEST_RECEIVED)));

    verify(orderTransferService, never()).transfer(any());
    verify(orderStatusService,   never()).determineStatus(any());
  }

  @Test
  void transmitOrders_whenAutomatedTransmissionFalse_shouldDoNothing() {
    when(brandOrderInfoService.getOrderTransmissionSettings(BRAND_ID))
        .thenReturn(BrandAdditionalOrderInfo.builder()
            .orderTransmission(OrderTransmission.builder().automatedTransmission(false).build())
            .build());

    service.transmitOrders(BRAND_ID, List.of(order(1L, "A", null, false, StatusState.NEW_ORDER_REQUEST_RECEIVED)));

    verify(orderTransferService, never()).transfer(any());
    verify(orderStatusService,   never()).determineStatus(any());
  }

  @Test
  void transmitOrders_whenEnabled_shouldTransferEligibleOrdersAndUpdateStatus() {
    when(brandOrderInfoService.getOrderTransmissionSettings(BRAND_ID)).thenReturn(enabledSettings());

    var eligible1   = order(1L, "A", null,        false, StatusState.NEW_ORDER_REQUEST_RECEIVED);
    var eligible2   = order(2L, "B", null,        null,  StatusState.NEW_ORDER_REQUEST_RECEIVED);
    var notEligible = order(3L, "C", Instant.now(), false, StatusState.NEW_ORDER_REQUEST_RECEIVED);

    service.transmitOrders(BRAND_ID, List.of(eligible1, eligible2, notEligible));

    verify(orderTransferService, times(2)).transfer(any(Order.class));
    verify(orderStatusService,   times(2)).determineStatus(any(Order.class));
  }

  @Test
  void transmitOrders_whenTransferThrows_shouldCatchExceptionAndContinueWithRemainingOrders() {
    when(brandOrderInfoService.getOrderTransmissionSettings(BRAND_ID)).thenReturn(enabledSettings());

    var eligible1 = order(1L, "A", null, false, StatusState.NEW_ORDER_REQUEST_RECEIVED);
    var eligible2 = order(2L, "B", null, false, StatusState.NEW_ORDER_REQUEST_RECEIVED);

    doThrow(new RuntimeException("transfer failed")).when(orderTransferService).transfer(eligible1);

    service.transmitOrders(BRAND_ID, List.of(eligible1, eligible2));

    verify(orderTransferService, times(2)).transfer(any(Order.class));
    verify(orderStatusService,   times(1)).determineStatus(eligible2);
  }

  @Test
  void transmitOrdersUsingStatelessSession_whenDisabled_shouldDoNothing() {
    when(brandOrderInfoService.getOrderTransmissionSettings(BRAND_ID))
        .thenReturn(BrandAdditionalOrderInfo.builder()
            .orderTransmission(OrderTransmission.builder().automatedTransmission(false).build())
            .build());

    service.transmitOrdersUsingStatelessSession(BRAND_ID,
        List.of(order(1L, "A", null, false, StatusState.NEW_ORDER_REQUEST_RECEIVED)), false);

    verify(orderTransferService, never()).transfer(any());
  }

  @Test
  void transmitOrdersUsingStatelessSession_whenNotBulk_shouldUseExtractedUserAndCommit() {
    when(brandOrderInfoService.getOrderTransmissionSettings(BRAND_ID)).thenReturn(enabledSettings());

    var eligible = order(1L, "A", null, false, StatusState.NEW_ORDER_REQUEST_RECEIVED);

    service.transmitOrdersUsingStatelessSession(BRAND_ID, List.of(eligible), false);

    verify(orderTransferService).transfer(eligible);
    verify(orderStatusService).determineStatus(eligible);
    verify(sessionFactory).openStatelessSession();
    verify(statelessSession).beginTransaction();
    verify(statelessSession).update(eligible);
    verify(transaction).commit();
    verify(statelessSession).close();
    assertEquals("test-user", eligible.getLastModifiedBy());
    assertNotNull(eligible.getLastModifiedDate());
  }

  @Test
  void transmitOrdersUsingStatelessSession_whenBulk_shouldSetLastModifiedByToBulkConstant() {
    when(brandOrderInfoService.getOrderTransmissionSettings(BRAND_ID)).thenReturn(enabledSettings());

    var eligible = order(1L, "A", null, false, StatusState.NEW_ORDER_REQUEST_RECEIVED);

    service.transmitOrdersUsingStatelessSession(BRAND_ID, List.of(eligible), true);

    assertEquals(BULK_ORDER_REQUEST, eligible.getLastModifiedBy());
    verify(statelessSession).update(eligible);
  }


  @Test
  void transmitOrdersToCesarViaDeliveryPlan_whenDisabled_shouldDoNothing() {
    var features = BrandAdditionalOrderInfo.builder()
        .orderTransmission(OrderTransmission.builder().automatedTransmission(false).build())
        .build();

    service.transmitOrdersToCesarViaDeliveryPlan(features,
        List.of(order(1L, "A", null, false, StatusState.NEW_ORDER_REQUEST_RECEIVED)),
        CustomerInfo.builder().build());

    verify(orderTransferService, never()).transferWithCesar(any(), any(), any());
  }

  @Test
  void transmitOrdersToCesarViaDeliveryPlan_whenEnabled_shouldTransferAndUpdateViaStatelessSession() {
    var features     = enabledSettings();
    var customerInfo = CustomerInfo.builder().build();
    var eligible     = order(1L, "A", null, false, StatusState.NEW_ORDER_REQUEST_RECEIVED);
    service.transmitOrdersToCesarViaDeliveryPlan(features, List.of(eligible), customerInfo);
    verify(orderTransferService).transferWithCesar(eligible, features, customerInfo);
    verify(orderStatusService).determineStatus(eligible);
    verify(statelessSession).update(eligible);
    verify(transaction).commit();
    verify(statelessSession).close();
  }

  @Test
  void transmitOrdersToCesar_whenDisabled_shouldDoNothing() {
    var features = BrandAdditionalOrderInfo.builder()
        .orderTransmission(OrderTransmission.builder().automatedTransmission(false).build())
        .build();

    service.transmitOrdersToCesar(features,
        List.of(order(1L, "A", null, false, StatusState.NEW_ORDER_REQUEST_RECEIVED)),
        CustomerInfo.builder().build());

    verify(orderTransferService, never()).transferWithCesar(any(), any(), any());
  }

  @Test
  void transmitOrdersToCesar_whenMandatoryFieldsMissing_shouldThrowCesarMandatoryFieldException() {
    var features     = enabledSettings();
    var customerInfo = CustomerInfo.builder().build();
    var eligible     = order(1L, "A", null, false, StatusState.NEW_ORDER_REQUEST_RECEIVED);

    assertThrows(CesarMandatoryFieldException.class,
        () -> service.transmitOrdersToCesar(features, List.of(eligible), customerInfo));

    verify(orderTransferService, never()).transferWithCesar(any(), any(), any());
    verify(orderStatusService,   never()).determineStatus(any());
  }

  private static BrandAdditionalOrderInfo enabledSettings() {
    return BrandAdditionalOrderInfo.builder()
        .orderTransmission(OrderTransmission.builder().automatedTransmission(true).build())
        .build();
  }

  private static Order order(Long id, String number, Instant transferRequestTs,
      Boolean abhRelevant, StatusState state) {
    return Order.builder()
        .id(id)
        .number(number)
        .transferRequestTimestamp(transferRequestTs)
        .abhRelevant(abhRelevant)
        .status(OrderStatus.builder().state(state).build())
        .build();
  }
}
