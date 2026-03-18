package com.mercedesbenz.om.common.service.impl;


import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.client.VanBdiClient;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.bdi.createorder.Afab;
import com.mercedesbenz.om.common.dto.bdi.createorder.OrderConfigEquipment;
import com.mercedesbenz.om.common.dto.bdi.createorder.OrderConfigurations;
import com.mercedesbenz.om.common.dto.bdi.createorder.OrderContracts;
import com.mercedesbenz.om.common.dto.bdi.createorder.OrderCreationRequest;
import com.mercedesbenz.om.common.dto.ordertransmission.CommercialInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.CountryInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.FinalDispatchInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderTransmission;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.Order;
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
class OrderVanBdiCreationServiceImplTest {

  private static final ZonedDateTime DATE_TIME = ZonedDateTime
      .parse("2024-08-20T00:00:00.000000+00:00[Europe/Warsaw]");
  private static final LocalDate LOCAL_DATE = LocalDate.of(2024, 9, 19);

  @Mock
  private VanBdiClient vanBdiClient;
  @Mock
  private BrandOrderInfoService brandOrderInfoService;
  @InjectMocks
  private OrderVanBdiCreationServiceImpl service;


  @Captor
  private ArgumentCaptor<String> orderIdCaptor;
  @Captor
  private ArgumentCaptor<OrderCreationRequest> orderCreationRequestCaptor;

  @Test
  void should_transferOrderThroughVanBdi() {
    // given
    Order order = getOrderWith(getBrandWith("Kabe"));
    // when
    when(brandOrderInfoService.getOrderTransmissionSettings(order.getBrand().getId())).thenReturn(getBrandOrderInfo());
    service.create(order);

    // then
    verify(vanBdiClient).sendRequest(orderIdCaptor.capture(), orderCreationRequestCaptor.capture());
    assertEquals("OR0000000001", orderIdCaptor.getValue());
    OrderCreationRequest requestCaptorValue = orderCreationRequestCaptor.getValue();
    Afab afab = requestCaptorValue.getAfab();
    assertEquals("1234567890", afab.getCommissionNumber());
    assertEquals("customerNumber", afab.getCustomerNumber());
    assertEquals("200", afab.getConsumingMarket());
    assertEquals("2", afab.getTotalBodymountingWeight());
    assertEquals("tosKey", afab.getTOSKey());
    assertEquals("2024-08-20", afab.getOrderCreationDate());
    OrderContracts orderContracts = requestCaptorValue.getOrderContracts();
    assertEquals("2024-09-19", orderContracts.getRequestedProductionDateFrom());
    assertEquals("2024-09-19", orderContracts.getCalculatedProductionDateFrom());
    OrderConfigurations orderConfigurations = requestCaptorValue.getOrderConfigurations();
    assertEquals("OR0000000001", orderConfigurations.getOrderId());
    assertEquals("baumuster", orderConfigurations.getBaumuster());
    assertThat(orderConfigurations.getOrderConfigEquipments())
        .map(OrderConfigEquipment::getCode)
        .containsExactly("111", "1234", "999", "345");
    assertThat(orderConfigurations.getOrderConfigEquipments())
        .map(OrderConfigEquipment::getCodeType)
        .containsExactly("5", "2", "5", "5");
    assertEquals("city",afab.getCustomerCity());
    assertEquals("poCode",afab.getCustomerZipCode());
    assertEquals("Deutschland",afab.getCustomerCountry());
    assertEquals("street",afab.getCustomerStreet());
    assertEquals("regRecipient",afab.getRegistrationCertificateRecipient());
    assertEquals("stockCode",afab.getStockVehicleFlag());
    assertEquals("F",afab.getRegistrationFlag());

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
                       .build();
    order.setCreatedDate(DATE_TIME);
    return order;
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
            .country(CountryInfo.builder().code("D").name("Deutschland").build())
            .stockCode(CommercialInfo.builder().stockCode("stockCode").build())
            .registrationCertControl(FinalDispatchInfo.builder().code("F").build())
            .isPortfolioModelName(true)
            .companyName("companyName")
            .build();
  }

  private static Brand getBrandWith(String brandName) {
    return getBrandWith(brandName, Boolean.FALSE, Boolean.FALSE);
  }

  private static Brand getBrandWith(String brandName, Boolean prebooking,
      Boolean enhancedPrebooking) {
    return Brand.builder()
                .id(8L)
                .name(brandName)
                .customerNumber("customerNumber")
                .prebooking(prebooking)
                .enhancedPrebooking(enhancedPrebooking)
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
}
