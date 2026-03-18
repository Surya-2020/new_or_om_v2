package com.mercedesbenz.om.common.util.replication.option;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AddedOptionsDeterminantTest {

  private static final String COMMISSION_NUMBER = "123";
  @Mock
  private SteeringCodeService steeringCodeService;

  @Test
  void should_execute_whenThereIsNoOptionsToAdd() {
    // given
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, List.of("123", "456"));

    // when
    Order result = new AddedOptionsDeterminant(steeringCodeService).execute(task);

    // then
    assertEquals(order, result);
    assertTrue(result.getAddedOptions()
                     .isEmpty());
    assertEquals(result.getApprovedOptions(), result.getOptions());
    verify(steeringCodeService, never()).isSteeringCode(any());
  }

  @Test
  void should_execute_whenThereIsOptionToAdd() {
    // given
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order,
        List.of("123", "456", "789", "098"));
    when(steeringCodeService.isSteeringCode("789")).thenReturn(false);
    when(steeringCodeService.isSteeringCode("098")).thenReturn(true);

    // when
    Order result = new AddedOptionsDeterminant(steeringCodeService).execute(task);

    // then
    assertEquals(order, result);
    assertThat(task.getAddedOptions()).map(VehicleConfigurationEquipmentDto::getCode)
                                      .containsOnly("789");
    assertThat(task.getAddedOptions()).map(VehicleConfigurationEquipmentDto::getCodeType)
                                      .containsOnly("0");
    verify(steeringCodeService, times(2)).isSteeringCode(any());
  }

  @Test
  void should_executeNext_whenCodesWereAdded() {
    // given
    OrderVehicleConfigurationUpdater updater = mock(OrderVehicleConfigurationUpdater.class);
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order,
        List.of("123", "456", "789", "098"));
    when(steeringCodeService.isSteeringCode("789")).thenReturn(false);
    when(steeringCodeService.isSteeringCode("098")).thenReturn(true);
    when(updater.execute(any())).thenReturn(order);

    // when
    Order result = OrderVehicleConfigurationUpdater
        .get(new AddedOptionsDeterminant(steeringCodeService), updater)
        .execute(task);

    // then
    assertEquals(order, result);
    verify(updater).execute(task);
  }

  private static Order getOrder() {
    return Order.builder()
                .number(COMMISSION_NUMBER)
                .approvedConfig(getVehicleConfiguration())
                .vehicleConfiguration(getVehicleConfiguration())
                .build();
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments = new ArrayList<>();
    vehicleConfigurationEquipments.add(getVehicleConfigurationEquipment("1", "123"));
    vehicleConfigurationEquipments.add(getVehicleConfigurationEquipment("1", "456"));
    return VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(vehicleConfigurationEquipments)
        .build();
  }

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipment(String codeType,
      String code) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .codeType(codeType)
                                           .code(code)
                                           .build();
  }
}
