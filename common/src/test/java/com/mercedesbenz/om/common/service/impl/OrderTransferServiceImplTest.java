package com.mercedesbenz.om.common.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.repository.AfabOrderQueueRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.OrderVanBdiAmendmentService;
import com.mercedesbenz.om.common.service.OrderVanBdiCreationService;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderTransferServiceImplTest {

  private static final ZonedDateTime DATE_TIME = ZonedDateTime
      .parse("2024-08-20T12:00:00.000000+00:00[Europe/Warsaw]");
  private static final LocalDate LOCAL_DATE = LocalDate.of(2024, 9, 19);

  @Mock
  private OrderVanBdiAmendmentService orderVanBdiAmendmentService;
  @Mock
  private OrderVanBdiCreationService orderVanBdiCreationService;
  @Mock
  private AfabOrderQueueRepository afabOrderQueueRepository;
  @Mock
  private BrandService brandService;
  @InjectMocks
  private OrderTransferServiceImpl orderTransferService;
  @Captor
  private ArgumentCaptor<AfabOrderQueue> afabOrderQueueArgumentCaptor;

  private static Order getOrderWith(Brand brand) {
    Order order = Order.builder()
                       .id(1L)
                       .brand(brand)
                       .requestedDeliveryDateTo(LOCAL_DATE)
                       .number("1234567890")
                       .tosKey("tosKey")
                       .consumingMarket("200")
                       .deltaWeight(2.00)
                       .baumuster("baumuster")
                       .vehicleConfiguration(getVehicleConfiguration())
                       .build();
    order.setCreatedDate(DATE_TIME);
    return order;
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    return VehicleConfiguration.builder()
                               .vehicleConfigurationEquipments(getVehicleConfigurationEquipments())
                               .build();
  }

  private static List<VehicleConfigurationEquipmentDto> getVehicleConfigurationEquipments() {
    return List.of(getConfigurationEquipmentDto("1234", "2"),
        getConfigurationEquipmentDto("111", "5"),
        getConfigurationEquipmentDto("999", "5"),
        getConfigurationEquipmentDto("345", "5"));
  }

  private static VehicleConfigurationEquipmentDto getConfigurationEquipmentDto(String code,
      String codeType) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .code(code)
                                           .codeType(codeType)
                                           .build();
  }

  private static Brand getBrandWith(String brandName) {
    return getBrandWith(brandName, Boolean.FALSE, Boolean.FALSE);
  }

  private static Brand getBrandWith(String brandName, Boolean prebooking,
      Boolean enhancedPrebooking) {
    return Brand.builder()
                .name(brandName)
                .customerNumber("customerNumber")
                .prebooking(prebooking)
                .enhancedPrebooking(enhancedPrebooking)
                .afabAreaCode(200)
                .build();
  }

  @ParameterizedTest
  @MethodSource("provideBrandsAndExpectedQueueTypes")
  void should_transferOrderThroughRpa(Brand brand, QueueType queueType) {
    // given
    Order order = getOrderWith(brand);

    //when
    orderTransferService.transfer(order);

    //then
    verify(afabOrderQueueRepository).save(afabOrderQueueArgumentCaptor.capture());
    AfabOrderQueue orderQueueArgumentCaptorValue = afabOrderQueueArgumentCaptor.getValue();
    assertEquals(order.getId(), orderQueueArgumentCaptorValue.getOrderId());
    assertEquals(1, orderQueueArgumentCaptorValue.getPriority());
    assertEquals(queueType, orderQueueArgumentCaptorValue.getType());
    assertNull(orderQueueArgumentCaptorValue.getExecutionDelayInMinutes());
  }

  @ParameterizedTest
  @ValueSource(strings = {"Eura Mobil", "Kabe"})
  void should_transferOrderThroughVanBdiCreation(String brandName) {
    // given
    Order order = getOrderWith(getBrandWith(brandName));
    when(brandService.isVanBdiTransferBrand(order)).thenReturn(Boolean.TRUE);
    // when
    orderTransferService.transfer(order);
    // then
    verify(orderVanBdiCreationService).create(order);
  }

  @ParameterizedTest
  @ValueSource(strings = {"Eura Mobil", "Kabe"})
  void should_transferOrderThroughVanBdiAmendment(String brandName) {
    // given
    Order order = getOrderWith(getBrandWith(brandName, true, false));
    when(brandService.isVanBdiTransferBrand(order)).thenReturn(Boolean.TRUE);
    // when
    orderTransferService.transfer(order);
    // then
    verify(orderVanBdiAmendmentService).amend(order);
  }

  private static Stream<Arguments> provideBrandsAndExpectedQueueTypes() {
    return Stream.of(
        Arguments.of(getBrandWith("nonVandBdi", true, false), QueueType.AMENDMENT),
        Arguments.of(getBrandWith("nonVandBdi", false, true), QueueType.ENHANCED_AMENDMENT),
        Arguments.of(getBrandWith("nonVandBdi", false, false), QueueType.CREATION));
  }
}
