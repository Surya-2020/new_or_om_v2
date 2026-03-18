package com.mercedesbenz.om.dc.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mercedesbenz.om.common.dto.ConfigurationInfo;
import com.mercedesbenz.om.common.dto.DistributionInfo;
import com.mercedesbenz.om.common.dto.PricingData;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.cesar.OrderInfo;
import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.cesar.OrderResponse;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.repository.DeliveryLocationRepository;
import com.mercedesbenz.om.common.service.OrderOptionsUpdateService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.dc.replication.CesarProcessHelper;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CesarProcessHelperTest {

  @Mock
  private OrderOptionsUpdateService orderOptionsUpdateService;
  @Mock
  private OrderService orderService;
  @Mock
  private DeliveryLocationRepository deliveryLocationRepository;

  @InjectMocks
  private CesarProcessHelper cesarProcessHelper;
  private static final long ID = 1L;
  private static final long BRAND_ID = 3L;

  @Test
  void updateOrderWithCesarReplicationDataTest() {
    // given
    var order = getOrder();
    var orderReplication = getOrderReplication();
    doNothing().when(orderOptionsUpdateService)
               .updateOptions(any(), any(OrderReplication.class));

    // when
    cesarProcessHelper.updateOrderWithCesarReplicationData(order, orderReplication);

    // then
    verify(orderOptionsUpdateService, times(1))
        .updateOptions(any(), any(OrderReplication.class));
  }

  @Test
  void setCesarResponseTest() {
    var order = getOrder();
    var orderResponse = getOrderResponse();
    var orderCaptor = forClass(Order.class);

    cesarProcessHelper.setCesarResponse(order, orderResponse);
    verify(orderService, times(1))
        .setStatusAndSave(orderCaptor.capture());
    assertEquals("400 Something went wrong", orderCaptor.getValue()
                                                        .getErrorReason());
  }

  private OrderReplication getOrderReplication() {
    return OrderReplication.builder()
                           .systemID("Test")
                           .countryPlant("080")
                           .orderInfo(getOrderInfo())
                           .distributionInfo(getDistributionInfo())
                           .pricingData(getPricingData())
                           .configurationInfo(getConfigurationInfo())
                           .build();
  }

  private static ConfigurationInfo getConfigurationInfo() {
    return ConfigurationInfo.builder()
                            .baumusterPrice(10d)
                            .build();
  }

  private static PricingData getPricingData() {
    return PricingData.builder()
                      .listPriceVehicle(5d)
                      .netPrice(50d)
                      .build();
  }

  private static DistributionInfo getDistributionInfo() {
    return DistributionInfo.builder()
                           .physicalLocation("DE")
                           .build();
  }

  private static OrderInfo getOrderInfo() {
    return OrderInfo.builder()
                    .primaryStatus("LFOC")
                    .shipToParty("Warehouse")
                    .weightOfAdditionalEquipment("10")
                    .factoryOrderStatus("factoryOrderStatus")
                    .build();
  }

  private OrderResponse getOrderResponse() {
    return OrderResponse.builder()
                        .orderInfo(com.mercedesbenz.om.common.dto.OrderInfo
                            .builder()
                            .errorCode("400")
                            .errorDescription("Something went wrong")
                            .build())
                        .build();
  }

  private Order getOrder() {
    return Order.builder()
                .id(ID)
                .number("number")
                .brand(getBrand())
                .deliveryDateQuota(LocalDate.now())
                .priceChange(true)
                .baumuster("90561244")
                .vehicleConfiguration(getVehicleConfiguration())
                .requestedDeliveryDateFrom(LocalDate.now())
                .requestedDeliveryDateTo(LocalDate.now())
                .build();
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    return VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(List.of(getVehicleConfigurationEquipmentDto()))
        .build();
  }

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipmentDto() {
    return VehicleConfigurationEquipmentDto.builder()
                                           .code("E5S")
                                           .codeType("0")
                                           .priceInformation(getPriceInformationDto())
                                           .build();
  }

  private static PriceInformationDto getPriceInformationDto() {
    return PriceInformationDto.builder()
                              .netPrice(10d)
                              .build();
  }

  private Brand getBrand() {
    return Brand.builder()
                .id(BRAND_ID)
                .build();
  }
}
