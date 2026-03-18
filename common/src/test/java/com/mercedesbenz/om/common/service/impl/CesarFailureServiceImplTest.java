package com.mercedesbenz.om.common.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.cesar.OrderResponse;
import com.mercedesbenz.om.common.entity.FailureCesarReplication;
import com.mercedesbenz.om.common.entity.FailureCesarResponse;
import com.mercedesbenz.om.common.repository.CesarReplicationFailureRepository;
import com.mercedesbenz.om.common.repository.CesarResponseFailureRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CesarFailureServiceImplTest {

  private static final String COMMISSION_NUMBER = "COM12345";
  private static final String CUSTOMER_ORDER_NUMBER = "CO67890";
  private static final String ERROR_MESSAGE = "Failed to process cesar message";

  @Mock
  private CesarResponseFailureRepository cesarResponseFailureRepository;

  @Mock
  private CesarReplicationFailureRepository cesarReplicationFailureRepository;

  @InjectMocks
  private CesarFailureServiceImpl cesarFailureService;

  @Test
  void should_handleCesarReplicationFailure_successfully() {
    // given
    OrderReplication orderReplication = createOrderReplication();
    FailureCesarReplication savedEntity = FailureCesarReplication.builder()
        .commissionNumber(COMMISSION_NUMBER)
        .customerOrderNumber(CUSTOMER_ORDER_NUMBER)
        .description(ERROR_MESSAGE)
        .cesarReplicationDto(orderReplication)
        .build();

    when(cesarReplicationFailureRepository.save(any(FailureCesarReplication.class)))
        .thenReturn(savedEntity);

    // when
    cesarFailureService.handleCesarReplicationFailure(orderReplication, ERROR_MESSAGE);

    // then
    verify(cesarReplicationFailureRepository, times(1)).save(any(FailureCesarReplication.class));
  }

  @Test
  void should_notSaveReplicationFailure_whenOrderReplicationIsNull() {
    // given
    OrderReplication orderReplication = null;

    // when
    cesarFailureService.handleCesarReplicationFailure(orderReplication, ERROR_MESSAGE);

    // then
    verify(cesarReplicationFailureRepository, never()).save(any(FailureCesarReplication.class));
  }

  @Test
  void should_notSaveReplicationFailure_whenOrderInfoIsNull() {
    // given
    OrderReplication orderReplication = OrderReplication.builder()
        .orderInfo(null)
        .build();

    // when
    cesarFailureService.handleCesarReplicationFailure(orderReplication, ERROR_MESSAGE);

    // then
    verify(cesarReplicationFailureRepository, never()).save(any(FailureCesarReplication.class));
  }

  @Test
  void should_handleCesarResponseFailure_successfully() {
    // given
    OrderResponse orderResponse = createOrderResponse();
    FailureCesarResponse savedEntity = FailureCesarResponse.builder()
        .commissionNumber(COMMISSION_NUMBER)
        .customerOrderNumber(CUSTOMER_ORDER_NUMBER)
        .description(ERROR_MESSAGE)
        .cesarResponseDto(orderResponse)
        .build();

    when(cesarResponseFailureRepository.save(any(FailureCesarResponse.class)))
        .thenReturn(savedEntity);

    // when
    cesarFailureService.handleCesarResponseFailure(orderResponse, ERROR_MESSAGE);

    // then
    verify(cesarResponseFailureRepository, times(1)).save(any(FailureCesarResponse.class));
  }

  @Test
  void should_notSaveResponseFailure_whenOrderResponseIsNull() {
    // given
    OrderResponse orderResponse = null;

    // when
    cesarFailureService.handleCesarResponseFailure(orderResponse, ERROR_MESSAGE);

    // then
    verify(cesarResponseFailureRepository, never()).save(any(FailureCesarResponse.class));
  }

  @Test
  void should_notSaveResponseFailure_whenOrderInfoIsNull() {
    // given
    OrderResponse orderResponse = OrderResponse.builder()
        .orderInfo(null)
        .build();

    // when
    cesarFailureService.handleCesarResponseFailure(orderResponse, ERROR_MESSAGE);

    // then
    verify(cesarResponseFailureRepository, never()).save(any(FailureCesarResponse.class));
  }

  @Test
  void should_handleCesarReplicationFailure_withDifferentErrorMessage() {
    // given
    OrderReplication orderReplication = createOrderReplication();
    String differentMessage = "Database connection timeout";

    when(cesarReplicationFailureRepository.save(any(FailureCesarReplication.class)))
        .thenReturn(FailureCesarReplication.builder().build());

    // when
    cesarFailureService.handleCesarReplicationFailure(orderReplication, differentMessage);

    // then
    verify(cesarReplicationFailureRepository, times(1)).save(any(FailureCesarReplication.class));
  }

  @Test
  void should_handleCesarResponseFailure_withDifferentErrorMessage() {
    // given
    OrderResponse orderResponse = createOrderResponse();
    String differentMessage = "Invalid response format";

    when(cesarResponseFailureRepository.save(any(FailureCesarResponse.class)))
        .thenReturn(FailureCesarResponse.builder().build());

    // when
    cesarFailureService.handleCesarResponseFailure(orderResponse, differentMessage);

    // then
    verify(cesarResponseFailureRepository, times(1)).save(any(FailureCesarResponse.class));
  }

  @Test
  void should_handleMultipleCesarReplicationFailures() {
    // given
    OrderReplication replication1 = createOrderReplication();
    OrderReplication replication2 = OrderReplication.builder()
        .orderInfo(com.mercedesbenz.om.common.dto.cesar.OrderInfo.builder()
            .commissionNumber("COM99999")
            .customerOrderNumber("CO11111")
            .build())
        .build();

    when(cesarReplicationFailureRepository.save(any(FailureCesarReplication.class)))
        .thenReturn(FailureCesarReplication.builder().build());

    // when
    cesarFailureService.handleCesarReplicationFailure(replication1, ERROR_MESSAGE);
    cesarFailureService.handleCesarReplicationFailure(replication2, ERROR_MESSAGE);

    // then
    verify(cesarReplicationFailureRepository, times(2)).save(any(FailureCesarReplication.class));
  }

  @Test
  void should_handleMultipleCesarResponseFailures() {
    // given
    OrderResponse response1 = createOrderResponse();
    OrderResponse response2 = OrderResponse.builder()
        .orderInfo(com.mercedesbenz.om.common.dto.OrderInfo.builder()
            .commissionNumber("COM88888")
            .customerOrderNumber("CO22222")
            .build())
        .build();

    when(cesarResponseFailureRepository.save(any(FailureCesarResponse.class)))
        .thenReturn(FailureCesarResponse.builder().build());

    // when
    cesarFailureService.handleCesarResponseFailure(response1, ERROR_MESSAGE);
    cesarFailureService.handleCesarResponseFailure(response2, ERROR_MESSAGE);

    // then
    verify(cesarResponseFailureRepository, times(2)).save(any(FailureCesarResponse.class));
  }

  private OrderReplication createOrderReplication() {
    com.mercedesbenz.om.common.dto.cesar.OrderInfo orderInfo = 
        com.mercedesbenz.om.common.dto.cesar.OrderInfo.builder()
        .commissionNumber(COMMISSION_NUMBER)
        .customerOrderNumber(CUSTOMER_ORDER_NUMBER)
        .build();

    return OrderReplication.builder()
        .orderInfo(orderInfo)
        .build();
  }

  private OrderResponse createOrderResponse() {
    com.mercedesbenz.om.common.dto.OrderInfo orderInfo = 
        com.mercedesbenz.om.common.dto.OrderInfo.builder()
        .commissionNumber(COMMISSION_NUMBER)
        .customerOrderNumber(CUSTOMER_ORDER_NUMBER)
        .build();

    return OrderResponse.builder()
        .orderInfo(orderInfo)
        .build();
  }
}
