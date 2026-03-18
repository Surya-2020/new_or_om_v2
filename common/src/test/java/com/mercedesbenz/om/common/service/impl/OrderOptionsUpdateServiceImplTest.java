package com.mercedesbenz.om.common.service.impl;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.rpa.AfabDataReplicationDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.exception.DataValidationException;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.DcReplicationObtainedOptions;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderOptionsUpdateServiceImplTest {

  @Mock
  private SteeringCodeService steeringCodeService;
  @Mock
  private CcsService ccsService;
  @InjectMocks
  private OrderOptionsUpdateServiceImpl orderOptionsUpdateService;

  private static VehicleConfigDto getVehicleConfig() {
    return VehicleConfigDto.builder()
                           .vehicleComponents(Collections.emptyList())
                           .componentCategories(Collections.emptyList())
                           .build();
  }

  private static Order getOrderFor(String commissionNumber) {
    return Order.builder()
                .number(commissionNumber)
                .vehicleConfiguration(getVehicleConfiguration())
                .approvedConfig(getVehicleConfiguration())
                .vehicleContracts(getVehicleContracts())
                .initConfig(getVehicleConfigWithColor())
                .brand(getBrand())
                .build();
  }

  private static VehicleConfiguration getVehicleConfigWithColor() {
    VehicleConfigurationEquipmentDto color = VehicleConfigurationEquipmentDto.builder()
                                                                             .codeType("2")
                                                                             .code("1234")
                                                                             .build();
    return VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(List.of(color))
        .build();
  }

  private static Brand getBrand() {
    return Brand.builder()
                .targetMarket("targetMarket")
                .build();
  }

  private static VehicleContracts getVehicleContracts() {
    return VehicleContracts.builder()
                           .requestedDeliveryDateFrom(LocalDate.now())
                           .build();
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    return VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(List.of(getVehicleConfigurationEquipment()))
        .build();
  }

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipment() {
    return VehicleConfigurationEquipmentDto
        .builder()
        .code("987")
        .build();
  }

  @Test
  void should_executeUpdateOptionsForDcReceivedCodes_whenColorExists() {
    // given
    String commissionNumber = "comNum";
    Order order = getOrderFor(commissionNumber);
    List<String> codes = List.of("1", "2");
    DcReplicationObtainedOptions dcReplicationObtainedOptions =
        mock(DcReplicationObtainedOptions.class);
    when(dcReplicationObtainedOptions.getOptionCodes()).thenReturn(codes);
    when(dcReplicationObtainedOptions.getColor()).thenReturn(Optional.of("1234"));
//    when(ccsService.getVehicleConfig(any(), any(), any(), any(), any()))
//        .thenReturn(getVehicleConfig());
    when(ccsService.getVehicleConfig(any(), any(), any()))
    .thenReturn(getVehicleConfig());

    // when
    orderOptionsUpdateService.updateOptions(order, dcReplicationObtainedOptions);

    // then
    verify(steeringCodeService, times(3)).isSteeringCode(any());
//    verify(ccsService).getVehicleConfig(any(), any(), any(), any(), any());
    verify(ccsService).getVehicleConfig(any(), any(), any());
  }

  @Test
  void should_executeUpdateOptionsForDcReceivedCodes_whenColorIsMissing() {
    // given
    String commissionNumber = "comNum";
    Order order = getOrderFor(commissionNumber);
    List<String> codes = List.of("1", "2");
    DcReplicationObtainedOptions dcReplicationObtainedOptions =
        mock(DcReplicationObtainedOptions.class);
    when(dcReplicationObtainedOptions.getOptionCodes()).thenReturn(codes);
    when(dcReplicationObtainedOptions.getColor()).thenReturn(Optional.empty());

    // when then
    DataValidationException result = assertThrows(DataValidationException.class,
        () -> orderOptionsUpdateService.updateOptions(order, dcReplicationObtainedOptions));
    assertEquals("Stopping processing - missing mandatory field(s) `Color is missing`",
        result.getMessage());
    verify(steeringCodeService, never()).isSteeringCode(any());
  //  verify(ccsService, never()).getVehicleConfig(any(), any(), any(), any(), any());
    verify(ccsService, never()).getVehicleConfig(any(), any(), any());
  }

  @Test
  void should_executeUpdateOptionsForAfabRetrievedCodes() {
    // given
    String commissionNumber = "comNum";
    Order order = getOrderFor(commissionNumber);
    List<String> afabCodes = List.of("1", "2");
    AfabDataReplicationDto dcReplicationObtainedOptions =
        mock(AfabDataReplicationDto.class);
    when(dcReplicationObtainedOptions.getCodes()).thenReturn(afabCodes);
//    when(ccsService.getVehicleConfig(any(), any(), any(), any(), any()))
//        .thenReturn(getVehicleConfig());
    when(ccsService.getVehicleConfig(any(), any(), any()))
    .thenReturn(getVehicleConfig());
    when(ccsService.getVehicleConfig(any(), any(), any()))
    .thenReturn(getVehicleConfig());

    // when
    orderOptionsUpdateService.updateOptions(order, dcReplicationObtainedOptions);

    // then
    verify(steeringCodeService, times(3)).isSteeringCode(any());
    //verify(ccsService).getVehicleConfig(any(), any(), any(), any(), any());
    verify(ccsService).getVehicleConfig(any(), any(), any());
  }

}
