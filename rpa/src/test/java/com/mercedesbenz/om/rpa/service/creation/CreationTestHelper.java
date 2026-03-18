package com.mercedesbenz.om.rpa.service.creation;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.FrameContract;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

public class CreationTestHelper {

  public static List<ZwangsVerbindungDto> getZwangsVerbindungListFor(String offerNumber) {
    return List.of(
        ZwangsVerbindungDto.builder()
                           .offerDate(LocalDate.now())
                           .offerNumber(offerNumber)
                           .abhPriceExc(2.0)
                           .regieprice(4.0)
                           .purchaseNumber("pu")
                           .build()
    );
  }

  public static List<AbhOrderCreationDto> getAbhOrderCreationList() {
    return List.of(AbhOrderCreationDto.builder()
                                      .primeContractorShipType("shipType")
                                      .vehicleBodyTypeKey("bodyTypeKey")
                                      .vehicleBodyTypeName("vehicleBodyName")
                                      .releaseNumber("releaseNumber")
                                      .releaseDate(ZonedDateTime.now())
                                      .moddingCenterOfGravity(1)
                                      .validityTime(LocalDate.now())
                                      .abhName("abhName")
                                      .partnerStatus("partnerSTatus")
                                      .abhNumber("abhNumber")
                                      .processId("processId")
                                      .moddingTime(1)
                                      .subject("subject")
                                      .offerDate(ZonedDateTime.now())
                                      .warranty(1)
                                      .build());
  }

  public static List<FrameContract> getFrameContractList() {
    return List.of(
        FrameContract.builder()
                     .validFrom(LocalDate.now())
                     .build());
  }

  public static VehicleConfiguration getVehicleConfiguration() {
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipment = List
        .of(getVehicleConfigurationEquipment());
    return VehicleConfiguration.builder()
                               .vehicleConfigurationEquipments(vehicleConfigurationEquipment)
                               .build();
  }

  public static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipment() {
    return VehicleConfigurationEquipmentDto.builder()
                                           .code("4444")
                                           .codeType("2")
                                           .build();
  }

  public static Brand getBrandFor(String name) {
    return Brand.builder()
                .id(1L)
                .legalName("legalName")
                .name(name)
                .customerNumber("customerNumber")
                .quantityDiscountNumber("2")
                .build();
  }

  public static Order getOrderFor(Brand brand, VehicleConfiguration vehicleConfiguration) {
    OrderStatus status = OrderStatus.builder()
                                    .build();
    DeliveryLocation deliverLocation = DeliveryLocation.builder()
                                                       .name("deliverLocationName")
                                                       .tosKey("tosKey")
                                                       .build();
    Order order = Order.builder()
                       .id(1L)
                       .belnr(55L)
                       .netVehiclePrice(BigDecimal.TEN)
                       .requestedDeliveryDateFrom(LocalDate.parse("2024-03-07"))
                       .requestedDeliveryDateTo(LocalDate.parse("2024-05-07"))
                       .deliveryLocation(deliverLocation)
                       .stockVehicleNumber("stockVehicleNumber")
                       .number("4643634")
                       .externalReferenceNumber("externalReferenceNumber")
                       .baumuster("463646")
                       .consumingMarket("fsfa")
                       .deltaWeight(2.00)
                       .brand(brand)
                       .vehicleConfiguration(vehicleConfiguration)
                       .status(status)
                       .portfolioId(99L)
                       .abhRelevant(true)
                       .build();
    order.setCreatedDate(ZonedDateTime.now());
    return order;
  }

  private CreationTestHelper() {
  }
}
