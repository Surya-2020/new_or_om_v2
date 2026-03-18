package com.mercedesbenz.om.common.util.replication.option;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Order;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ApprovedConfigurationApplierTest {

  private static final String COMMISSION_NUMBER = "123";

  @Test
  void should_execute_whenOrderApprovedConfigHasColour() {
    // given
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments = List
        .of(getColorOption());
    Order order = getOrder(vehicleConfigurationEquipments);
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, emptyList());

    // when
    Order result = new ApprovedConfigurationApplier().execute(task);

    // then
    assertEquals(order, result);
    assertEquals(result.getApprovedOptions(), result.getOptions());
  }

  @Test
  void should_execute_whenNeitherApprovedConfigNorVehicleConfigHaveColour() {
    // given
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments = List.of(
        VehicleConfigurationEquipmentDto.builder()
                                        .codeType("1")
                                        .code("123")
                                        .build());
    Order order = getOrder(vehicleConfigurationEquipments);
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, emptyList());

    // when
    Order result = new ApprovedConfigurationApplier().execute(task);

    // then
    assertEquals(order, result);
    assertEquals(result.getApprovedOptions(), result.getOptions());
  }

  @Test
  void should_alwaysExecuteNextAfterDone() {
    // given
    OrderVehicleConfigurationUpdater updater = mock(OrderVehicleConfigurationUpdater.class);
    Order order = getOrder(emptyList());
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, emptyList());
    when(updater.execute(any())).thenReturn(order);

    // when
    Order result = OrderVehicleConfigurationUpdater.get(new ApprovedConfigurationApplier(), updater)
                                                   .execute(task);

    // then
    assertEquals(order, result);
    verify(updater).execute(task);
  }

  private static VehicleConfigurationEquipmentDto getColorOption() {
    return VehicleConfigurationEquipmentDto.builder()
                                           .codeType("2")
                                           .code("123")
                                           .build();
  }


  private static Order getOrder(
      List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments) {
    return Order.builder()
                .number(COMMISSION_NUMBER)
                .approvedConfig(getVehicleConfiguration(vehicleConfigurationEquipments))
                .vehicleConfiguration(VehicleConfiguration
                    .builder()
                    .vehicleConfigurationEquipments(new ArrayList<>())
                    .build())
                .build();
  }

  private static VehicleConfiguration getVehicleConfiguration(
      List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments) {
    return VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(vehicleConfigurationEquipments)
        .build();
  }
}
