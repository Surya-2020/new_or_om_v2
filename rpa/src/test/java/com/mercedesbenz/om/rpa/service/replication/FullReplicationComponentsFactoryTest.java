package com.mercedesbenz.om.rpa.service.replication;

import static com.mercedesbenz.om.common.util.OmConstants.BAUMUSTER_PREFIX_LEN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.rpa.AfabDataReplicationDto;
import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.service.DeliveryLocationService;
import com.mercedesbenz.om.common.service.OrderOptionsUpdateService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.rpa.manager.BaseManager;
import com.mercedesbenz.om.rpa.manager.ManagerProvider;
import com.mercedesbenz.om.rpa.script.Script;
import com.mercedesbenz.om.rpa.script.ScriptFactory;
import com.mercedesbenz.om.rpa.service.AfabInput;
import com.mercedesbenz.om.rpa.service.OrderTask;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FullReplicationComponentsFactoryTest {

  @Mock
  private ManagerProvider managerProvider;
  @Mock
  private DeliveryLocationService deliveryLocationService;
  @Mock
  private OrderService orderService;
  @Mock
  private OrderOptionsUpdateService orderOptionsUpdateService;
  @InjectMocks
  private FullReplicationComponentsFactory factory;

  @Test
  void should_createManager() {
    // given
    OrderTask task = OrderTask.of(null, null, null);
    BaseManager manager = mock(BaseManager.class);
    when(managerProvider.getReplicationManagerFor(task)).thenReturn(manager);

    // when
    BaseManager result = factory.createManager(task);

    // then
    assertNotNull(result);
    assertEquals(manager, result);
    verify(managerProvider).getReplicationManagerFor(task);
  }

  @Test
  void should_createScript() {
    // given
    Script<AfabDataReplicationDto> expected = ScriptFactory.getFullReplicationScript();
    // when
    Script<AfabDataReplicationDto> result = factory.createScript();
    // then
    assertNotNull(result);
    assertEquals(expected, result);
  }

  @Test
  void should_createInput() {
    // given
    String commissionNumber = "1234";
    Order order = Order.builder()
                       .number(commissionNumber)
                       .build();
    // when
    AfabInput result = factory.createInput(order);
    // then
    assertEquals(commissionNumber, result.getCommissionNumber());
    Map<String, Object> inputData = result.getInputData();
    assertEquals(1, inputData.size());
    assertEquals(commissionNumber, inputData.get("commissionNumber"));
  }

  @Test
  void should_checkIsFor() {
    // given
    OrderTask orderTask = OrderTask.of(null, AfabOrderQueue.builder()
                                                           .type(QueueType.FULL_REPLICATION)
                                                           .build(), null);

    // when
    boolean result = factory.isFor(orderTask);

    // then
    assertTrue(result);
  }

  @Test
  void should_executeReplicationTask_whenRetrievedDataIsNull() {
    // given
    Brand brand = getBrand();
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = getOrderFor(brand, vehicleConfiguration);

    // when
    factory.createOrderStatusUpdate()
           .execute(order, null);

    // then
    verify(orderService).setStatusAndSave(order);
    verify(deliveryLocationService, never()).findLatestByTosKeyAndBrandAndBaumusterPrefix(any(),
        any(), anyLong());
    verify(deliveryLocationService, never()).create(any());
  }

  @Test
  void should_handleExceptionDuringReplicationTask() {
    // given
    Brand brand = getBrand();
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = getOrderFor(brand, vehicleConfiguration);
    AfabDataReplicationDto replicationDto = AfabDataReplicationDto
        .builder()
        .transportOrt("tosKey")
        .build();

    ArgumentCaptor<DeliveryLocation> deliveryLocationArgumentCaptor = ArgumentCaptor
        .forClass(DeliveryLocation.class);
    //when(deliveryLocationService.create(any())).thenAnswer(i -> i.getArguments()[0]);
    doThrow(RuntimeException.class).when(orderOptionsUpdateService)
                                   .updateOptions(order, replicationDto);

    // when
    factory.createOrderStatusUpdate()
           .execute(order, replicationDto);

    // then

    verify(orderService).setStatusAndSave(order);
//    verify(deliveryLocationService).findLatestByTosKeyAndBrandAndBaumusterPrefix("tosKey",
//        StringUtils.substring("463646", 0, BAUMUSTER_PREFIX_LEN), 1L);
//    verify(deliveryLocationService).create(deliveryLocationArgumentCaptor.capture());

    //assertNotNull(order.getDeliveryLocation());
//    assertEquals(deliveryLocationArgumentCaptor.getValue(), order.getDeliveryLocation());
  }

  @ParameterizedTest
  @MethodSource("provideBrandAndReplicationDto")
  void should_executeReplicationTask_whenRetrievedData(String baumuster, Brand brand,
      AfabDataReplicationDto replicationDto) {
    // given
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = getOrderFor(baumuster, brand, vehicleConfiguration);

    ArgumentCaptor<DeliveryLocation> deliveryLocationArgumentCaptor = ArgumentCaptor
        .forClass(DeliveryLocation.class);
    //when(deliveryLocationService.create(any())).thenAnswer(i -> i.getArguments()[0]);

    // when
    factory.createOrderStatusUpdate()
           .execute(order, replicationDto);

    // then

    verify(orderService).setStatusAndSave(order);
//    verify(deliveryLocationService).findLatestByTosKeyAndBrandAndBaumusterPrefix("tosKey",
//        StringUtils.substring(baumuster, 0, BAUMUSTER_PREFIX_LEN), 1L);
//    verify(deliveryLocationService).create(deliveryLocationArgumentCaptor.capture());
    verify(orderOptionsUpdateService).updateOptions(order, replicationDto);
//    assertNotNull(order.getDeliveryLocation());
//    assertEquals(deliveryLocationArgumentCaptor.getValue(), order.getDeliveryLocation());
  }

  private static Stream<Arguments> provideBrandAndReplicationDto() {
    return Stream.of(

        Arguments.of("463646", getBrand(), AfabDataReplicationDto
            .builder()
            .transportOrt("tosKey")
            .build()),
        Arguments.of("463646", getBrandWith(0), AfabDataReplicationDto
            .builder()
            .transportOrt("tosKey")
            .transportversicherung("2x.00")
            .uberfhhrungskostenAbh("1.00")
            .build()),
        Arguments.of(StringUtils.EMPTY, getBrandWith(3), AfabDataReplicationDto
            .builder()
            .transportOrt("tosKey")
            .produktionsNummer(StringUtils.EMPTY)
            .transportversicherung("2.00")
            .uberfhhrungskostenAbh("1.00")
            .build()),
        Arguments.of("463646", getBrandWith(3), AfabDataReplicationDto
            .builder()
            .transportOrt("tosKey")
            .produktionsNummer("9999")
            .gltBatErr("11.11.1999")
            .transportversicherung("2.00")
            .uberfhhrungskostenAbh("1.00")
            .build())
    );
  }

  private static VehicleConfiguration getVehicleConfiguration() {
    List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipment = List
        .of(getVehicleConfigurationEquipment());
    return VehicleConfiguration.builder()
                               .vehicleConfigurationEquipments(vehicleConfigurationEquipment)
                               .build();
  }

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipment() {
    return VehicleConfigurationEquipmentDto.builder()
                                           .code("4444")
                                           .codeType("2")
                                           .build();
  }

  private static Brand getBrand() {
    return getBrandWith(null);
  }

  private static Brand getBrandWith(Integer planDeliveryLeadTimeWeek) {
    return Brand.builder()
                .id(1L)
                .legalName("legalName")
                .planDeliveryLeadTimeWeek(planDeliveryLeadTimeWeek)
                .build();
  }

  private static Order getOrderFor(Brand brand, VehicleConfiguration vehicleConfiguration) {
    return getOrderFor("463646", brand, vehicleConfiguration);
  }

  private static Order getOrderFor(String baumaster, Brand brand,
      VehicleConfiguration vehicleConfiguration) {
    return Order.builder()
                .number("4643634")
                .externalReferenceNumber("externalReferenceNumber")
                .tosKey("tosKey")
                .baumuster(baumaster)
                .consumingMarket("fsfa")
                .deltaWeight(2.00)
                .brand(brand)
                .vehicleConfiguration(vehicleConfiguration)
                .status(getOrderStatus())
                .vehicleContracts(getVehicleContracts())
                .build();
  }

  private static OrderStatus getOrderStatus() {
    return OrderStatus.builder()
                      .build();
  }

  private static VehicleContracts getVehicleContracts() {
    return VehicleContracts.builder()
                           .requestedDeliveryDateFrom(LocalDate.now())
                           .build();
  }
}
