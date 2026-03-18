package com.mercedesbenz.om.common.util.replication.option;

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RemovedOptionsDeterminantTest {

  @Mock
  private SteeringCodeService steeringCodeService;

  private static final String COMMISSION_NUMBER = "123";
  private static final String NAME = "Tremonia";

  @Test
  void should_execute_whenThereIsNoOptionsToDelete() {
    // given
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, List.of("123", "456", "789"));

    // when
    Order result = new RemovedOptionsDeterminant(steeringCodeService).execute(task);

    // then
    assertEquals(order, result);
    assertTrue(task.getRemovedOptions()
                   .isEmpty());
  }

  @Test
  void should_execute_whenThereIsOptionToDelete() {
    // given
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, List.of("123"));

    // when
    Order result = new RemovedOptionsDeterminant(steeringCodeService).execute(task);

    // then
    assertEquals(order, result);
    assertThat(task.getRemovedOptions()).map(VehicleConfigurationEquipmentDto::getCode)
                                        .containsOnly("456", "789");
  }


  @Test
  void should_execute_whenThereIsOptionToDeleteAndBrandIsUk() {
    // given
    Order order = getOrderFor(getBrandFor(OrganizationLevel.GB));
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, List.of("123"));

    // when
    Order result = new RemovedOptionsDeterminant(steeringCodeService).execute(task);

    // then
    assertEquals(order, result);
    assertThat(task.getRemovedOptions()).map(VehicleConfigurationEquipmentDto::getCode)
                                        .containsOnly("456", "789");
  }

  @Test
  void should_alwaysExecuteNextAfterDone() {
    // given
    OrderVehicleConfigurationUpdater updater = mock(OrderVehicleConfigurationUpdater.class);
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, emptyList());
    when(updater.execute(any())).thenReturn(order);

    // when
    Order result = OrderVehicleConfigurationUpdater.get(
                                                       new RemovedOptionsDeterminant(steeringCodeService), updater)
                                                   .execute(task);

    // then
    assertEquals(order, result);
    verify(updater).execute(task);
  }

  @Test
  void should_ignore_whenCodesAreSteering() {
    //given
    Order order = getOrder();
    order.setApprovedConfig(getVehicleConfiguration());
    order.setVehicleConfiguration(getVehicleConfiguration());
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order,
        List.of("111", "222"));
    when(steeringCodeService.isSteeringCode("123")).thenReturn(true);
    when(steeringCodeService.isSteeringCode("456")).thenReturn(false);
    when(steeringCodeService.isSteeringCode("789")).thenReturn(true);

    //when
    RemovedOptionsDeterminant determinant = new RemovedOptionsDeterminant(steeringCodeService);
    Order result = determinant.execute(task);

    //then
    assertEquals(order, result);
  }

  private static Order getOrder() {
    return getOrderFor(getBrandFor(OrganizationLevel.DE));
  }

  private static Brand getBrandFor(OrganizationLevel organizationLevel) {
    return Brand.builder()
                .name(NAME)
                .organization(getOrganizationFor(organizationLevel))
                .build();
  }

  private static Organization getOrganizationFor(OrganizationLevel organizationLevel) {
    return Organization.builder()
                       .organizationLevel(organizationLevel)
                       .build();
  }

  private static Order getOrderFor(Brand brand) {
    return Order.builder()
                .number(COMMISSION_NUMBER)
                .brand(brand)
                .approvedConfig(getVehicleConfiguration())
                .vehicleConfiguration(getVehicleConfiguration())
                .build();
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments = new ArrayList<>();
    vehicleConfigurationEquipments.add(getVehicleConfigurationEquipment("1", "123"));
    vehicleConfigurationEquipments.add(getVehicleConfigurationEquipment("1", "456"));
    vehicleConfigurationEquipments.add(getVehicleConfigurationEquipment("1", "789"));
    vehicleConfigurationEquipments.add(getVehicleConfigurationEquipment("1", "1234"));
    vehicleConfigurationEquipments.add(getVehicleConfigurationEquipment("2", "9999"));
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
