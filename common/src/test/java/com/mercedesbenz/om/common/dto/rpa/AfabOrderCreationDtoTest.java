package com.mercedesbenz.om.common.dto.rpa;

import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AfabOrderCreationDtoTest {

  @Mock
  private AfabInputValidator<AfabOrderCreation> validation;
  @Mock
  private Function<AfabOrderCreation, Map<String, Object>> converter;

  private static Order getOrder() {
    return getOrderWith(LocalDate.of(2021, 1, 1), getVehicleConfiguration());
  }

  private static List<Integer> getApplicableMonths(){
    return  List.of(1,2,3);
  }

  private static Order getOrderWith(VehicleConfiguration vehicleConfiguration) {
    return getOrderWith(LocalDate.of(2021, 1, 1), vehicleConfiguration);
  }
  private static MasterData mockMasterData() {
    return MasterData.builder()
                     .id(1L)
                     .name("TestMasterData")
                     .range("VS30")
                     .build();
  }

  private static Order getOrderWith(LocalDate requestedDeliveryDateFrom,
      VehicleConfiguration vehicleConfiguration) {
    return Order.builder()
                .id(1L)
                .number("123")
                .brand(getBrand())
                .requestedDeliveryDateFrom(requestedDeliveryDateFrom)
                .requestedDeliveryDateTo(LocalDate.of(2022, 12, 31))
                .baumuster("baumuster")
                .nst("nst")
                       .vehicleConfiguration(vehicleConfiguration)
                .deliveryLocation(getDeliveryLocation())
                       .netVehiclePrice(BigDecimal.TEN)
                .belnr(44L)
                .externalReferenceNumber("externalReferenceNumber")
                .build();
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    VehicleConfigurationEquipmentDto color = createOption("2", "1234");
    VehicleConfigurationEquipmentDto firtsOption = createOption("1", "999");
    VehicleConfigurationEquipmentDto secondOption = createOption("1", "234");
    VehicleConfigurationEquipmentDto customerRequestedOption = createOption("K", "5454");
    VehicleConfigurationEquipmentDto firstOptionWithPrice = createOptionWithPrice("S01R", 10D);
    VehicleConfigurationEquipmentDto secondOptionWithPrice = createOptionWithPrice("S02R", 20D);
    return VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(asList(
            color,
            firtsOption,
            secondOption,
            customerRequestedOption,
            firstOptionWithPrice,
            secondOptionWithPrice))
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

  private static VehicleConfigurationEquipmentDto createOptionWithPrice(String code,
      Double netPrice) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .code(code)
                                           .priceInformation(getPriceInformationFor(netPrice))
                                           .build();
  }

  private static PriceInformationDto getPriceInformationFor(Double amount) {
    return PriceInformationDto.builder()
                              .netPrice(amount)
                              .build();
  }

  @Test
  void should_convert() {
    // given
    AfabOrderCreationDto afabOrderCreationDto = AfabOrderCreationDto.builder()
                                                                    .build();
    // when
    afabOrderCreationDto.convert(converter);
    // then
    verify(converter).apply(afabOrderCreationDto);
  }

  @Test
  void should_validate() {
    // given
    AfabOrderCreationDto afabOrderCreationDto = AfabOrderCreationDto.builder()
                                                                              .build();
    // when
    afabOrderCreationDto.validate(validation);
    // then
    verify(validation).validate(afabOrderCreationDto);
  }

  @Test
  void should_setValidFrom() {
    // given
    AfabOrderCreationDto afabOrderCreationDto = AfabOrderCreationDto.builder()
                                                                    .build();
    // when
    AfabOrderCreationDto result = afabOrderCreationDto
        .setValidFrom("01.01.2021");
    // then
    assertEquals("01.01.2021", result.getValidFrom());
  }

  @Test
  void should_setConstants() {
    // given
    AfabOrderCreationDto afabOrderCreationDto = AfabOrderCreationDto.builder()

                                                                    .build();// when
    AfabOrderCreationDto result = afabOrderCreationDto.setConstantValues();
    // then
    assertEquals("Fahrzeughandling durch Dienstleister", result.getRechnungsTextFirst());
    assertEquals("Firma A.S.C gemäß Angebot vom 07.12.2022", result.getRechnungsTextSecond());
    assertEquals("UB", result.getLieferKzUb());
    assertEquals("FB", result.getLieferKzFb());
    assertEquals("KU", result.getFinanzierung());
    assertEquals("1", result.getAufbauartOne());
    assertEquals("2", result.getAufbauartTwo());
    assertEquals("Endablieferungskontrolle (EAK)", result.getEndablieferungskontrolle());
    assertEquals("N2", result.getGuArtUmfangSecond());
    assertEquals("N2", result.getGuArt());
  }

  @Test
  void should_mapOrderWhenColorIsMercedesSpecific() {
    // given
    VehicleConfiguration vehicleConfiguration = VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(singletonList(createOption("2", "MB 1234")))
        .build();
    Order order = getOrderWith(vehicleConfiguration);

    // when
    AfabOrderCreationDto result = AfabOrderCreationDto.mapRentalFromOrder(order, mockMasterData());

    // then
    assertEquals(order.getId(), result.getId());
    assertEquals(order.getNumber(), result.getCommissionNumber());
    assertEquals("customerNumber", result.getCustomerNumber());
    assertEquals(order.getBaumuster(), result.getBaumuster());
    assertEquals("1234", result.getColorCode());
    assertThat(result.getOptionCodes()).isEmpty();
    assertThat(result.getCustomerOptionCodes()).isEmpty();
    assertEquals("tosKey", result.getTransportOrt());
    assertEquals("10,0", result.getNetto());
    assertEquals("0,0", result.getS01RPrice());
    assertEquals("0,0", result.getS02RPrice());
    assertEquals("", result.getLagerKz());
    assertEquals(false, result.getHasLegacyCodeTypeNine());
  }

  @Test
  void should_mapOrder_whenHasOptionOfLegacyCodeTypeNine() {
    // given
    VehicleConfiguration vehicleConfiguration = VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(singletonList(createOption("1", "1234", "9")))
        .build();
    Order order = getOrderWith(vehicleConfiguration);

    // when
    AfabOrderCreationDto result = AfabOrderCreationDto.mapRentalFromOrder(order, mockMasterData());

    // then
    assertEquals(order.getId(), result.getId());
    assertEquals(order.getNumber(), result.getCommissionNumber());
    assertEquals("customerNumber", result.getCustomerNumber());
    assertEquals(order.getBaumuster(), result.getBaumuster());
    assertEquals("", result.getColorCode());
    assertThat(result.getOptionCodes()).isEmpty();
    assertThat(result.getCustomerOptionCodes()).isEmpty();
    assertEquals("tosKey", result.getTransportOrt());
    assertEquals("10,0", result.getNetto());
    assertEquals("0,0", result.getS01RPrice());
    assertEquals("0,0", result.getS02RPrice());
    assertEquals("A3", result.getLagerKz());
    assertEquals(true, result.getHasLegacyCodeTypeNine());
  }

  @Test
  void should_mapOrderWhenOptionListIsEmpty() {
    // given
    VehicleConfiguration vehicleConfiguration = VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(emptyList())
        .build();
    Order order = getOrderWith(vehicleConfiguration);

    // when
    AfabOrderCreationDto result = AfabOrderCreationDto.mapRentalFromOrder(order, mockMasterData());

    // then
    assertEquals(order.getId(), result.getId());
    assertEquals(order.getNumber(), result.getCommissionNumber());
    assertEquals("customerNumber", result.getCustomerNumber());
    assertEquals(order.getBaumuster(), result.getBaumuster());
    assertEquals("", result.getColorCode());
    assertThat(result.getOptionCodes()).isEmpty();
    assertThat(result.getCustomerOptionCodes()).isEmpty();
    assertEquals("tosKey", result.getTransportOrt());
    assertEquals("10,0", result.getNetto());
    assertEquals("0,0", result.getS01RPrice());
    assertEquals("0,0", result.getS02RPrice());
    assertEquals("", result.getLagerKz());
    assertEquals(false, result.getHasLegacyCodeTypeNine());
  }

  @Test
  void should_mapOrder_WhenRangeVS30() {
    // given
    VehicleConfiguration vehicleConfiguration = VehicleConfiguration
            .builder()
            .vehicleConfigurationEquipments(emptyList())
            .build();
    Order order = getOrderWith(vehicleConfiguration);
    order.setRequestedDeliveryDateFrom(LocalDate.of(2024,1,1));
    order.setRequestedDeliveryDateTo(LocalDate.of(2024,1,1));

    var masterData = mockMasterData();
    // when
    AfabOrderCreationDto result = AfabOrderCreationDto.mapRentalFromOrder(order, masterData);

    // then
    assertEquals(order.getId(), result.getId());
    assertEquals(order.getNumber(), result.getCommissionNumber());
    assertEquals("customerNumber", result.getCustomerNumber());
    assertEquals("01.01.2024", result.getLtGw());
    assertEquals("01.01.2024", result.getLtSoll());
    assertEquals("01.01.2024", result.getRequestedDeliveryDateFrom());
    assertEquals("31.01.2024", result.getRequestedDeliveryDateTo());
    assertEquals(order.getBaumuster(), result.getBaumuster());
    assertEquals("", result.getColorCode());
    assertThat(result.getOptionCodes()).isEmpty();
    assertThat(result.getCustomerOptionCodes()).isEmpty();
    assertEquals("tosKey", result.getTransportOrt());
    assertEquals("10,0", result.getNetto());
    assertEquals("0,0", result.getS01RPrice());
    assertEquals("0,0", result.getS02RPrice());
    assertEquals("", result.getLagerKz());
    assertEquals(false, result.getHasLegacyCodeTypeNine());
  }

  @Test
  void should_mapOrder_WhenRangeVS11() {
    // given
    VehicleConfiguration vehicleConfiguration = VehicleConfiguration
            .builder()
            .vehicleConfigurationEquipments(emptyList())
            .build();
    Order order = getOrderWith(vehicleConfiguration);
    order.setRequestedDeliveryDateFrom(LocalDate.of(2024,7,1));
    order.setRequestedDeliveryDateTo(LocalDate.of(2024,7,31));

    var masterData = mockMasterData();
    masterData.setRange("VS11");
    // when
    AfabOrderCreationDto result = AfabOrderCreationDto.mapRentalFromOrder(order, masterData);

    // then
    assertEquals("01.06.2024", result.getLtGw());
    assertEquals("01.06.2024", result.getLtSoll());
    assertEquals("01.07.2024", result.getRequestedDeliveryDateFrom());
    assertEquals("31.07.2024", result.getRequestedDeliveryDateTo());
  }

  @Test
  void should_mapOrder_WhenRangeVS20AndLeapYear() {
    // given
    VehicleConfiguration vehicleConfiguration = VehicleConfiguration
            .builder()
            .vehicleConfigurationEquipments(emptyList())
            .build();
    Order order = getOrderWith(vehicleConfiguration);
    order.setRequestedDeliveryDateFrom(LocalDate.of(2024,2,1));
    order.setRequestedDeliveryDateTo(LocalDate.of(2024,2,1));
    var masterData = mockMasterData();
    masterData.setRange("VS20");

    // when
    AfabOrderCreationDto result = AfabOrderCreationDto.mapRentalFromOrder(order, masterData);

    // then
    assertEquals("01.01.2024", result.getLtGw());
    assertEquals("01.01.2024", result.getLtSoll());
    assertEquals("01.02.2024", result.getRequestedDeliveryDateFrom());
    assertEquals("29.02.2024", result.getRequestedDeliveryDateTo());
  }

  @Test
  void should_mapOrder_WhenRangeVS20AndNonLeapYear() {
    // given
    VehicleConfiguration vehicleConfiguration = VehicleConfiguration
            .builder()
            .vehicleConfigurationEquipments(emptyList())
            .build();
    Order order = getOrderWith(vehicleConfiguration);
    order.setRequestedDeliveryDateFrom(LocalDate.of(2023,2,1));
    order.setRequestedDeliveryDateTo(LocalDate.of(2023,2,1));
    var masterData = mockMasterData();
    masterData.setRange("VS20");

    // when
    AfabOrderCreationDto result = AfabOrderCreationDto.mapRentalFromOrder(order, masterData);

    // then
    assertEquals("01.01.2023", result.getLtGw());
    assertEquals("01.01.2023", result.getLtSoll());
    assertEquals("01.02.2023", result.getRequestedDeliveryDateFrom());
    assertEquals("28.02.2023", result.getRequestedDeliveryDateTo());
  }

  @Test
  void should_mapOrder_WhenRangeVS20_January() {
    // given
    VehicleConfiguration vehicleConfiguration = VehicleConfiguration
            .builder()
            .vehicleConfigurationEquipments(emptyList())
            .build();
    Order order = getOrderWith(vehicleConfiguration);
    order.setRequestedDeliveryDateFrom(LocalDate.of(2024,1,1));
    order.setRequestedDeliveryDateTo(LocalDate.of(2024,1,31));
    var masterData = mockMasterData();
    masterData.setRange("VS20");

    // when
    AfabOrderCreationDto result = AfabOrderCreationDto.mapRentalFromOrder(order, masterData);

    // then
    assertEquals("01.12.2023", result.getLtGw());
    assertEquals("01.12.2023", result.getLtSoll());
    assertEquals("01.01.2024", result.getRequestedDeliveryDateFrom());
    assertEquals("31.01.2024", result.getRequestedDeliveryDateTo());
  }
}
