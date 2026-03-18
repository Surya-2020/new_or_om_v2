package com.mercedesbenz.om.common.util.replication.option;

import static org.assertj.core.api.Assertions.assertThat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.exception.DataValidationException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ColorUpdaterTest {

  private static VehicleConfigurationEquipmentDto getColorEquipment(String number) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .code(number)
                                           .codeType("2")
                                           .build();
  }

  @Test
  void should_execute_whenGivenTaskIsIsAnyOptionUpdateTaskAndHasColor() {
    // given
    TestLoggingHelper testLoggingHelper = TestLoggingHelper.create(ColorUpdater.class);
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments = List.of(
        getColorEquipment("4321"));
    AfabOrderOptionUpdateTask task = new AfabOrderOptionUpdateTask(
        getOrder(vehicleConfigurationEquipments), List.of("123", "456"));

    // when
    new ColorUpdater().execute(task);

    // then
    testLoggingHelper.contains("Color already exists in config");
    assertNotNull(task);
  }

  @Test
  void should_execute_whenGivenTaskIsAnyOptionUpdateTaskAndDoesNotHaveColor() {
    // given
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments = new ArrayList<>();
    VehicleConfigurationEquipmentDto color = getColorEquipment("4321");
    List<VehicleConfigurationEquipmentDto> initConfigList = new ArrayList<>();
    initConfigList.add(color);
    Order order = getOrder(vehicleConfigurationEquipments);
    order.setInitConfig(VehicleConfiguration.builder()
                                            .vehicleConfigurationEquipments(initConfigList)
                                            .build());
    AfabOrderOptionUpdateTask task = new AfabOrderOptionUpdateTask(
        order, List.of("123", "456"));

    // when
    Order result = new ColorUpdater().execute(task);

    // then
    assertThat(result.getOptions()).contains(color);
  }

  @Test
  void should_execute_whenGivenTaskIsAnyOptionUpdateTaskAndDoesNotHaveColorAlsoInInitConfig() {
    // given
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments = List.of();
    List<VehicleConfigurationEquipmentDto> initConfigList = new ArrayList<>();
    Order order = getOrder(vehicleConfigurationEquipments);
    order.setInitConfig(VehicleConfiguration.builder()
                                            .vehicleConfigurationEquipments(initConfigList)
                                            .build());
    AfabOrderOptionUpdateTask task = new AfabOrderOptionUpdateTask(
        order, List.of("123", "456"));

    // when then
    DataValidationException result = assertThrows(DataValidationException.class,
        () -> new ColorUpdater().execute(task));
    assertEquals("Stopping processing - missing mandatory field(s) `Color is missing`",
        result.getMessage());
  }

  @Test
  void should_execute_whenCurrentConfigDoesNotHaveColor() {
    // given
    VandcOrderOptionUpdateTask task = new VandcOrderOptionUpdateTask(
        getOrder(new ArrayList<>()), List.of("123", "456"), "1234");

    // when
    new ColorUpdater().execute(task);

    // then
    assertThat(task.getAddedOptions())
        .map(VehicleConfigurationEquipmentDto::getCode)
        .containsOnly("1234");

  }

  @Test
  void should_execute_whenCurrentConfigHaveMatchingColor() {
    // given
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments = List.of(
        getColorEquipment("1234"));
    OptionUpdateTask task = new VandcOrderOptionUpdateTask(
        getOrder(vehicleConfigurationEquipments), List.of("123", "456"),
        "1234");

    // when
    new ColorUpdater().execute(task);

    // then
    assertThat(task.getAddedOptions()).isEmpty();
    assertThat(task.getRemovedOptions()).isEmpty();
  }

  @Test
  void should_execute_whenCurrentConfigHaveNotMatchingColor() {
    // given
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments = List.of(
        getColorEquipment("4321"));
    OptionUpdateTask task = new VandcOrderOptionUpdateTask(
        getOrder(vehicleConfigurationEquipments), List.of("123", "456"), "1234");

    // when
    new ColorUpdater().execute(task);

    // then
    assertThat(task.getAddedOptions())
        .map(VehicleConfigurationEquipmentDto::getCode)
        .containsOnly("1234");
    assertThat(task.getRemovedOptions())
        .map(VehicleConfigurationEquipmentDto::getCode)
        .containsOnly("4321");
  }

  private Order getOrder(List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments) {
    VehicleConfiguration vehicleConfiguration = VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(vehicleConfigurationEquipments)
        .build();
    return Order.builder()
                .vehicleConfiguration(vehicleConfiguration)
                .build();
  }
}
