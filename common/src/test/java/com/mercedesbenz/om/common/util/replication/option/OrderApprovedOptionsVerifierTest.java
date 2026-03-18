package com.mercedesbenz.om.common.util.replication.option;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Order;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderApprovedOptionsVerifierTest {

  private static final String COMMISSION_NUMBER = "123";

  @Test
  void should_execute_whenOrderApprovedConfigIsEmpty() {
    // given
    TestLoggingHelper testLoggingHelper = TestLoggingHelper
        .create(OrderApprovedOptionsVerifier.class);
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, emptyList());

    // when
    Order result = new OrderApprovedOptionsVerifier().execute(task);

    // then
    assertEquals(order, result);
    assertTrue(testLoggingHelper.contains(
        COMMISSION_NUMBER + " Order's options column is empty, skipping options update in db"));
  }

  @Test
  void should_execute_whenOrderApprovedConfigIsNotEmpty() {
    // given
    TestLoggingHelper testLoggingHelper = TestLoggingHelper
        .create(OrderApprovedOptionsVerifier.class);
    Order order = getOrder(getVehicleConfiguration());
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, List.of("1"));

    // when
    Order result = new OrderApprovedOptionsVerifier().execute(task);

    // then
    assertEquals(order, result);
    assertFalse(testLoggingHelper.contains(
        COMMISSION_NUMBER + " Order's options column is empty, skipping options update in db"));
  }

  @Test
  void should_execute_whenOrderApprovedConfigIsNotEmptyAndNextStepIsAvailable() {
    // given
    OrderVehicleConfigurationUpdater updater = mock(OrderVehicleConfigurationUpdater.class);
    Order order = getOrder(getVehicleConfiguration());
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, List.of("1"));
    when(updater.execute(any())).thenReturn(order);

    // when
    Order result = OrderVehicleConfigurationUpdater.get(new OrderApprovedOptionsVerifier(), updater)
                                                   .execute(task);

    // then
    assertEquals(order, result);
    verify(updater).execute(task);
  }

  @Test
  void should_execute_whenOrderApprovedConfigEmptyAndNextStepIsAvailable() {
    // given
    OrderVehicleConfigurationUpdater updater = mock(OrderVehicleConfigurationUpdater.class);
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, emptyList());
    when(updater.execute(any())).thenReturn(order);

    // when
    Order result = OrderVehicleConfigurationUpdater.get(new OrderApprovedOptionsVerifier(), updater)
                                                   .execute(task);

    // then
    assertEquals(order, result);
    verify(updater, never()).execute(task);
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    return VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(getVehicleConfigurationEquipments())
        .build();
  }

  private static List<VehicleConfigurationEquipmentDto> getVehicleConfigurationEquipments() {
    return List.of(getVehicleConfigurationEquipment());
  }

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipment() {
    return VehicleConfigurationEquipmentDto.builder()
                                           .build();
  }

  private static Order getOrder() {
    return getOrder(null);
  }

  private static Order getOrder(VehicleConfiguration vehicleConfiguration) {
    return Order.builder()
                .number(COMMISSION_NUMBER)
                .approvedConfig(vehicleConfiguration)
                .build();
  }
}
