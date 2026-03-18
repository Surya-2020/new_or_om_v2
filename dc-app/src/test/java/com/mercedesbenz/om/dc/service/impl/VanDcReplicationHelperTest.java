package com.mercedesbenz.om.dc.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.mercedesbenz.om.common.dto.vandc.Afab;
import com.mercedesbenz.om.common.dto.vandc.InvoiceDto;
import com.mercedesbenz.om.common.dto.vandc.OrderConfigEquipment;
import com.mercedesbenz.om.common.dto.vandc.OrderConfigurations;
import com.mercedesbenz.om.common.dto.vandc.TransportCostData;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.dc.replication.VanDcReplicationHelper;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class VanDcReplicationHelperTest {

  private static final DateTimeFormatter VANDC_DATE_TIME_FORMATTER = DateTimeFormatter
      .ofPattern("yyyy-MM-dd");

  @Test
  void should_getDeliveryLocation() {
    // given
    VanDCDataDto vanDCDataDto = VanDCDataDto
        .builder()
        .build();
    Function<VanDCDataDto, DeliveryLocation> function = mock(Function.class);
    // when
    VanDcReplicationHelper.create(vanDCDataDto)
                          .getDeliveryLocation(function);
    // then
    verify(function).apply(vanDCDataDto);
  }

  @Test
  void should_getOptionCodes() {
    // given
    Afab afab = Afab.builder()
                    .build();
    List<OrderConfigEquipment> configEquipmentList = List.of(
        getOrderConfigEquipmentFor(null),
        getOrderConfigEquipmentFor(StringUtils.EMPTY),
        getOrderConfigEquipmentFor("345"),
        getOrderConfigEquipmentFor("987")
    );
    OrderConfigurations orderConfigurations = OrderConfigurations
        .builder()
        .orderConfigEquipments(configEquipmentList)
        .build();
    VanDCDataDto vanDCDataDto = VanDCDataDto
        .builder()
        .afab(afab)
        .orderConfigurations(orderConfigurations)
        .build();

    // when
    List<String> result = VanDcReplicationHelper.create(vanDCDataDto)
                                                .getOptionCodes();
    // then
    assertThat(result).containsExactlyInAnyOrder("345", "987");
  }

  @Test
  void should_getColorCode() {
    // given
    Afab afab = Afab.builder()
                    .paint("1216 ;     ;     ;     ;")
                    .build();
    VanDCDataDto vanDCDataDto = VanDCDataDto
        .builder()
        .afab(afab)
        .source("test")
        .build();

    // when
    Optional<String> result = VanDcReplicationHelper.create(vanDCDataDto)
                                                    .getColor();
    // then
    assertTrue(result.isPresent());
    assertEquals("1216", result.get());
  }

  @Test
  void should_getVehicleProductionStartDate_whenProductionNumberDoesNotExists() {
    // given
    Afab afab = Afab.builder()
                    .build();
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    Optional<LocalDate> result = VanDcReplicationHelper.create(vanDCDataDto)
                                                       .getVehicleProductionStartDate();

    // then
    assertTrue(result.isEmpty());
  }

  @Test
  void should_getVehicleProductionStartDate_whenProductionNumberExists() {
    // given
    Afab afab = Afab.builder()
                    .productionNumber("xxadd")
                    .build();
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    Optional<LocalDate> result = VanDcReplicationHelper.create(vanDCDataDto)
                                                       .getVehicleProductionStartDate();

    // then
    assertTrue(result.isPresent());
    assertEquals(LocalDate.now(), result.get());
  }

  @ParameterizedTest
  @MethodSource("provideAssignmentCountry")
  void should_getAssignmentCountry(String input, String expected) {
    // given
    Afab afab = Afab.builder()
                    .assignmentCountry(input)
                    .build();
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    String result = VanDcReplicationHelper.create(vanDCDataDto)
                                          .getConsumingMarket();

    // then

    assertEquals(expected, result);
  }

  @Test
  void should_getDeltaWeight() {
    // given
    Afab afab = Afab.builder()
                    .totalBodymountingWeight("2.00")
                    .build();
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    Double result = VanDcReplicationHelper.create(vanDCDataDto)
                                          .getDeltaWeight();

    // then
    assertEquals(200.0, result);
  }

  @Test
  void should_getProductionNumber() {
    // given
    Afab afab = Afab.builder()
                    .productionNumber("XYZ")
                    .build();
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    String result = VanDcReplicationHelper.create(vanDCDataDto)
                                          .getProductionNumber();

    // then
    assertEquals("XYZ", result);
  }
  @Test
  void should_getInvoiceNumber() {
    // given
    Afab afab = Afab.builder()
                    .invoice(InvoiceDto.builder().invoiceNo("123").build())
                    .build();
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    VanDcReplicationHelper result = VanDcReplicationHelper.create(vanDCDataDto);

    // then
    assertEquals("123", result.getInvoiceNo());
  }

  @Test
  void should_getNetOrderValue_whenOrderValueExTaxNotBlank() {
    // given
    Afab afab = Afab.builder()
                    .orderValueExTax("2.00")
                    .build();
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    Double result = VanDcReplicationHelper.create(vanDCDataDto)
                                          .getNetOrderValue();

    // then
    assertEquals(2.00, result);
  }

  @Test
  void should_getNetOrderValue_whenOrderValueExTaxBlank() {
    // given
    Afab afab = Afab.builder()
                    .build();
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    Double result = VanDcReplicationHelper.create(vanDCDataDto)
                                          .getNetOrderValue();

    // then
    assertEquals(0d, result);
  }

  @Test
  void should_getPlantID() {
    // given
    Afab afab = Afab.builder()
                    .plantID("plantID")
                    .build();
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    String result = VanDcReplicationHelper.create(vanDCDataDto)
                                          .getPlantID();

    // then
    assertEquals("plantID", result);
  }

  @Test
  void should_getProductionCompleteDate() {
    // given
    String productionCompleteDate = "2024-01-11";
    Afab afab = Afab.builder()
                    .productionCompleteDate(productionCompleteDate)
                    .build();
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    LocalDate result = VanDcReplicationHelper.create(vanDCDataDto)
                                             .getProductionCompleteDate();

    // then
    assertEquals(LocalDate.parse(productionCompleteDate, VANDC_DATE_TIME_FORMATTER), result);
  }

  @Test
  void should_getVehicleRegDocumentNo() {
    // given
    Afab afab = Afab.builder()
                    .vehicleRegDocumentNo("vehicleRegDocumentNo")
                    .build();

    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    String result = VanDcReplicationHelper.create(vanDCDataDto)
                                          .getVehicleRegDocumentNo();

    // then
    assertEquals("vehicleRegDocumentNo", result);
  }

  @Test
  void should_getVin() {
    // given
    Afab afab = Afab.builder()
                    .vin("vin")
                    .build();

    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    String result = VanDcReplicationHelper.create(vanDCDataDto)
                                          .getVin();

    // then
    assertEquals("vin", result);
  }

  @Test
  void should_getTOSKey() {
    // given
    Afab afab = Afab.builder()
                    .tosKey("tosKey")
                    .build();

    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    String result = VanDcReplicationHelper.create(vanDCDataDto)
                                          .getTOSKey();
    // then
    assertEquals("tosKey", result);
  }

  @Test
  void should_getNotEmptyBankStatusFinal() {
    // given
    Afab afab = Afab.builder()
                    .dcbLeasingState("OK")
                    .build();

    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    Optional<String> result = VanDcReplicationHelper.create(vanDCDataDto)
                                                    .getBankStatusFinal();
    // then
    assertTrue(result.isPresent());
    assertEquals(DD_MM_YYYY_DTF.format(LocalDate.now()), result.get());
  }

  @Test
  void should_geEmptyBankStatusFinal() {
    // given
    Afab afab = Afab.builder()
                    .dcbLeasingState("other")
                    .build();

    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    Optional<String> result = VanDcReplicationHelper.create(vanDCDataDto)
                                                    .getBankStatusFinal();
    // then
    assertTrue(result.isEmpty());
  }

  @Test
  void should_getTransportCostData() {
    // given
    List<TransportCostData> transportCostDataList = List.of(getTransportCostDataFor("72", "5,6"),
        getTransportCostDataFor("70", "104,4"));
    Afab afab = Afab.builder()
                    .transpCostData551(transportCostDataList)
                    .build();
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    Double result = VanDcReplicationHelper.create(vanDCDataDto)
                                          .getTransportCostData();

    // then
    assertEquals(110.0, result);
  }

  @Test
  void should_getAllDates_whenInputDatesStartsWithZeroDay() {
    // given
    Afab afab = Afab.builder()
                    .notAmendable("2024-01-00")
                    .factoryDeliveryStartDate("2024-02-00")
                    .totalDeliveredInProvisioningWorkingDay("2024-03-00")
                    .actualInvoiceDate("2024-04-00")
                    .deliveryPeriod("2024-05-00")
                    .vehicleRegDocumentSentDate("2024-06-00")
                    .takeoverDate("2024-07-00")
                    .build();
    VanDCDataDto vanDCDataDto = VanDCDataDto.builder()
                                            .confirmedProductionDate("2024-08-00")
                                            .afab(afab)
                                            .build();

    // when
    VanDcReplicationHelper result = VanDcReplicationHelper.create(vanDCDataDto);

    // then
    assertEquals(LocalDate.parse("2024-01-01"), result.getNotAmendable());
    assertEquals(LocalDate.parse("2024-02-01"), result.getFactoryDeliveryStartDate());
    assertEquals(LocalDate.parse("2024-03-01"), result.getTotalDeliveredInProvisioningWorkingDay());
    assertEquals(LocalDate.parse("2024-04-01"), result.getActualInvoiceDate());
    assertEquals(LocalDate.parse("2024-05-01"), result.getDeliveryPeriod());
    assertEquals(LocalDate.parse("2024-06-01"), result.getVehicleRegDocumentSentDate());
    assertEquals(LocalDate.parse("2024-07-01"), result.getPdi());
    assertEquals(LocalDate.parse("2024-08-01"), result.getConfirmedProductionDate());
  }

  @Test
  void should_getAllDates_whenInputDatesAreCorrect() {
    // given
    Afab afab = Afab.builder()
                    .notAmendable("2024-01-11")
                    .factoryDeliveryStartDate("2024-02-11")
                    .totalDeliveredInProvisioningWorkingDay("2024-03-11")
                    .actualInvoiceDate("2024-04-11")
                    .deliveryPeriod("2024-05-11")
                    .vehicleRegDocumentSentDate("2024-06-11")
                    .takeoverDate("2024-07-11")
                    .build();
    VanDCDataDto vanDCDataDto = VanDCDataDto.builder()
                                            .confirmedProductionDate("2024-08-11")
                                            .afab(afab)
                                            .build();

    // when
    VanDcReplicationHelper result = VanDcReplicationHelper.create(vanDCDataDto);

    // then
    assertEquals(LocalDate.parse("2024-01-11"), result.getNotAmendable());
    assertEquals(LocalDate.parse("2024-02-11"), result.getFactoryDeliveryStartDate());
    assertEquals(LocalDate.parse("2024-03-11"), result.getTotalDeliveredInProvisioningWorkingDay());
    assertEquals(LocalDate.parse("2024-04-11"), result.getActualInvoiceDate());
    assertEquals(LocalDate.parse("2024-05-11"), result.getDeliveryPeriod());
    assertEquals(LocalDate.parse("2024-06-11"), result.getVehicleRegDocumentSentDate());
    assertEquals(LocalDate.parse("2024-07-11"), result.getPdi());
    assertEquals(LocalDate.parse("2024-08-11"), result.getConfirmedProductionDate());
  }

  @Test
  void should_getAllDates_whenInputDatesAreNulls() {
    // given
    Afab afab = Afab.builder()
                    .build();
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(afab);

    // when
    VanDcReplicationHelper result = VanDcReplicationHelper.create(vanDCDataDto);

    // then
    assertNull(result.getNotAmendable());
    assertNull(result.getFactoryDeliveryStartDate());
    assertNull(result.getTotalDeliveredInProvisioningWorkingDay());
    assertNull(result.getActualInvoiceDate());
    assertNull(result.getDeliveryPeriod());
    assertNull(result.getVehicleRegDocumentSentDate());
    assertNull(result.getPdi());
    assertNull(result.getConfirmedProductionDate());
  }

  @Test
  void should_getAllDates_whenInputDatesAreEmpty() {
    // given
    Afab afab = Afab.builder()
                    .notAmendable(StringUtils.EMPTY)
                    .factoryDeliveryStartDate(StringUtils.EMPTY)
                    .totalDeliveredInProvisioningWorkingDay(StringUtils.EMPTY)
                    .latestCreationInvoiceDate(StringUtils.EMPTY)
                    .deliveryPeriod(StringUtils.EMPTY)
                    .vehicleRegDocumentSentDate(StringUtils.EMPTY)
                    .takeoverDate(StringUtils.EMPTY)
                    .build();
    VanDCDataDto vanDCDataDto = VanDCDataDto.builder()
                                            .confirmedProductionDate(StringUtils.EMPTY)
                                            .afab(afab)
                                            .build();

    // when
    VanDcReplicationHelper result = VanDcReplicationHelper.create(vanDCDataDto);

    // then
    assertNull(result.getNotAmendable());
    assertNull(result.getFactoryDeliveryStartDate());
    assertNull(result.getTotalDeliveredInProvisioningWorkingDay());
    assertNull(result.getActualInvoiceDate());
    assertNull(result.getDeliveryPeriod());
    assertNull(result.getVehicleRegDocumentSentDate());
    assertNull(result.getPdi());
    assertNull(result.getConfirmedProductionDate());
  }

  private static TransportCostData getTransportCostDataFor(String number, String cost) {
    return TransportCostData.builder()
                            .nettoCostType(number)
                            .nettoCost(StringUtils.SPACE + cost + StringUtils.SPACE)
                            .build();
  }

  private static OrderConfigEquipment getOrderConfigEquipmentFor(String number) {
    return OrderConfigEquipment.builder()
                               .code(number)
                               .build();
  }

  private static VanDCDataDto getVanDCDataDtoFor(Afab afab) {
    return VanDCDataDto
        .builder()
        .afab(afab)
        .build();
  }

  private static Stream<Arguments> provideAssignmentCountry() {
    return Stream.of(
        Arguments.of("513", "513"),
        Arguments.of("", "080"),
        Arguments.of("512", "080"),
        Arguments.of("200", "080"),
        Arguments.of("aaa", "aaa")

    );
  }
}
