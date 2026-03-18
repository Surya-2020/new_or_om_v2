package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.AMENDMENT_RETRY_LIMIT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.client.VanBdiClient;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.bdi.amendment.Afab;
import com.mercedesbenz.om.common.dto.bdi.amendment.OrderAmendmentRequest;
import com.mercedesbenz.om.common.dto.bdi.amendment.OrderConfigEquipment;
import com.mercedesbenz.om.common.dto.bdi.amendment.OrderConfigurations;
import com.mercedesbenz.om.common.dto.bdi.amendment.OrderContracts;
import com.mercedesbenz.om.common.dto.ordertransmission.*;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderVanBdiAmendmentServiceImplTest {

  private static final ZonedDateTime DATE_TIME = ZonedDateTime
      .parse("2024-08-20T00:00:00.000000+00:00[Europe/Warsaw]");
  private static final LocalDate LOCAL_DATE = LocalDate.of(2024, 9, 19);
  @Mock
  private VanBdiClient vanBdiClient;
  @Mock
  private BrandOrderInfoService brandOrderInfoService;
  @Mock
  private OrderAmendmentVersionService versionService;
  @InjectMocks
  private OrderVanBdiAmendmentServiceImpl service;

  @Captor
  private ArgumentCaptor<String> orderIdCaptor;
  @Captor
  private ArgumentCaptor<OrderAmendmentRequest> orderCreationRequestCaptor;

  @Test
  void should_notAmendOrderThroughVanBdi_whenOrderIsInWorkboxState() {
    // given
    Order order = getOrderWith(getBrandWith());
    order.setStatus(OrderStatus.builder()
                               .state(StatusState.WORKBOX)
                               .build());
    // when then
    assertThrows(UnsupportedOperationException.class, () -> service.amend(order));
    verify(versionService, never()).getVersionNumber(order);
    verify(vanBdiClient, never()).sendRequest(anyString(), any(OrderAmendmentRequest.class));
  }

  @Test
  void should_notAendOrderThroughVanBdi_whenOrderIsInNotRetryable() {
    // given
    Order order = getOrderWith(getBrandWith());
    order.setAfabProcessCount((long) (AMENDMENT_RETRY_LIMIT + 1));
    // when then
    assertThrows(UnsupportedOperationException.class, () -> service.amend(order));
    verify(versionService, never()).getVersionNumber(order);
    verify(vanBdiClient, never()).sendRequest(anyString(), any(OrderAmendmentRequest.class));
  }

  @Test
  void should_amendOrderThroughVanBdi() {
    // given
    Brand brand = getBrandWith();
    Order order = getOrderWith(brand);

    // when
    when(brandOrderInfoService.getOrderMatchingSettings(1L)).thenReturn(OrderMatching
        .builder()
        .orderShift(true)
        .deliveryDateAdjust("0")
        .build());
    when(brandOrderInfoService.getOrderTransmissionSettings(order.getBrand().getId())).thenReturn(getBrandOrderInfo());
    service.amend(order);

    // then
    verify(versionService).getVersionNumber(order);
    verify(vanBdiClient).sendRequest(orderIdCaptor.capture(), orderCreationRequestCaptor.capture());
    assertEquals("OR0000000001", orderIdCaptor.getValue());
    OrderAmendmentRequest requestCaptorValue = orderCreationRequestCaptor.getValue();
    Afab afab = requestCaptorValue.getAfab();
    assertEquals("1234567890", afab.getCommissionNumber());
    assertEquals("customerNumber", afab.getCustomerNumber());
    assertEquals("200", afab.getConsumingMarket());
    assertEquals("2", afab.getTotalBodymountingWeight());
    assertEquals("tosKey", afab.getTOSKey());
    assertEquals("2024-08-20", afab.getOrderCreationDate());
    assertEquals("2024-08-20", afab.getOrderIntakeDateProductive());
    assertEquals("stockCode", afab.getStockVehicleFlag());
    OrderConfigurations orderConfigurations = requestCaptorValue.getOrderConfigurations();
    assertEquals("OR0000000001", orderConfigurations.getOrderId());
    assertEquals("baumuster", orderConfigurations.getBaumuster());
    assertThat(orderConfigurations.getOrderConfigEquipments())
        .map(OrderConfigEquipment::getCode)
        .containsExactly("111", "1234", "999", "345");
    assertThat(orderConfigurations.getOrderConfigEquipments())
        .map(OrderConfigEquipment::getCodeType)
        .containsExactly("5", "2", "5", "5");
    OrderContracts orderContracts = requestCaptorValue.getOrderContracts();
    assertEquals("2024-09-19", orderContracts.getRequestedProductionDateFrom());
  }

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
                       .status(OrderStatus.builder()
                                          .build())
                       .requestedDeliveryDateFrom(LOCAL_DATE)
                       .build();
    order.setCreatedDate(DATE_TIME);
    return order;
  }

  private static Brand getBrandWith() {
    return Brand.builder()
                .id(1L)
                .name("Hymer")
                .customerNumber("customerNumber")
                .prebooking(Boolean.FALSE)
                .enhancedPrebooking(Boolean.FALSE)
                .afabAreaCode(200)
                .build();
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
  private static BrandAdditionalOrderInfo getBrandOrderInfo() {
    return BrandAdditionalOrderInfo.builder()
            .orderTransmission(getOrderTransmissionInfo())
            .build();
  }
  private static OrderTransmission getOrderTransmissionInfo() {
    return OrderTransmission.builder()
            .registrationCertRecipient("regRecipient")
            .street("street")
            .postCode("poCode")
            .city("city")
            .country(CountryInfo.builder().code("C").build())
            .stockCode(CommercialInfo.builder().stockCode("stockCode").build())
            .registrationCertControl(FinalDispatchInfo.builder().code("F").build())
            .isPortfolioModelName(true)
            .companyName("companyName")
            .build();
  }
}
