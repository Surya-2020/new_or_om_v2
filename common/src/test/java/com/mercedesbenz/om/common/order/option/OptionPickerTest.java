package com.mercedesbenz.om.common.order.option;

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import java.util.List;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

class OptionPickerTest {

  @Test
  void should_filterTransportationOptions() {
    // given
    VehicleConfigurationEquipmentDto transportOptionOne =
        getVehicleConfigurationEquipment("1", "t1", "9");
    VehicleConfigurationEquipmentDto transportOptionTwo =
        getVehicleConfigurationEquipment("1", "t2", "9");
    List<VehicleConfigurationEquipmentDto> input = List.of(
        getVehicleConfigurationEquipment("2", "9999"),
        getVehicleConfigurationEquipment("K", "1234"),
        getVehicleConfigurationEquipment("1", "1234"),
        transportOptionOne,
        transportOptionTwo,
        getVehicleConfigurationEquipment("1", "678")
    );

    // when
    List<VehicleConfigurationEquipmentDto> result = OptionPicker.filterTransportationOptions(input);

    // then
    assertEquals(2, result.size());
    assertThat(result).containsExactly(transportOptionOne, transportOptionTwo);
  }

  @Test
  void should_getReturnOption() {
    // given
    VehicleConfigurationEquipmentDto returnOption =
        getVehicleConfigurationEquipment("1", "B61R", "6");
    List<VehicleConfigurationEquipmentDto> input = List.of(
        getVehicleConfigurationEquipment("2", "9999"),
        getVehicleConfigurationEquipment("K", "1234"),
        getVehicleConfigurationEquipment("1", "1234"),
        returnOption,
        getVehicleConfigurationEquipment("1", "678")
    );

    // when
    Optional<VehicleConfigurationEquipmentDto> result = OptionPicker
        .filterReturnOptionCode(input);

    // then
    assertTrue(result.isPresent());
    assertEquals(returnOption, result.get());
  }

  @Test
  void should_filterColorCode_whenDoesNotStartWithMbPrefix() {
    // given
    List<VehicleConfigurationEquipmentDto> input = List.of(
        getVehicleConfigurationEquipment("2", "9999"),
        getVehicleConfigurationEquipment("K", "1234"),
        getVehicleConfigurationEquipment("1", "1234"),
        getVehicleConfigurationEquipment("1", "456", "is"),
        getVehicleConfigurationEquipment("1", "678")
    );
    // when
    String result = OptionPicker.filterColorCode(input);
    // then
    assertEquals("9999", result);
  }

  @Test
  void should_filterColorCode_whenStartsWithMbPrefix() {
    // given
    List<VehicleConfigurationEquipmentDto> input = List.of(
        getVehicleConfigurationEquipment("2", "MB 9999"),
        getVehicleConfigurationEquipment("K", "1234"),
        getVehicleConfigurationEquipment("1", "1234"),
        getVehicleConfigurationEquipment("1", "456", "is"),
        getVehicleConfigurationEquipment("1", "678")
    );
    // when
    String result = OptionPicker.filterColorCode(input);
    // then
    assertEquals("9999", result);
  }

  @Test
  void should_getBlankColorCode_whenInputEmpty() {
    // given
    List<VehicleConfigurationEquipmentDto> input = emptyList();
    // when
    String result = OptionPicker.filterColorCode(input);
    // then
    assertEquals(StringUtils.EMPTY, result);
  }

  @Test
  void should_filterOptionCodes() {
    // given
    List<VehicleConfigurationEquipmentDto> input = List.of(
        getVehicleConfigurationEquipment("2", "1234"),
        getVehicleConfigurationEquipment("K", "1234"),
        getVehicleConfigurationEquipment("1", "1234"),
        getVehicleConfigurationEquipment("1", "456", "is"),
        getVehicleConfigurationEquipment("1", "678")
    );
    // when
    List<String> result = OptionPicker.filterOptionCodes(input);
    // then
    assertEquals(1, result.size());
    assertEquals("678", result.get(0));
  }


  @Test
  void should_getEmptyOptionCodes_whenInputIsEmpty() {
    // given
    List<VehicleConfigurationEquipmentDto> input = emptyList();
    // when
    List<String> result = OptionPicker.filterOptionCodes(input);
    // then
    assertEquals(0, result.size());
  }

  @Test
  void should_getEmptyCustomerOptionCodes_whenInputIsEmpty() {
    // given
    List<VehicleConfigurationEquipmentDto> input = emptyList();
    // when
    List<String> result = OptionPicker.filterCustomerOptionCodes(input);
    // then
    assertEquals(0, result.size());
  }

  @Test
  void should_filterCustomerOptionCodes() {
    // given
    List<VehicleConfigurationEquipmentDto> input = List.of(
        getVehicleConfigurationEquipment("2", "1234"),
        getVehicleConfigurationEquipment("K", "1234"),
        getVehicleConfigurationEquipment("1", "1234"),
        getVehicleConfigurationEquipment("K", "456")
    );
    // when
    List<String> result = OptionPicker.filterCustomerOptionCodes(input);
    // then
    assertEquals(1, result.size());
    assertEquals("1234", result.get(0));
  }

  @Test
  void should_filterVisibleCodes() {
    // given
    List<VehicleConfigurationEquipmentDto> input = List.of(
            getHiddenVisibleVehicleConfigurationEquipment("A", false),
            getHiddenVisibleVehicleConfigurationEquipment("B", true),
            getHiddenVisibleVehicleConfigurationEquipment("C", false),
            getHiddenVisibleVehicleConfigurationEquipment("D", true)
    );
    // when
    List<VehicleConfigurationEquipmentDto> result = OptionPicker.filterVisibleCodes(input);
    // then
    assertEquals(2, result.size());
    assertEquals("A", result.get(0).getCode());
    assertEquals("C", result.get(1).getCode());
  }

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipment(String codeType,
      String code) {
    return getVehicleConfigurationEquipment(codeType, code, null);
  }

  private static VehicleConfigurationEquipmentDto getHiddenVisibleVehicleConfigurationEquipment(String code, boolean hidden) {
    return VehicleConfigurationEquipmentDto.builder()
            .code(code)
            .hidden(hidden)
            .build();
  }

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipment(String codeType,
      String code,
      String legacyCodeType) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .codeType(codeType)
                                           .code(code)
                                           .legacyCodeType(legacyCodeType)
                                           .build();
  }
}
