package com.mercedesbenz.om.dc.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.vandc.Afab;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.mapper.VanDCDataMapper;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.FailedVandcReplicationService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.OrderTransferService;
import com.mercedesbenz.om.common.service.VanDCDataService;
import com.mercedesbenz.om.dc.replication.VanBdiReplicationData;
import com.mercedesbenz.om.dc.service.OrderReplicationService;

import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class VanBDIServiceImplTest {

  @Mock
  private OrderService orderService;
  @Mock
  private OrderReplicationService replicationService;
  @Mock
  private VanDCDataService vanDCDataService;
  @Mock
  private BrandService brandService;
  @Mock
  private FailedVandcReplicationService failedVandcReplicationService;
  @Mock
  private OrderTransferService orderTransferService;
  @InjectMocks
  private VanBDIServiceImpl bdiService;

  @ParameterizedTest
  @EnumSource(value = StatusState.class, names = {"WORKBOX", "FACTORY_ORDER_NOT_CONFIRMED"})
  void should_notProcessReplication_whenMessageIndicatesNonProductiveState(
      StatusState statusState) {
    // given
    ArgumentCaptor<VanBdiReplicationData> replicationDataCaptor = ArgumentCaptor
        .forClass(VanBdiReplicationData.class);
    VanDCDataDto vanDCDataDto = getVanDCDataFor(getAfabFor("Kabe"));
    Brand brand = getBrandFor("Kabe");
    when(brandService.isCustomerNumberInVanBdiTransferPath(anyString())).thenReturn(true);
 
    Order order = getOrderFor(brand, OrderStatus.builder()
                                                .state(statusState)
                                                .build());
    order.setVersionMismatchProcessed(true);
    when(orderService.getForCommissionNumberActive(anyString())).thenReturn(Optional.of(order));
    when(vanDCDataService.saveRelevantVanBDIReplicationData(vanDCDataDto,order))
    .thenReturn(Optional.of(vanDCDataDto));
    // when
    bdiService.processReplication(vanDCDataDto, true);

    // then
    verify(brandService).isCustomerNumberInVanBdiTransferPath("Kabe");
    verify(replicationService, never()).replicate(any());
    verify(orderService).setStatusAndSave(order);
  }
  
  

  @ParameterizedTest
  @ValueSource(strings = {"Kabe", "Eura Mobil", "Hymer"})
  void should_processReplication(String eligibleBrandNames) {
    // given
    ArgumentCaptor<VanBdiReplicationData> replicationDataCaptor = ArgumentCaptor
        .forClass(VanBdiReplicationData.class);
    VanDCDataDto vanDCDataDto = getVanDCDataFor(getAfabFor(eligibleBrandNames));
    Brand brand = getBrandFor(eligibleBrandNames);
    when(brandService.isCustomerNumberInVanBdiTransferPath(anyString())).thenReturn(true);
   
    Order order = getOrderFor(brand, OrderStatus.builder()
                                                .state(StatusState.FACTORY_ORDER_CONFIRMED)
                                                .build());
    order.setVersionMismatchProcessed(true);
    when(vanDCDataService.saveRelevantVanBDIReplicationData(vanDCDataDto,order))
    .thenReturn(Optional.of(vanDCDataDto));
    when(replicationService.replicate(any())).thenReturn(Optional.of(order));
    when(orderService.getForCommissionNumberActive(anyString())).thenReturn(Optional.of(order));

    // when
    bdiService.processReplication(vanDCDataDto, true);

    // then
    verify(brandService).isCustomerNumberInVanBdiTransferPath(eligibleBrandNames);
    verify(orderService, times(1)).setStatusAndSave(order);
    verify(replicationService).replicate(replicationDataCaptor.capture());
    assertEquals(vanDCDataDto, replicationDataCaptor.getValue()
                                                    .getVanDCDataDto());
  }


  @ParameterizedTest
  @ValueSource(strings = {"Kabe", "Eura Mobil", "Hymer"})
  void should_processReplicationAndRetryAmendment(String eligibleBrandNames) {
    // given
    ArgumentCaptor<VanBdiReplicationData> replicationDataCaptor = ArgumentCaptor
        .forClass(VanBdiReplicationData.class);
    VanDCDataDto vanDCDataDto = getVanDCDataFor(getAfabFor(eligibleBrandNames));
    Brand brand = getBrandFor(eligibleBrandNames);
    when(brandService.isCustomerNumberInVanBdiTransferPath(anyString())).thenReturn(true);
    
    Order order = getOrderFor(brand, OrderStatus.builder()
                                                .state(StatusState.VERSION_MISMATCH)
                                                .build());
    when(vanDCDataService.saveRelevantVanBDIReplicationData(vanDCDataDto,order))
    .thenReturn(Optional.of(vanDCDataDto));
    order.setAmendmentTimestamp(Instant.now());
    when(orderService.getForCommissionNumberActive(anyString())).thenReturn(Optional.of(order));
    when(replicationService.replicate(any())).thenReturn(Optional.of(order));

    // when
    bdiService.processReplication(vanDCDataDto, true);

    // then
    verify(brandService).isCustomerNumberInVanBdiTransferPath(eligibleBrandNames);
    verify(orderService, times(2)).setStatusAndSave(order);
   
  }
  
  @Test
  void should_ignoreEventMessage_whenNotSentToAfab() {
      // given
      VanDCDataDto vanDCDataDto = getVanDCDataFor(getAfabFor("Kabe"));
      var vandcData=VanDCDataMapper.INSTANCE.toModel(vanDCDataDto);
      Brand brand = getBrandFor("Kabe");
      Order order = getOrderFor(brand, OrderStatus.builder()
                                                  .state(StatusState.FACTORY_ORDER_CONFIRMED)
                                                  .build());
      order.setOrderMatched(true);
      order.setCreatedInAfab(false);
      when(brandService.isCustomerNumberInVanBdiTransferPath(anyString())).thenReturn(true);
      when(vanDCDataService.saveRelevantVanBDIReplicationData(vanDCDataDto,order))
          .thenReturn(Optional.of(vanDCDataDto));
      when(orderService.getForCommissionNumberActive(anyString())).thenReturn(Optional.of(order));
    
      when(vanDCDataService.save(any())).thenReturn(vandcData);
      // when
      bdiService.processReplication(vanDCDataDto, true);

      // then
      
  }
  
  @Test
  void should_notProcessResponse_whenAmendmentDeclined() {
	  // given
      VanDCDataDto vanDCDataDto = getVanDCDataFor(getAfabFor("Kabe"));
      Brand brand = getBrandFor("Kabe");
      Order order = getOrderFor(brand, OrderStatus.builder()
                                                  .state(StatusState.AMENDMENT_DECLINED)
                                                  .build());
    order.setAmendmentTimestamp(Instant.now());
    when(brandService.isCustomerNumberInVanBdiTransferPath(anyString())).thenReturn(true);
      when(vanDCDataService.saveRelevantVanBDIReplicationData(vanDCDataDto,order))
          .thenReturn(Optional.of(vanDCDataDto));
      when(orderService.getForCommissionNumberActive(anyString())).thenReturn(Optional.of(order));
      // when
      bdiService.processReplication(vanDCDataDto, true);

      //then
      verify(replicationService, never()).replicate(any());
   
  }
  @Test
  void should_ignoreReplyMessage_whenNotSentToAfab() {
      // given
      VanDCDataDto vanDCDataDto = getVanDCDataFor(getAfabFor("Kabe"));
      var vandcData=VanDCDataMapper.INSTANCE.toModel(vanDCDataDto);
      Brand brand = getBrandFor("Kabe");
      Order order =new Order();
      order.setBrand(brand);
      order.setOrderMatched(true);
      order.setCreatedInAfab(false);
      when(brandService.isCustomerNumberInVanBdiTransferPath(anyString())).thenReturn(true);
      when(vanDCDataService.saveRelevantVanBDIReplicationData(vanDCDataDto,order))
          .thenReturn(Optional.of(vanDCDataDto));
      when(orderService.getForCommissionNumberActive(anyString())).thenReturn(Optional.of(order));
    
      when(vanDCDataService.save(any())).thenReturn(vandcData);
      // when
      bdiService.processResponse(vanDCDataDto);

      //then
      verify(orderService).getForCommissionNumberActive(anyString());
   
  }
  
  @Test
  void should_notProcessResponse_whenVersionNumberNotInOrder() {
      // given
      VanDCDataDto vanDCDataDto = getVanDCDataFor(getAfabFor("Kabe"));
      Brand brand = getBrandFor("Kabe");
      Order order =new Order();
      order.setBrand(brand);
      order.setVersionNumber("10");
      vanDCDataDto.getAfab().setVersionNumber("1");
      when(brandService.isCustomerNumberInVanBdiTransferPath(anyString())).thenReturn(true);
      when(vanDCDataService.saveRelevantVanBDIReplicationData(vanDCDataDto,order))
          .thenReturn(Optional.of(vanDCDataDto));
      when(orderService.getForCommissionNumberActive(anyString())).thenReturn(Optional.of(order));

      // when
      bdiService.processResponse(vanDCDataDto);

    //then
      verify(orderService).getForCommissionNumberActive(anyString());
  }
  
  @Test
  void should_ignoreResponse_whenNotForVanBdiProcessing() {
      // given
      VanDCDataDto responseData = getVanDCDataFor(getAfabFor("InvalidBrand"));
      var order=Order.builder().id(1l).build();
      when(brandService.isCustomerNumberInVanBdiTransferPath(anyString())).thenReturn(false);
      when(vanDCDataService.saveRelevantVanBDIResponseData(responseData, order))
          .thenReturn(Optional.of(responseData));

      // when
      bdiService.processResponse(responseData);

      // then
      verify(brandService).isCustomerNumberInVanBdiTransferPath(anyString());
      verify(orderService, never()).getForCommissionNumberActive(anyString());
  }
  
  
  @Test
  void should_notProcessReplication_whenVersionNumberNotInOrder() {
      // given
      VanDCDataDto vanDCDataDto = getVanDCDataFor(getAfabFor("Kabe"));
      Brand brand = getBrandFor("Kabe");
      Order order = Order.builder()
              .brand(brand)
              .status(OrderStatus.builder()
                                 .state(StatusState.VERSION_MISMATCH)
                                 .build())
              .replicationTimestamp(null)
              .build();
      order.setVersionNumber("2");
      vanDCDataDto.getAfab().setVersionNumber("1");
      when(brandService.isCustomerNumberInVanBdiTransferPath(anyString())).thenReturn(true);
      when(vanDCDataService.saveRelevantVanBDIReplicationData(vanDCDataDto,order))
          .thenReturn(Optional.of(vanDCDataDto));
      when(orderService.getForCommissionNumberActive(anyString())).thenReturn(Optional.of(order));

      // when
      bdiService.processReplication(vanDCDataDto, true);

      // then
      verify(replicationService, never()).replicate(any());
  }
  
  @Test
  void should_handleResponseUpdateError() {
    // given
    String brandName = "Kabe";
    VanDCDataDto vanDCDataDto = getVanDCDataFor(getAfabFor(brandName));
    Brand brand = getBrandFor(brandName);
    when(brandService.isCustomerNumberInVanBdiTransferPath(anyString())).thenReturn(true);
  
    Order order = Order.builder()
                       .brand(brand)
                       .status(OrderStatus.builder()
                                          .build())
                       .versionMismatchProcessed(true)
                       .replicationTimestamp(null)
                       .build();
    when(vanDCDataService.saveRelevantVanBDIResponseData(vanDCDataDto,order))
    .thenReturn(Optional.of(vanDCDataDto));
    when(orderService.getForCommissionNumberActive(anyString())).thenReturn(Optional.of(order));
    when(orderService.setStatusAndSave(any(Order.class))).thenThrow(RuntimeException.class);

    try (MockedStatic<TransactionAspectSupport> mockAspect = Mockito.mockStatic(TransactionAspectSupport.class)) {
        TransactionStatus transactionStatus = mock(TransactionStatus.class);
        mockAspect.when(() -> TransactionAspectSupport.currentTransactionStatus())
                .thenReturn(transactionStatus);

        // When
        bdiService.processResponse(vanDCDataDto);
    }

    // then
    verify(brandService).isCustomerNumberInVanBdiTransferPath(brandName);
    verify(vanDCDataService).saveRelevantVanBDIResponseData(vanDCDataDto,order);
    verify(orderService).setStatusAndSave(any(Order.class));
    verify(failedVandcReplicationService).handleMessageProcessingError(any(), any(), any());
  }


  @ParameterizedTest
  @ValueSource(strings = {"Kabe", "Eura Mobil", "Hymer"})
  void should_processResponse(String eligibleBrandNames) {
    // given
    VanDCDataDto vanDCDataDto = getVanDCDataFor(getAfabFor(eligibleBrandNames));
    Brand brand = getBrandFor(eligibleBrandNames);
    when(brandService.isCustomerNumberInVanBdiTransferPath(anyString())).thenReturn(true);
   
    Order order = Order.builder()
                       .brand(brand)
                       .status(OrderStatus.builder()
                                          .build())
                       .replicationTimestamp(null)
                       .versionMismatchProcessed(true)
                       .build();
    when(vanDCDataService.saveRelevantVanBDIResponseData(vanDCDataDto,order))
    .thenReturn(Optional.of(vanDCDataDto));
    when(orderService.getForCommissionNumberActive(anyString())).thenReturn(Optional.of(order));

    // when
    bdiService.processResponse(vanDCDataDto);

    // then
    verify(brandService).isCustomerNumberInVanBdiTransferPath(eligibleBrandNames);
    verify(orderService).getForCommissionNumberActive(anyString());
    verify(orderService).setStatusAndSave(any(Order.class));
  }


  @ParameterizedTest
  @ValueSource(strings = {"Kabe", "Eura Mobil", "Hymer"})
  void should_processResponseAndRetry(String eligibleBrandNames) {
    // given
    VanDCDataDto vanDCDataDto = getVanDCDataFor(getAfabFor(eligibleBrandNames));
    Brand brand = getBrandFor(eligibleBrandNames);
    when(brandService.isCustomerNumberInVanBdiTransferPath(anyString())).thenReturn(true);
   
    Order order = Order.builder()
                       .brand(brand)
                       .status(OrderStatus.builder()
                                          .state(StatusState.VERSION_MISMATCH)
                                          .build())
                       .versionMismatchProcessed(true)
                       .replicationTimestamp(null)
                       .build();
    when(vanDCDataService.saveRelevantVanBDIResponseData(vanDCDataDto,order))
    .thenReturn(Optional.of(vanDCDataDto));
    when(orderService.getForCommissionNumberActive(anyString())).thenReturn(Optional.of(order));

    // when
    bdiService.processResponse(vanDCDataDto);

    // then
    verify(brandService).isCustomerNumberInVanBdiTransferPath(eligibleBrandNames);
    verify(orderService).getForCommissionNumberActive(anyString());
    verify(orderService).setStatusAndSave(order);
    verify(orderTransferService).transfer(order);
  }

  private  VanDCDataDto getVanDCDataFor(Afab afabFor) {
    return VanDCDataDto.builder()
                       .afab(afabFor)
                       .build();
  }

  private  Brand getBrandFor(String eligibleBrandNames) {
    return Brand.builder()
                .name(eligibleBrandNames)
                .build();
  }

  private  Order getOrderFor(Brand brand, OrderStatus status) {
    return Order.builder()
                .brand(brand)
                .isOrderMatched(false)
                .createdInAfab(false)
                .status(status)
                .build();
  }

  private  Afab getAfabFor(String eligibleBrandNames) {
    return Afab.builder()
               .customerNumber(eligibleBrandNames)
               .orderingMarket("507")
               .commissionNumber("123")
               .returnCode("0000")
               .dispositiveEqualsProductive(true)
               .workbox("workbox")
               .build();
  }
}

