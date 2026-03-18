package com.mercedesbenz.om.dc.service.impl;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.vandc.Afab;
import com.mercedesbenz.om.common.dto.vandc.InvoiceDto;
import com.mercedesbenz.om.common.dto.vandc.OrderConfigurations;
import com.mercedesbenz.om.common.dto.vandc.TransportCostData;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.Plant;
import com.mercedesbenz.om.common.entity.VanDCData;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.repository.VanDCDataRepository;
import com.mercedesbenz.om.common.service.DcReplicationObtainedOptions;
import com.mercedesbenz.om.common.service.DeliveryLocationService;
import com.mercedesbenz.om.common.service.FailedVandcReplicationService;
import com.mercedesbenz.om.common.service.OrderOptionsUpdateService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.PlantIdMappingService;
import com.mercedesbenz.om.common.service.VarService;
import com.mercedesbenz.om.dc.replication.VanBdiReplicationData;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

@ExtendWith(MockitoExtension.class)
class OrderReplicationServiceImplTest {

  @Mock
  private OrderService orderService;
  @Mock
  private DeliveryLocationService deliveryLocationService;
  @Mock
  private OrderOptionsUpdateService orderOptionsUpdater;
  @Mock
  private FailedVandcReplicationService failedVandcReplicationService;
  @Mock
  private VanDCDataRepository vanDCDataRepository;
  @Mock
  private PlantIdMappingService plantIdMappingService;
  @Mock
  private VarService varService;
  @InjectMocks
  private OrderReplicationServiceImpl service;


  @Test
  @Disabled("Removed as part of OR-6681")
  void should_storeFailedReplication_whenExceptionOccurs() {
    // given
    String commissionNumber = "123";
    VanDCDataDto input = getVanDCFor(Afab.builder()
                                         .commissionNumber(commissionNumber)
                                         .build());
    ArgumentCaptor<String> messageArgumentCaptor = ArgumentCaptor.forClass(String.class);
    Order order = getOrderFor(null, getBrandFor(1L, "Hymer"), null);
    when(orderService.getForCommissionNumberActive(commissionNumber)).thenReturn(Optional.of(order));
//    when(deliveryLocationService
//        .findLatestByTosKeyAndBrandAndBaumusterPrefix(any(), any(), anyLong()))
//        .thenThrow(new RuntimeException("Test exception"));
    try (MockedStatic<TransactionAspectSupport> mockAspect = Mockito.mockStatic(TransactionAspectSupport.class)) {
        TransactionStatus transactionStatus = mock(TransactionStatus.class);
        mockAspect.when(() -> TransactionAspectSupport.currentTransactionStatus())
                .thenReturn(transactionStatus);

        // When
        service.replicate(VanBdiReplicationData.of(input));
    }


    // then
    verify(orderService).getForCommissionNumberActive(commissionNumber);
    verify(failedVandcReplicationService).handleMessageProcessingError(any(), any(),
        messageArgumentCaptor.capture());
    String capturedMessage = messageArgumentCaptor.getValue();
    assertEquals("Test exception", capturedMessage);
  }

  @Test
  void should_replicate_firstScenario() {
    // given
    String commissionNumber = "1234";
    String tosKey = "tosKey";
    String plantID = "productionNumber";
    Afab afab = getAfabFor(commissionNumber, tosKey, plantID, "OK", "productionNumber");
    VanDCDataDto input = getVanDCFor(afab);
    long brandId = 666L;
    LocalDate deliveryDateQuota = LocalDate.now();
    Order order = getOrderFor("baumuster", getBrandFor(brandId, "BWFPS"), deliveryDateQuota);
    when(orderService.getForCommissionNumberActive(commissionNumber)).thenReturn(Optional.of(order));
    DeliveryLocation deliveryLocation = getDeliveryLocation();
    lenient().when(deliveryLocationService
                 .findLatestByTosKeyAndBrandAndBaumusterPrefix(any(), any(), anyLong()))
             .thenReturn(Optional.of(deliveryLocation));
    when(plantIdMappingService.findPlantFor(plantID)).thenReturn(Optional.of(getPlant()));
    lenient().when(orderService.calculateBodybuilderWorkCost(any(), any(), any()))
             .thenReturn(any());

    // when
    service.replicate(VanBdiReplicationData.of(input));

    // then
    verify(orderService).getForCommissionNumberActive(commissionNumber);

//    verify(deliveryLocationService)
//        .findLatestByTosKeyAndBrandAndBaumusterPrefix(tosKey, "baum", brandId);
//    verify(deliveryLocationService, never()).create(any());
    verify(orderOptionsUpdater).updateOptions(eq(order), any(DcReplicationObtainedOptions.class));
    verify(plantIdMappingService).findPlantFor(plantID);
    verify(orderService, times(1)).updatePriceDetails(any());
    verify(orderService, times(2)).setStatusAndSave(order);
    verify(failedVandcReplicationService, never()).handleMessageProcessingError(any(), any(),
        any());

    assertOrderUpdate(input, order, deliveryLocation, deliveryDateQuota);
    assertNull(order.getHinweis());
    assertEquals("DC", order.getLastModifiedBy());
    assertTrue(order.getCreatedInAfab());
  }

  @Test
  void should_replicate_secondScenario() {
    // given
    String commissionNumber = "1234";
    String tosKey = "tosKey";
    String plantID = "productionNumber";
    Afab afab = getAfabFor(commissionNumber, tosKey, plantID, "notOK", null);
    VanDCDataDto input = getVanDCFor(afab);
    long brandId = 666L;
    Order order = getOrderFor(null, getBrandFor(brandId, "BWFPS"), null);
    order.setAbhRelevant(false);
    when(orderService.getForCommissionNumberActive(commissionNumber)).thenReturn(Optional.of(order));
    DeliveryLocation deliveryLocation = getDeliveryLocation();
//    lenient().when(
//                 deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(any(), any(),
//                     anyLong()))
//             .thenReturn(Optional.empty());
    when(plantIdMappingService.findPlantFor(plantID)).thenReturn(Optional.of(getPlant()));
    //when(deliveryLocationService.create(any())).thenReturn(deliveryLocation);
    lenient().when(orderService.calculateBodybuilderWorkCost(any(), any(), any()))
             .thenReturn(any());

    // when
    service.replicate(VanBdiReplicationData.of(input));

    // then
    verify(orderService).getForCommissionNumberActive(commissionNumber);
//    verify(deliveryLocationService)
//        .findLatestByTosKeyAndBrandAndBaumusterPrefix(tosKey, "", brandId);
//    verify(deliveryLocationService).create(any());
    verify(orderOptionsUpdater).updateOptions(eq(order), any(DcReplicationObtainedOptions.class));
    verify(plantIdMappingService).findPlantFor(plantID);
    verify(orderService, never()).calculateBodybuilderWorkCost(any(), any(), any());
    verify(orderService, times(2)).setStatusAndSave(order);
    verify(failedVandcReplicationService, never()).handleMessageProcessingError(any(), any(),
        any());
    assertOrderUpdate(input, order, deliveryLocation, null);
    assertNull(order.getHinweis());
    assertEquals("DC", order.getLastModifiedBy());
    assertTrue(order.getCreatedInAfab());
  }

  @Test
  void triggerVanDCReplicationTest() {
    // given
    long brandId = 666L;
    String tosKey = "tosKey";
    String commissionNumberRangeFrom = "1200";
    String commissionNumberRangeTo = "1250";
    String commissionNumber = "1234";
    DeliveryLocation deliveryLocation = getDeliveryLocation();
    Order order = getOrderFor("", getBrandFor(brandId, "BWFPS"), LocalDate.now());
    VanDCData vanDCData = VanDCData.builder()
                                   .id(999L)
                                   .tosKey(tosKey)
                                   .plantID("pname")
                                   .invoice(InvoiceDto.builder()
                                                      .invoiceNo("888")
                                                      .build())
                                   .commissionNumber(commissionNumber)
                                   .build();
    vanDCData.setLastModifiedDate(ZonedDateTime.now());

    when(orderService.findByBrandIdAndInCommissionRange(brandId, 1200L, 1250L))
        .thenReturn(List.of(order));
    when(vanDCDataRepository.findByCommissionNumber(commissionNumber))
        .thenReturn(List.of(vanDCData));
    lenient().when(orderService.setStatusAndSave(any(Order.class)))
             .thenReturn(order);
//    lenient().when(
//                 deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(any(), any(),
//                     anyLong()))
//             .thenReturn(Optional.empty());
//    when(deliveryLocationService.create(any())).thenReturn(deliveryLocation);
    lenient().doNothing()
             .when(orderOptionsUpdater)
             .updateOptions(any(Order.class), any(DcReplicationObtainedOptions.class));

    // when
    service.triggerVanDCReplication(brandId, commissionNumberRangeFrom, commissionNumberRangeTo);

    // then
    verify(orderService)
        .findByBrandIdAndInCommissionRange(brandId, 1200L, 1250L);
    verify(vanDCDataRepository).findByCommissionNumber(commissionNumber);
//    verify(deliveryLocationService)
//        .findLatestByTosKeyAndBrandAndBaumusterPrefix(tosKey, "", brandId);
//    verify(deliveryLocationService).create(any());
    verify(orderService, times(2))
        .setStatusAndSave(any(Order.class));
    verify(failedVandcReplicationService, never()).handleMessageProcessingError(any(), any(),
        any());
  }

  private static Plant getPlant() {
    return Plant.builder()
                .name("pname")
                .build();
  }

  private static DeliveryLocation getDeliveryLocation() {
    return DeliveryLocation.builder()
                           .build();
  }

  private static VanDCDataDto getVanDCFor(Afab afab) {
    return VanDCDataDto.builder()
                       .orderConfigurations(getConfigurations())
                       .afab(afab)
                       .confirmedProductionDate("2024-04-12")
                       .build();
  }

  private static OrderConfigurations getConfigurations() {
    return OrderConfigurations.builder()
                              .orderConfigEquipments(List.of())
                              .build();
  }

  private static Afab getAfabFor(String commissionNumber, String toskey, String plantID,
      String dcbLeasingState, String productionNumber) {
    return Afab.builder()
               .commissionNumber(commissionNumber)
               .tosKey(toskey)
               .dcbLeasingState(dcbLeasingState)
               .vin("vin")
               .invoice(getInvoiceDto())
               .notAmendable("2024-04-13")
               .factoryDeliveryStartDate("2024-04-14")
               .totalDeliveredInProvisioningWorkingDay("2024-04-15")
               .latestCreationInvoiceDate("2024-04-16")
               .productionNumber(productionNumber)
               .plantID(plantID)
               .totalBodymountingWeight("345")
               .assignmentCountry("assignmentCountry")
               .consumingMarket("assignmentCountry")
               .orderValueExTax("223.00")
               .transpCostData551(getTranspCostData551())
               .deliveryPeriod("2024-04-17")
               .vehicleRegDocumentNo("vehicleRegDocumentNo")
               .vehicleRegDocumentSentDate("2024-04-18")
               .takeoverDate("2024-04-19")
               .requestedDeliveryDateFrom("2024-04-20")
               .requestedDeliveryDateTo("2024-04-21")
               .productionCompleteDate("2024-04-22")
               .deliveryPeriodVanbdi("2024-04-17")
               .factoryDeliveryStartDateVanbdi("2024-04-14")
               .takeoverDateVanbdi("2024-04-19")
               .productionCompleteDateVanbdi("2024-04-22")
               .build();
  }

  private static InvoiceDto getInvoiceDto() {
    return InvoiceDto.builder()
                     .customerLocation("location")
                     .build();
  }

  private static List<TransportCostData> getTranspCostData551() {
    return List.of(
        TransportCostDataFor("70", "2.00"),
        TransportCostDataFor("72", "3.00"),
        TransportCostDataFor("5747", "2.00")
    );
  }

  private static TransportCostData TransportCostDataFor(String number, String nettoCost) {
    return TransportCostData.builder()
                            .nettoCostType(number)
                            .nettoCost(nettoCost)
                            .build();
  }

  private static Brand getBrandFor(long brandId, String name) {
    return Brand.builder()
                .id(brandId)
                .name(name)
                .build();
  }

  private static Order getOrderFor(String baumuster, Brand brand, LocalDate deliveryDateQuota) {
    List<VehicleConfigurationEquipmentDto> equipments = List.of(
        VehicleConfigurationEquipmentDto.builder()
                                        .code("123")
                                        .codeType("0")
                                        .legacyCodeType("5")
                                        .priceInformation(PriceInformationDto.builder()
                                                                             .netPrice(0.0)
                                                                             .build())
                                        .build());
    VehicleConfiguration vehicleConfiguration = VehicleConfiguration.builder()
                                                                    .vehicleConfigurationEquipments(
                                                                        equipments)
                                                                    .build();
    return Order.builder()
                .id(1L)
                .baumuster(baumuster)
                .brand(brand)
                .deliveryDateQuota(deliveryDateQuota)
                .status(OrderStatus.builder()
                                   .state(StatusState.CREATED)
                                   .build())
                .requestedDeliveryDateFrom(LocalDate.of(2024, 4, 20))
                .requestedDeliveryDateTo(LocalDate.of(2024, 4, 21))
                .consumingMarket("080")
                .number("1234")
                .baseVehiclePrice(BigDecimal.valueOf(0.0))
                .discountBaseVehicle(0.0)
                .vehicleConfiguration(vehicleConfiguration)
                .abhRelevant(true)
                .discountEquipment(0d)
                .build();
  }

  private static void assertOrderUpdate(VanDCDataDto vanDCData, Order order,
      DeliveryLocation deliveryLocation, LocalDate expectedOldDeliveryDateQuota) {
    assertAll(
        () -> assertEquals(expectedOldDeliveryDateQuota, order.getOldDeliveryDateQuota()),
        () -> assertEquals(vanDCData.getTosKey(), order.getTosKey()),
        () -> assertEquals(vanDCData.getDcbLeasingState()
                                    .equals("OK")
                ? formatDate(LocalDate.now(), "dd.MM.yyyy")
                : null,
            order.getBankStatusFinal()),
        () -> assertEquals(vanDCData.getVin(), order.getVin()),
        () -> assertEquals(vanDCData.getConfirmedProductionDate(),
            formatDate(order.getCalculatedProductionDateTo())),
        () -> assertEquals(vanDCData.getNotAmendable(), formatDate(order.getChangeabilityDate())),
        () -> assertEquals(vanDCData.getProductionCompleteDate(),
            formatDate(order.getVehicleProductionEndDate())),
        () -> assertEquals(vanDCData.getFactoryDeliveryStartDate(),
            formatDate(order.getVehicleDispatchDate())),
        () -> assertEquals(
            StringUtils.isNotEmpty(vanDCData.getProductionNumber()) ? LocalDate.now() : null,
            order.getVehicleProductionStartDate()),
        () -> assertEquals(vanDCData.getPlantID(), order.getPlantId()),
        () -> assertEquals(vanDCData.getAssignmentCountry(), order.getConsumingMarket()),
        () -> assertEquals(vanDCData.getDeliveryPeriod(), formatDate(order.getDeliveryDateQuota())),
        () -> assertEquals(vanDCData.getVehicleRegDocumentNo(),
            order.getRegistrationCertificateNumber()),
        () -> assertEquals(vanDCData.getVehicleRegDocumentSentDate(),
            formatDate(order.getRegistrationCertificateDispatchDate())),
        () -> assertEquals(vanDCData.getTakeoverDate(), formatDate(order.getPdi())),
        () -> assertEquals(vanDCData.getRequestedDeliveryDateFrom(),
            formatDate(order.getRequestedDeliveryDateFrom())),
        () -> assertEquals(vanDCData.getRequestedDeliveryDateTo(),
            formatDate(order.getRequestedDeliveryDateTo())),
        () -> assertEquals("pname", order.getPlantName()),
        () -> assertEquals(345.0, order.getDeltaWeight()),
        () -> assertEquals(5.00, order.getTransportationCost()),
        () -> assertNotNull(order.getReplicationTimestamp())
    );
  }

  private static String formatDate(LocalDate now, String pattern) {
    return now.format(DateTimeFormatter.ofPattern(pattern));
  }

  private static String formatDate(LocalDate now) {
    return formatDate(now, "yyyy-MM-dd");
  }
}
