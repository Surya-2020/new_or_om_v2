package com.mercedesbenz.om.dc.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import com.mercedesbenz.om.common.dto.ConfigurationInfo;
import com.mercedesbenz.om.common.dto.Options;
import com.mercedesbenz.om.common.dto.PricingData;
import com.mercedesbenz.om.common.dto.cesar.OrderInfo;
import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.cesar.OrderResponse;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.CesarData;
import com.mercedesbenz.om.common.entity.CesarReplyData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.CesarFailureService;
import com.mercedesbenz.om.common.service.CesarMessageService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.dc.replication.CesarProcessHelper;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

@ExtendWith(MockitoExtension.class)
public class CesarServiceTest {

  @Mock
  private OrderService orderService;
  @Mock
  private CesarProcessHelper cesarProcessHelper;
  @Mock
  private CesarMessageService cesarMessageService;
  @Mock
  private CesarFailureService cesarFailureService;

  @InjectMocks
  private CesarServiceImpl cesarService;

  private static final String ID = "test";

  @Test
  public void should_processReplicationWithSuccess() {
    // given
    OrderReplication replicationData = mockCesarReplicationData();
    Order order = getOrder();
    when(orderService.findByOrderNumber(ID)).thenReturn(Optional.of(order));

    // when
    cesarService.processReplication(replicationData);

    // then
    verify(orderService).findByOrderNumber(ID);
    verify(cesarMessageService).save(any(CesarData.class));
    verify(cesarProcessHelper).updateOrderWithCesarReplicationData(order, replicationData);
  }

  @Test
  public void should_processReplication_whenOrderDoesNotExists() {
    // given
    OrderReplication replicationData = mockCesarReplicationData();
    Order order = getOrder();
    when(orderService.findByOrderNumber(ID)).thenReturn(Optional.empty());

    // when
    cesarService.processReplication(replicationData);

    // then
    verify(orderService).findByOrderNumber(ID);
    verify(cesarMessageService).save(any(CesarData.class));
    verify(cesarProcessHelper, never()).updateOrderWithCesarReplicationData(order, replicationData);
  }


  @Test
  public void should_handleErrorDuringReplication() {
    // given
    OrderReplication replicationData = mockCesarReplicationData();
    Order order = getOrder();
    when(orderService.findByOrderNumber(ID)).thenReturn(Optional.of(order));
    doThrow(new RuntimeException("error")).when(cesarProcessHelper)
                                          .updateOrderWithCesarReplicationData(order,
                                              replicationData);

    try (MockedStatic<TransactionAspectSupport> mockAspect = Mockito.mockStatic(TransactionAspectSupport.class)) {
        TransactionStatus transactionStatus = mock(TransactionStatus.class);
        mockAspect.when(() -> TransactionAspectSupport.currentTransactionStatus())
                .thenReturn(transactionStatus);

        // When
        cesarService.processReplication(replicationData);
    }

    // then
    verify(orderService).findByOrderNumber(ID);
    verify(cesarMessageService).save(any(CesarData.class));
    verify(cesarProcessHelper).updateOrderWithCesarReplicationData(order, replicationData);
    verify(cesarFailureService).handleCesarReplicationFailure(replicationData, "error");
  }

  @Test
  public void should_processResponseWithSuccess() {
    // given
    OrderResponse orderResponse = mockCesarResponse();
    Order order = getOrder();
    when(orderService.findByOrderNumber(ID)).thenReturn(Optional.of(order));

    // when
    cesarService.processResponse(orderResponse);

    // then
    verify(orderService).findByOrderNumber(ID);
    verify(cesarMessageService).save(any(CesarReplyData.class));
    verify(cesarProcessHelper).setCesarResponse(order, orderResponse);
  }

  @Test
  public void should_processResponse_whenOrderDoesNotExists() {
    // given
    OrderResponse orderResponse = mockCesarResponse();
    Order order = getOrder();
    when(orderService.findByOrderNumber(ID)).thenReturn(Optional.empty());

    // when
    cesarService.processResponse(orderResponse);

    // then
    verify(orderService).findByOrderNumber(ID);
    verify(cesarMessageService).save(any(CesarReplyData.class));
    verify(cesarProcessHelper, never()).setCesarResponse(order, orderResponse);
  }

  @Test
  public void should_handleErrorDuringResponse() {
    // given
    OrderResponse orderResponse = mockCesarResponse();
    Order order = getOrder();
    when(orderService.findByOrderNumber(ID)).thenReturn(Optional.of(order));
    doThrow(new RuntimeException("error")).when(cesarProcessHelper)
                                          .setCesarResponse(order, orderResponse);

    try (MockedStatic<TransactionAspectSupport> mockAspect = Mockito.mockStatic(TransactionAspectSupport.class)) {
        TransactionStatus transactionStatus = mock(TransactionStatus.class);
        mockAspect.when(() -> TransactionAspectSupport.currentTransactionStatus())
                .thenReturn(transactionStatus);

        // When
        cesarService.processResponse(orderResponse);
    }
    // then
    verify(orderService).findByOrderNumber(ID);
    verify(cesarMessageService).save(any(CesarReplyData.class));
    verify(cesarProcessHelper).setCesarResponse(order, orderResponse);
    verify(cesarFailureService).handleCesarResponseFailure(orderResponse, "error");
  }

  private static Order getOrder() {
    return Order.builder()
                .brand(Brand.builder()
                            .build())
                .build();
  }

  private OrderReplication mockCesarReplicationData() {
    OrderReplication replicationData = new OrderReplication();
    replicationData.setSystemID(ID);
    OrderInfo orderInfo = new OrderInfo();
    orderInfo.setBillToParty("123");
    orderInfo.setCustomerOrderNumber("test");
    orderInfo.setInvoiceNumber("345678");
    orderInfo.setInvoiceDate(LocalDate.now());
    ConfigurationInfo configurationInfo = new ConfigurationInfo();
    configurationInfo.setBaumuster("test");
    configurationInfo.setBaumusterPrice(50000.00);
    Options option = new Options();
    option.setOptionCode("123");
    option.setOptionDescription("option1");
    option.setOptionCodePrice(23.0);
    option.setOptionCodeType("0");
    option.setOptionSeries("SSL");
    Options option2 = new Options();
    option2.setOptionCode("111");
    option2.setOptionDescription("option2");
    option2.setOptionCodePrice(25.0);
    option2.setOptionCodeType("2");
    option2.setOptionSeries("SSL");
    java.util.List<Options> optionList = new ArrayList<>();
    optionList.add(option);
    optionList.add(option2);
    configurationInfo.setOptions(optionList);
    PricingData pricing = new PricingData();
    pricing.setListPriceVehicle(2000.0);
    pricing.setNetPrice(10000.0);
    replicationData.setConfigurationInfo(configurationInfo);
    replicationData.setPricingData(pricing);
    replicationData.setOrderInfo(orderInfo);
    return replicationData;
  }

  private OrderResponse mockCesarResponse() {
    OrderResponse orderResponseDto = new OrderResponse();
    orderResponseDto.setSystemID(ID);
    com.mercedesbenz.om.common.dto.OrderInfo orderInfo = new com.mercedesbenz.om.common.dto.OrderInfo();
    orderInfo.setBillToParty("123");
    orderInfo.setCustomerOrderNumber("test");
    orderInfo.setInvoiceNumber("345678");
    orderInfo.setInvoiceDate(LocalDate.now());
    orderResponseDto.setOrderInfo(orderInfo);
    return orderResponseDto;
  }

}
