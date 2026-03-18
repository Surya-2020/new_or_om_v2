package com.mercedesbenz.om.common.util.replication.option;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.TechnicalConfigurationDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.MasterDataService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VehicleConfigProviderTest {

  @Mock
  private CcsService ccsService;
  @Mock
  private MasterDataService masterDataService;

  @Test
  void should_getConfiguration() {
    // given
    String dateString = "2024-04-12";
    Brand brand = getBrandFor("TM");
    Order order = getOrderFor(getVehicleContractsFor(LocalDate.parse(dateString)), brand);
    VehicleConfigDto expected = getVehicleConfig();
    //when(ccsService.getVehicleConfig(any(), any(), any(), any(), any())).thenReturn(expected);
    when(ccsService.getVehicleConfig(any(), any(), any())).thenReturn(expected);

    // when
    VehicleConfigDto result = new VehicleConfigProvider(ccsService).getConfiguration(order);

    // then
//    assertEquals(expected, result);
   /* verify(ccsService).getVehicleConfig(
        "baumuster_nst",
        "0-456",
        dateString,
        dateString,
        "en_TM-TM"
    );*/
    assertEquals(expected, result);
    verify(ccsService).getVehicleConfig(
            "en_TM-TM__baumuster_nst__0-456",
            dateString,
            dateString
        );
  }

  @Test
  void should_getConfigurationForCesar() {
    // given
    String dateString = "2024-04-12";
    Brand brand = getBrandFor("TM");
    Order order = getOrderFor(getVehicleContractsFor(LocalDate.parse(dateString)), brand);
    VehicleConfigDto expected = getVehicleConfig();
    when(ccsService.getVehicleConfig(any(), any(), any())).thenReturn(expected);
    when(masterDataService.findByDealNumber(any())).thenReturn(getMasterData());

    // when
    VehicleConfigDto result = new VehicleConfigProvider(ccsService)
        .getConfigurationForCesar(order, masterDataService);

    // then
    assertEquals(expected, result);
    verify(ccsService).getVehicleConfig(
    		"TM__baumuster_nst__0-456",
        "2024-01-01",
        "2024-02-01"
    );
  }

  private static MasterData getMasterData() {
    return MasterData.builder()
                     .configurationDate(LocalDate.of(2024, 1, 1))
                     .pricingDate(LocalDate.of(2024, 2, 1))
                     .build();
  }

  private static VehicleConfigDto getVehicleConfig() {
    return VehicleConfigDto.builder()
                           .build();
  }

  private static TechnicalConfigurationDto getTechnicalConfiguration() {
    return TechnicalConfigurationDto.builder()
                                    .configurationId("0-502-805-A49-A54-AR1-ZM4_2-9147_D-DUP0")
                                    .build();
  }

  private static VehicleContracts getVehicleContractsFor(LocalDate now) {
    return VehicleContracts.builder()
                           .requestedDeliveryDateFrom(now)
                           .build();
  }

  private static Brand getBrandFor(String targetMarket) {
    return Brand.builder()
                .targetMarket(targetMarket)
                .organization(orgMock())
                .build();
  }
  
  private static Organization orgMock()
  {
	  return Organization.builder().organizationLevel(OrganizationLevel.DE).id(1L).build(); 
  }

  private static Order getOrderFor(VehicleContracts vehicleContracts, Brand brand) {
    return Order.builder()
                .vehicleContracts(vehicleContracts)
                .brand(brand)
                .baumuster("baumuster")
                .nst("nst")
                .vehicleConfiguration(getVehicleConfiguration())
                .build();
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments = List
        .of(getVehicleConfigurationEquipmentDto());
    return VehicleConfiguration.builder()
                               .vehicleConfigurationEquipments(vehicleConfigurationEquipments)
                               .build();
  }

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipmentDto() {
    return VehicleConfigurationEquipmentDto.builder()
                                           .code("456")
                                           .codeType("0")
                                           .build();
  }
}

