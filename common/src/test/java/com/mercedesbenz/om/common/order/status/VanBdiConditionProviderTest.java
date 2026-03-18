package com.mercedesbenz.om.common.order.status;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Order;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class VanBdiConditionProviderTest extends RpaConditionProviderTest{

  @Test
  void should_checkIsVersionMismatch_whenAfabProcessCountGreaterThanOne() {
    // given
    VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
    Map<String, String> metadata = Map.of("returnCode", "0004");
    Order order = Order.builder()
                       .metadata(metadata)
                       .afabProcessCount(2L)
                       .replicationTimestamp(Instant.now())
                       .build();
    // when
    boolean result = conditionProvider.isVersionMismatch(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsConfigChanged() {
	  VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
	  Map<String, String> metadata = Map.of("dispositiveEqualsProductive", Boolean.TRUE.toString(),
		        "returnCode", "0000");
	  List<VehicleConfigurationEquipmentDto> equipments = List
		        .of(getVehicleConfigurationEquipmentFor("1",false));
		    List<VehicleConfigurationEquipmentDto> approvedEquipments = List
		        .of(getVehicleConfigurationEquipmentFor("2", false));
	    Order order = Order.builder()
	                       .metadata(metadata)
	                       .afabProcessCount(1L)
	                       .vehicleConfiguration(getVehicleConfigurationFor(equipments))
	                       .approvedConfig(getVehicleConfigurationFor(approvedEquipments))
	                       .build();
	    
	    // when
	    boolean result = conditionProvider.isConfigChanged(order);
	    // then
	    assertTrue(result);
  }
  
  @Test
  void should_checkIsNotConfigChanged() {
	  VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
	  Map<String, String> metadata = Map.of("dispositiveEqualsProductive", Boolean.FALSE.toString(),
		        "returnCode", "0004");
	  List<VehicleConfigurationEquipmentDto> equipments = List
		        .of(getVehicleConfigurationEquipmentFor("1", false));
		    List<VehicleConfigurationEquipmentDto> approvedEquipments = List
		        .of(getVehicleConfigurationEquipmentFor("2", false));
	    Order order = Order.builder()
	                       .metadata(metadata)
	                       .afabProcessCount(3L)
	                       .vehicleConfiguration(getVehicleConfigurationFor(equipments))
	                       .approvedConfig(getVehicleConfigurationFor(approvedEquipments))
	                       .build();
	    
	    // when
	    boolean result = conditionProvider.isConfigChanged(order);
	    // then
	    assertFalse(result);
  }
  
  @Test
  void should_checkIsDeliveryDateChanged() {
	  VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
	  Map<String, String> metadata = Map.of("dispositiveEqualsProductive", Boolean.TRUE.toString(),
		        "returnCode", "0000");
	  Order order = Order.builder()
              .oldDeliveryDateQuota(LocalDate.of(2020, 10, 10))
              .deliveryDateQuota(LocalDate.of(2020, 11, 10))
              .metadata(metadata)
              .build();
	  // when
	  boolean result =  conditionProvider.isDeliveryDateChanged(order);
	  //then
	  assertTrue(result);
  }
  
  @Test
  void should_checkIsNotDeliveryDateChanged() {
	  VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
	  Map<String, String> metadata = Map.of("dispositiveEqualsProductive", Boolean.FALSE.toString(),
		        "returnCode", "0004");
	  Order order = Order.builder()
              .oldDeliveryDateQuota(LocalDate.of(2020, 10, 10))
              .deliveryDateQuota(LocalDate.of(2020, 11, 10))
              .metadata(metadata)
              .afabProcessCount(3L)
              .build();
	  // when
	  boolean result =  conditionProvider.isDeliveryDateChanged(order);
	  //then
	  assertFalse(result);
  }
  
  @Test
  void should_checkIsVersionMismatch_whenAfabProcessCountGreaterThanTwo() {
    // given
    VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
    Map<String, String> metadata = Map.of("returnCode", "0004");
    Order order = Order.builder()
                       .metadata(metadata)
                       .afabProcessCount(3L)
                       .build();
    // when
    boolean result = conditionProvider.isVersionMismatch(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotVersionMismatch() {
    // given
    VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
    Order order = Order.builder()
                       .build();
    // when
    boolean result = conditionProvider.isVersionMismatch(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsNotVersionMismatch_whenProcessCountGreaterThanOneButNoReplicationTimeStamp() {
    // given
    VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
    Order order = Order.builder()
                       .afabProcessCount(2L)
                       .build();
    // when
    boolean result = conditionProvider.isVersionMismatch(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsFactoryOrderNotConfirmed() {
    // given
    VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
    Map<String, String> metadata = Map.of("returnCode", "9999");
    Order order = Order.builder()
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isFactoryOrderNotConfirmed(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotFactoryOrderNotConfirmed() {
    // given
    VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
    Order order = Order.builder()
                       .build();
    // when
    boolean result = conditionProvider.isFactoryOrderNotConfirmed(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsFactoryOrderConfirmed() {
    // given
    VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
    Map<String, String> metadata = Map.of("dispositiveEqualsProductive", Boolean.TRUE.toString(),
        "returnCode", "0000");
    Order order = Order.builder()
                       .metadata(metadata)
                       .replicationTimestamp(Instant.now())
                       .build();
    // when
    boolean result = conditionProvider.isFactoryOrderConfirmed(order);
    // then
    assertTrue(result);
  }

  @ParameterizedTest
  @MethodSource("provideFactoryOrderConfirmedMetadata")
  void should_checkIsNotFactoryOrderConfirmed(Map<String, String> metadata) {
    // given
    VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
    Order order = Order.builder()
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isFactoryOrderConfirmed(order);
    // then
    assertFalse(result);
  }

  @ParameterizedTest
  @MethodSource("provideWorkboxMetadata")
  void should_checkIsWorkbox(Map<String, String> metadata) {
    // given
    VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
    Order order = Order.builder()
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isWorkbox(order);
    // then
    assertTrue(result);
  }

  @ParameterizedTest
  @MethodSource("provideNonWorkboxMetadata")
  void should_checkIsNotWorkbox(Map<String, String> metadata) {
    // given
    VanBdiConditionProvider conditionProvider = new VanBdiConditionProvider();
    Order order = Order.builder()
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isWorkbox(order);
    // then
    assertFalse(result);
  }

  private static Stream<Arguments> provideNonWorkboxMetadata() {
    return Stream.of(
        Arguments.of(
            Map.of("dispositiveEqualsProductive", Boolean.TRUE.toString(), "returnCode", "0000")),
        Arguments.of(Map.of("dispositiveEqualsProductive", Boolean.FALSE.toString())),
        Arguments.of(Map.of())
    );
  }

  private static Stream<Arguments> provideWorkboxMetadata() {
    return Stream.of(
        Arguments.of(
            Map.of("dispositiveEqualsProductive", Boolean.FALSE.toString(), "returnCode", "0000")),
        Arguments.of(
            Map.of("dispositiveEqualsProductive", Boolean.FALSE.toString(), "returnCode", "0008")),
        Arguments.of(
            Map.of("dispositiveEqualsProductive", Boolean.TRUE.toString(), "returnCode", "0008"))
    );
  }

  private static Stream<Arguments> provideFactoryOrderConfirmedMetadata() {
    return Stream.of(
        Arguments.of(Map.of("dispositiveEqualsProductive", Boolean.TRUE.toString())),
        Arguments.of(Map.of("returnCode", "0000")),
        Arguments.of(Map.of()));
  }
}
