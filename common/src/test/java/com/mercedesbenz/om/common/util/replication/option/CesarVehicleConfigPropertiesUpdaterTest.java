package com.mercedesbenz.om.common.util.replication.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.ConfigurationInfo;
import com.mercedesbenz.om.common.dto.Options;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.service.MasterDataService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CesarVehicleConfigPropertiesUpdaterTest {

  private static final String COMMISSION_NUMBER = "123";
  private static final String BRAND_NAME = "TEST";

  @Test
  void should_execute_whenThereIsNoOptionsToDelete() {
    // given
    OrderReplication cesarReplicationDto = getOrderReplication();
    VehicleConfigProvider vehicleConfigProvider = mock(VehicleConfigProvider.class);
    MasterDataService masterDataService = mock(MasterDataService.class);
    VehicleConfigDto vehicleConfig = getVehicleConfig();
    Order order = getOrder();
   
    OptionUpdateTask task = new CesarOptionUpdaterTask(order, List.of("123", "456", "789"),
        cesarReplicationDto, masterDataService);
    when(vehicleConfigProvider.getConfigurationForCesar(order, masterDataService))
        .thenReturn(vehicleConfig);

    // when
    Order result = new CesarVehicleConfigPropertiesUpdater(vehicleConfigProvider).execute(task);

    // then
    assertNotNull(result);
    assertEquals(order, result);
    verify(vehicleConfigProvider).getConfigurationForCesar(order, masterDataService);
  }

  private static VehicleConfigDto getVehicleConfig() {
    return VehicleConfigDto.builder()
                           .vehicleComponents(List.of(
                               SelectableOptionCodeDto.builder()
                                                      .code("333")
                                                      .build()))
                           .build();
  }

  private static OrderReplication getOrderReplication() {
    return OrderReplication.builder()
                           .configurationInfo(
                               getConfigurationInfo())
                           .build();
  }

  private static ConfigurationInfo getConfigurationInfo() {
    Options o1 = Options.builder()
                        .optionCode("333")
                        .optionCodePrice(9.0)
                        .build();
    Options o2 = Options.builder()
                        .optionCode("123")
                        .optionCodeType("D")
                        .build();
    return ConfigurationInfo.builder()
                            .options(List.of(o1, o2))
                            .build();
  }

  private static Order getOrder() {
    return getOrderFor(Brand.builder()
                            .name(BRAND_NAME)
                            .organization(Organization.builder().organizationLevel(OrganizationLevel.GB).sellingOrganizationLevel("MOC Direct Sales").build() )
                            .build());
  }

  private static Order getOrderFor(Brand brand) {
    return Order.builder()
                .number(COMMISSION_NUMBER)
                .brand(brand)
                .approvedConfig(getVehicleConfiguration())
                .vehicleConfiguration(getVehicleConfiguration())
                .addedOptions(List.of(getVehicleConfigurationEquipment("333", 9.0)))
                .baseVehiclePrice(BigDecimal.TEN)
                .totalVehiclePrice(33.0)
                .build();
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments = new ArrayList<>();
    vehicleConfigurationEquipments.add(getVehicleConfigurationEquipment("123", 9.0));
    vehicleConfigurationEquipments.add(getVehicleConfigurationEquipment("456", 4.0));
    return VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(vehicleConfigurationEquipments)
        .build();
  }

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipment(
      String code,
      Double netPrice
  ) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .codeType("1")
                                           .code(code)
                                           .priceInformation(getPriceInformationFor(netPrice))
                                           .build();
  }

  private static PriceInformationDto getPriceInformationFor(Double netPrice) {
    return PriceInformationDto.builder()
                              .netPrice(netPrice)
                              .currency("EUR")
                              .build();
  }
}
