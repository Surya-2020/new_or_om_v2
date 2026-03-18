package com.mercedesbenz.om.common.dto.rpa;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.Order;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AfabBwfpsOrderCreationDtoTest {

  @Mock
  private AfabInputValidator<AfabOrderCreation> validation;
  @Mock
  private Function<AfabOrderCreation, Map<String, Object>> converter;

  private static AfabBwfpsOrderCreationDto getPlainAfabBwfpsOrderCreationDto() {
    return AfabBwfpsOrderCreationDto.builder()
                                    .build();
  }

  @Test
  void should_convert() {
    // given
    AfabBwfpsOrderCreationDto afabBwfpsOrderCreationDto = getPlainAfabBwfpsOrderCreationDto();
    // when
    afabBwfpsOrderCreationDto.convert(converter);
    // then
    verify(converter).apply(afabBwfpsOrderCreationDto);
  }

  @Test
  void should_validate() {
    // given
    AfabBwfpsOrderCreationDto afabBwfpsOrderCreationDto = getPlainAfabBwfpsOrderCreationDto();
    // when
    afabBwfpsOrderCreationDto.validate(validation);
    // then
    verify(validation).validate(afabBwfpsOrderCreationDto);
  }

  @Test
  void should_setValidFrom() {
    // given
    AfabBwfpsOrderCreationDto afabBwfpsOrderCreationDto = getPlainAfabBwfpsOrderCreationDto();
    // when
    AfabBwfpsOrderCreationDto result = afabBwfpsOrderCreationDto
        .setValidFrom("01.01.2021");
    // then
    assertEquals("01.01.2021", result.getValidFrom());
  }

  @Test
  void should_mapOrderWhenLeasingAndAbhRelevantAreTrue() {
    // given
    Order order = getOrderWith(true, true);

    // when
    AfabBwfpsOrderCreationDto result = AfabBwfpsOrderCreationDto.mapFrom(order);

    // then
    assertEquals(order.getId(), result.getId());
    assertEquals(order.getNumber(), result.getCommissionNumber());
    assertEquals("customerNumber", result.getCustomerNumber());
    assertEquals("01.01.2021", result.getRequestedDeliveryDateFrom());
    assertEquals("31.12.2022", result.getRequestedDeliveryDateTo());
    assertEquals(order.getBaumuster(), result.getBaumuster());
    assertEquals(order.getNst(), result.getNst());
    assertEquals("1234", result.getColorCode());
    assertThat(result.getOptionCodes()).containsExactlyInAnyOrder("999", "234");
    assertThat(result.getCustomerOptionCodes()).containsExactlyInAnyOrder("5454");
    assertEquals("tosKey", result.getTransportOrt());
    assertEquals("CG", result.getFinanzierung());
    assertEquals("60,0", result.getNetto());
    assertEquals("44", result.getBelnr());
    assertEquals("externalOrderId", result.getExternalVehicleNumber());
    assertEquals("2", result.getAufbauartABH());
    assertEquals("AUS01", result.getTexteOhnePreise());
    assertTrue(result.isLeasing());
    assertEquals("1", result.getAufbauart());
    assertEquals("40,0", result.getUberfuhrungskosten());
  }

  @Test
  void should_mapOrderWhenLeasingAndAbhRelevantAreFalse() {
    // given
    Order order = getOrderWith(false, false);

    // when
    AfabBwfpsOrderCreationDto result = AfabBwfpsOrderCreationDto.mapFrom(order);

    // then
    assertEquals(order.getId(), result.getId());
    assertEquals(order.getNumber(), result.getCommissionNumber());
    assertEquals("customerNumber", result.getCustomerNumber());
    assertEquals("01.01.2021", result.getRequestedDeliveryDateFrom());
    assertEquals("31.12.2022", result.getRequestedDeliveryDateTo());
    assertEquals(order.getBaumuster(), result.getBaumuster());
    assertEquals(order.getNst(), result.getNst());
    assertEquals("1234", result.getColorCode());
    assertThat(result.getOptionCodes()).containsExactlyInAnyOrder("999", "234");
    assertThat(result.getCustomerOptionCodes()).containsExactlyInAnyOrder("5454");
    assertEquals("tosKey", result.getTransportOrt());
    assertEquals("KU", result.getFinanzierung());
    assertEquals("60,0", result.getNetto());
    assertEquals("44", result.getBelnr());
    assertEquals("externalOrderId", result.getExternalVehicleNumber());
    assertEquals("2", result.getAufbauartABH());
    assertEquals("AUS01", result.getTexteOhnePreise());
    assertFalse(result.isLeasing());
    assertEquals("1", result.getAufbauart());
    assertEquals("40,0", result.getUberfuhrungskosten());
  }

  @Test
  void should_mapOrderWhenOptionListIsEmpty() {
    // given
    VehicleConfiguration vehicleConfiguration = VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(emptyList())
        .build();
    Order order = getOrderWith(false, false, vehicleConfiguration);

    // when
    AfabBwfpsOrderCreationDto result = AfabBwfpsOrderCreationDto.mapFrom(order);

    // then
    assertEquals(order.getId(), result.getId());
    assertEquals(order.getNumber(), result.getCommissionNumber());
    assertEquals("customerNumber", result.getCustomerNumber());
    assertEquals("01.01.2021", result.getRequestedDeliveryDateFrom());
    assertEquals("31.12.2022", result.getRequestedDeliveryDateTo());
    assertEquals(order.getBaumuster(), result.getBaumuster());
    assertEquals(order.getNst(), result.getNst());
    assertEquals("", result.getColorCode());
    assertThat(result.getOptionCodes()).isEmpty();
    assertThat(result.getCustomerOptionCodes()).isEmpty();
    assertEquals("tosKey", result.getTransportOrt());
    assertEquals("KU", result.getFinanzierung());
    assertEquals("100,0", result.getNetto());
    assertEquals("44", result.getBelnr());
    assertEquals("externalOrderId", result.getExternalVehicleNumber());
    assertEquals("2", result.getAufbauartABH());
    assertEquals("AUS01", result.getTexteOhnePreise());
    assertFalse(result.isLeasing());
    assertEquals("1", result.getAufbauart());
    assertEquals("0,0", result.getUberfuhrungskosten());
  }

  @Test
  void should_mapOrderWhenColorIsMercedesSpecific() {
    // given
    VehicleConfiguration vehicleConfiguration = VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(singletonList(createOption("2", "MB 1234")))
        .build();
    Order order = getOrderWith(false, false, vehicleConfiguration);

    // when
    AfabBwfpsOrderCreationDto result = AfabBwfpsOrderCreationDto.mapFrom(order);

    // then
    assertEquals(order.getId(), result.getId());
    assertEquals(order.getNumber(), result.getCommissionNumber());
    assertEquals("customerNumber", result.getCustomerNumber());
    assertEquals("01.01.2021", result.getRequestedDeliveryDateFrom());
    assertEquals("31.12.2022", result.getRequestedDeliveryDateTo());
    assertEquals(order.getBaumuster(), result.getBaumuster());
    assertEquals(order.getNst(), result.getNst());
    assertEquals("1234", result.getColorCode());
    assertThat(result.getOptionCodes()).isEmpty();
    assertThat(result.getCustomerOptionCodes()).isEmpty();
    assertEquals("tosKey", result.getTransportOrt());
    assertEquals("KU", result.getFinanzierung());
    assertEquals("100,0", result.getNetto());
    assertEquals("44", result.getBelnr());
    assertEquals("externalOrderId", result.getExternalVehicleNumber());
    assertEquals("2", result.getAufbauartABH());
    assertEquals("AUS01", result.getTexteOhnePreise());
    assertFalse(result.isLeasing());
    assertEquals("1", result.getAufbauart());
    assertEquals("0,0", result.getUberfuhrungskosten());
  }

  private static Order getOrderWith(boolean isLeasing, boolean abhRelevant) {
    return getOrderWith(isLeasing, abhRelevant, getVehicleConfiguration());
  }

  private static Order getOrderWith(boolean isLeasing, boolean abhRelevant,
      VehicleConfiguration vehicleConfiguration) {
    return Order.builder()
                .id(1L)
                .number("123")
                .brand(getBrand())
                .requestedDeliveryDateFrom(LocalDate.of(2021, 1, 1))
                .requestedDeliveryDateTo(LocalDate.of(2022, 12, 31))
                .baumuster("baumuster")
                .nst("nst")
                .vehicleConfiguration(vehicleConfiguration)
                .deliveryLocation(getDeliveryLocation())
                .netVehiclePrice(BigDecimal.valueOf(100L))
                .belnr(44L)
                .externalOrderId("externalOrderId")
                .isLeasing(isLeasing)
                .abhRelevant(abhRelevant)
                .build();
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    VehicleConfigurationEquipmentDto color = createOption("2", "1234");
    VehicleConfigurationEquipmentDto firtsOption = createOption("1", "999");
    VehicleConfigurationEquipmentDto secondOption = createOption("1", "234");
    VehicleConfigurationEquipmentDto customerRequestedOption = createOption("K", "5454");
    VehicleConfigurationEquipmentDto firstOptionWithPrice = createOptionWithPrice("9", 10D);
    VehicleConfigurationEquipmentDto secondOptionWithPrice = createOptionWithPrice("0", 20D);
    VehicleConfigurationEquipmentDto thirdOptionWithPrice = createOptionWithPrice("9", 30D);
    return VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(asList(
            color,
            firtsOption,
            secondOption,
            customerRequestedOption,
            firstOptionWithPrice,
            secondOptionWithPrice,
            thirdOptionWithPrice))
        .build();
  }

  private static DeliveryLocation getDeliveryLocation() {
    return DeliveryLocation.builder()
                           .tosKey("tosKey")
                           .build();
  }

  private static Brand getBrand() {
    return Brand.builder()
                .customerNumber("customerNumber")
                .build();
  }

  private static VehicleConfigurationEquipmentDto createOption(String codeType, String code) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .codeType(codeType)
                                           .code(code)
                                           .build();
  }

  private static VehicleConfigurationEquipmentDto createOptionWithPrice(String codeType,
      Double netPrice) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .legacyCodeType(codeType)
                                           .priceInformation(getPriceInformationFor(netPrice))
                                           .build();
  }

  private static PriceInformationDto getPriceInformationFor(Double amount) {
    return PriceInformationDto.builder()
                              .netPrice(amount)
                              .build();
  }
}
