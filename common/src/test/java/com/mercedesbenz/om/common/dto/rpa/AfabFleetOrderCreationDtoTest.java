package com.mercedesbenz.om.common.dto.rpa;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.Order;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AfabFleetOrderCreationDtoTest {

  @Mock
  private AfabInputValidator<AfabOrderCreation> validation;
  @Mock
  private Function<AfabOrderCreation, Map<String, Object>> converter;

  private static Order getOrder() {
    return getOrderWith(getVehicleConfiguration());
  }

  private static Order getOrderWith(
      VehicleConfiguration vehicleConfiguration) {
    Order order = Order.builder()
                       .id(1L)
                       .number("123")
                       .brand(getBrand())
                       .externalReferenceNumber("externalReferenceNumber")
                       .consumingMarket("080")
                       .deltaWeight(333.0)
                       .tosKey("tosKey")
                       .requestedDeliveryDateTo(LocalDate.of(2022, 12, 31))
                       .baumuster("baumuster")
                       .vehicleConfiguration(vehicleConfiguration)
                       .deliveryLocation(getDeliveryLocation())
                       .netVehiclePrice(BigDecimal.TEN)
                       .build();
    order.setCreatedDate(ZonedDateTime.parse("2021-01-01T00:00:00Z"));
    return order;
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    VehicleConfigurationEquipmentDto color = createOption("2", "1234");
    VehicleConfigurationEquipmentDto firtsOption = createOption("1", "999");
    VehicleConfigurationEquipmentDto secondOption = createOption("1", "234");
    VehicleConfigurationEquipmentDto customerRequestedOption = createOption("K", "5454");
    return VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(asList(
            color,
            firtsOption,
            secondOption,
            customerRequestedOption))
        .build();
  }

  private static DeliveryLocation getDeliveryLocation() {
    return DeliveryLocation.builder()
                           .tosKey("tosKey")
                           .name("deliveryLocationName")
                           .build();
  }

  private static Brand getBrand() {
    return Brand.builder()
                .customerNumber("customerNumber")
                .quantityDiscountNumber("quantityDiscountNumber")
                .build();
  }

  private static VehicleConfigurationEquipmentDto createOption(String codeType, String code) {
    return createOption(codeType, code, null);
  }

  private static VehicleConfigurationEquipmentDto createOption(String codeType, String code,
      String legacyCodeType) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .codeType(codeType)
                                           .code(code)
                                           .legacyCodeType(legacyCodeType)
                                           .build();
  }

  @Test
  void should_convert() {
    // given
    AfabFleetOrderCreationDto afabFleetOrderCreationDto = AfabFleetOrderCreationDto.builder()
                                                                                   .build();
    // when
    afabFleetOrderCreationDto.convert(converter);
    // then
    verify(converter).apply(afabFleetOrderCreationDto);
  }

  @Test
  void should_validate() {
    // given
    AfabFleetOrderCreationDto afabFleetOrderCreationDto = AfabFleetOrderCreationDto.builder()
                                                                                   .build();
    // when
    afabFleetOrderCreationDto.validate(validation);
    // then
    verify(validation).validate(afabFleetOrderCreationDto);
  }

  @Test
  void should_mapOrder_whenDifferenceBetweenRequestedDeliveryDateFromAndNowIsLowerOrEqualOne() {
    // given
    Order order = getOrder();

    // when
    AfabFleetOrderCreationDto result = AfabFleetOrderCreationDto.map(order);

    // then
    assertEquals(order.getId(), result.getId());
    assertEquals(order.getNumber(), result.getCommissionNumber());
    assertEquals("01.01.2021", result.getValidFrom());
    assertEquals("customerNumber", result.getCustomerNumber());
    assertEquals("31.12.2022", result.getRequestedDeliveryDate());
    assertEquals(order.getBaumuster(), result.getBaumuster());
    assertEquals("200", result.getCountryOfOperation());
    assertEquals(order.getDeltaWeight()
                      .intValue(), result.getDeltaWeight());
    assertEquals("1234", result.getColorCode());
    assertThat(result.getOptionCodes()).containsExactlyInAnyOrder("999", "234");
    assertThat(result.getCustomerOptionCodes()).containsExactlyInAnyOrder("5454");
    assertEquals("tosKey", result.getTransportOrt());
    assertEquals("deliveryLocationName", result.getDeliveryAddressPlace());
    assertEquals("quantityDiscountNumber", result.getVolumeDiscountNo());

  }

}
