package com.mercedesbenz.om.common.util.replication.option;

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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class ChangedOptionsApplierTest {

  private static final String COMMISSION_NUMBER = "123";
  private static final String BRAND_NAME = "TEST";

  private static Order getOrder() {
    return getOrderFor(Brand.builder()
                            .name(BRAND_NAME)
                            .build());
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
    return VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(vehicleConfigurationEquipments)
        .build();
  }

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipment(
      String codeType,
      String code
  ) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .codeType(codeType)
                                           .code(code)
                                           .build();
  }

  private static Organization getOrganizationFor(OrganizationLevel organizationLevel) {
    return Organization.builder()
                       .organizationLevel(organizationLevel)
                       .build();
  }

  private static Brand getUkBrand() {
    return Brand.builder()
                .organization(getOrganizationFor(OrganizationLevel.GB))
                .build();
  }

  private static VehicleConfigurationEquipmentDto getDealerFittedOption() {
    return VehicleConfigurationEquipmentDto.builder()
                                           .codeType("1")
                                           .code("555")
                                           .componentType("Extra Costs")
                                           .build();
  }

  @Test
  void should_execute_whenThereAreChangedOptions() {
    // given
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, List.of("123", "456"));
    VehicleConfigurationEquipmentDto added = getVehicleConfigurationEquipment("1", "789");
    List<VehicleConfigurationEquipmentDto> addedList = List.of(added);
    task.addAdded(addedList);
    VehicleConfigurationEquipmentDto removed = getVehicleConfigurationEquipment("1", "456");
    List<VehicleConfigurationEquipmentDto> removedList = List.of(removed);
    task.addRemoved(removedList);

    // when
    Order result = new ChangedOptionsApplier().execute(task);

    // then
    assertEquals(addedList, result.getAddedOptions());
    assertEquals(removedList, result.getRemovedOptions());
    assertThat(result.getOptions()).map(VehicleConfigurationEquipmentDto::getCode)
                                   .containsExactly("123", "789");
    assertThat(result.getOptions()).doesNotContain(removed);
  }

  @Test
  void should_execute_whenThereAreChangedOptionsAndBrandIsUk() {
    // given
    Order order = getOrderFor(getUkBrand());
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, List.of("123", "456"));
    VehicleConfigurationEquipmentDto added = getVehicleConfigurationEquipment("1", "789");
    VehicleConfigurationEquipmentDto fittedOption = getDealerFittedOption();
    List<VehicleConfigurationEquipmentDto> addedList = List.of(added);
    task.addAdded(addedList);
    VehicleConfigurationEquipmentDto removed = getVehicleConfigurationEquipment("1", "456");
    List<VehicleConfigurationEquipmentDto> removedList = List.of(removed, fittedOption);
    task.addRemoved(removedList);

    // when
    Order result = new ChangedOptionsApplier().execute(task);

    // then
    assertEquals(addedList, result.getAddedOptions());
    assertEquals(List.of(removed), result.getRemovedOptions());
    assertThat(result.getOptions()).map(VehicleConfigurationEquipmentDto::getCode)
                                   .containsExactly("123", "789");
    assertThat(result.getOptions()).doesNotContain(removed);
  }


  @Test
  void should_execute_whenThereAreNoChangedOptions() {
    // given
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, List.of("123", "456"));

    // when
    Order result = new ChangedOptionsApplier().execute(task);

    // then
    assertTrue(result.getAddedOptions()
                     .isEmpty());
    assertTrue(result.getRemovedOptions()
                     .isEmpty());
    assertThat(result.getOptions()).map(VehicleConfigurationEquipmentDto::getCode)
                                   .containsExactly("123", "456");
  }

  @Test
  void should_executeNext_whenCodesWereAdded() {
    // given
    OrderVehicleConfigurationUpdater updater = mock(OrderVehicleConfigurationUpdater.class);
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, Collections.emptyList());
    VehicleConfigurationEquipmentDto added = getVehicleConfigurationEquipment("1", "789");
    List<VehicleConfigurationEquipmentDto> addedList = List.of(added);
    task.addAdded(addedList);
    when(updater.execute(any())).thenReturn(order);

    // when
    Order result = OrderVehicleConfigurationUpdater
        .get(new ChangedOptionsApplier(), updater)
        .execute(task);

    // then
    assertEquals(order, result);
    verify(updater).execute(task);
  }
}
