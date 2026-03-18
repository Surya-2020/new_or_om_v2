package com.mercedesbenz.om.common.util.replication.option;

import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_CATEGORY_NAME;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.ComponentCategoryDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.entity.Order;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VehicleConfigurationEquipmentsPropertiesUpdaterTest {

  private static final String COMMISSION_NUMBER = "123";
  @Mock
  private VehicleConfigProvider vehicleConfigProvider;

  @Test
  void should_executeAndUpdateOptionsDetails() {
    // given
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, emptyList());
    when(vehicleConfigProvider.getConfiguration(order)).thenReturn(getVehicleConfig());

    // when
    Order result = new VehicleConfigurationEquipmentsPropertiesUpdater(vehicleConfigProvider)
        .execute(task);

    // then
    assertEquals(order, result);
    verify(vehicleConfigProvider).getConfiguration(order);
    assertResultOptions(result);
  }

  @Test
  void should_notExecuteNext() {
    // given
    OrderVehicleConfigurationUpdater updater = mock(OrderVehicleConfigurationUpdater.class);
    Order order = getOrder();
    OptionUpdateTask task = new AfabOrderOptionUpdateTask(order, List.of("123", "456"));

    // when
    Order result = OrderVehicleConfigurationUpdater
        .get(new VehicleConfigurationEquipmentsPropertiesUpdater(vehicleConfigProvider), updater)
        .execute(task);

    // then
    assertEquals(order, result);
    verify(updater, never()).execute(task);
  }

  private static void assertResultOptions(Order result) {
    List<VehicleConfigurationEquipmentDto> resultOptions = result.getOptions();
    assertThat(resultOptions)
        .filteredOn(vce -> StringUtils.equals("345", vce.getCode()))
        .contains(VehicleConfigurationEquipmentDto.builder()
                                                  .code("345")
                                                  .codeType("1")
                                                  .componentType(DEFAULT_CATEGORY_NAME)
                                                  .secondLevelCategoryName(DEFAULT_CATEGORY_NAME)
                                                  .build());
    assertThat(resultOptions)
        .filteredOn(vce -> StringUtils.equals("123", vce.getCode()))
        .contains(VehicleConfigurationEquipmentDto.builder()
                                                  .code("123")
                                                  .codeType("1")
                                                  .name("1")
                                                  .priceInformation(PriceInformationDto.builder()
                                                                                       .build())
                                                  .bodyMountingWeight(0.0)
                                                  .bodyMountingWeightType("kg")
                                                  .secondLevelCategoryName("cName")
                                                  .secondLevelCategorySortId(1)
                                                  .standard(true)
                                                  .selected(true)
                                                  .fixed(true)
                                                  .hidden(true)
                                                  .pseudoCode(true)
                                                  .rebatable(true)
                                                  .componentType("cat")
                                                  .secondLevelCategoryName("cName")
                                                  .build());
  }

  private static VehicleConfigDto getVehicleConfig() {
    return VehicleConfigDto.builder()
                           .componentCategories(getComponentCategories())
                           .vehicleComponents(getVehicleComponents())
                           .build();
  }

  private static List<SelectableOptionCodeDto> getVehicleComponents() {
    return List.of(
        SelectableOptionCodeDto.builder()
                               .code("123")
                               .priceInformation(getPriceInformation())
                               .name("1")
                               .standard(true)
                               .selected(true)
                               .fixed(true)
                               .hidden(true)
                               .pseudoCode(true)
                               .rebatable(true)
                               .build());
  }

  private static PriceInformationDto getPriceInformation() {
    return PriceInformationDto.builder()
                              .build();
  }

  private static List<ComponentCategoryDto> getComponentCategories() {
    return List.of(
        ComponentCategoryDto.builder()
                            .categoryName("cat")
                            .subcategories(List.of(
                                getComponentCategoryDto(List.of("1-123")),
                                getComponentCategoryDto(List.of("2-223"))))
                            .build());
  }

  private static ComponentCategoryDto getComponentCategoryDto(List<String> componentIds) {
    return ComponentCategoryDto.builder()
                               .categoryName("cName")
                               .categorySortId(1)
                               .componentIds(componentIds)
                               .build();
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
    vehicleConfigurationEquipments.add(getVehicleConfigurationEquipment("1", "345"));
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
