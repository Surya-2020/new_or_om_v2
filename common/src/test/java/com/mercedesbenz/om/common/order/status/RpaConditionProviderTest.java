package com.mercedesbenz.om.common.order.status;

import static com.mercedesbenz.om.common.util.OmConstants.CCS_BBC_FAILURE;
import static com.mercedesbenz.om.common.util.OmConstants.PORTFOLIO_MODEL_NOT_BUILDABLE;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Order;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RpaConditionProviderTest {


  @Test
  void should_checkIsInvoiceSent() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .invoiceDate(LocalDate.now())
                       .build();
    // when
    boolean result = conditionProvider.isInvoiceSent(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotInvoiceSent() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .invoiceDate(null)
                       .build();
    // when
    boolean result = conditionProvider.isInvoiceSent(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsVehicleDispatched() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .vehicleDispatchDate(LocalDate.now())
                       .build();
    // when
    boolean result = conditionProvider.isVehicleDispatched(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotVehicleDispatched() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .vehicleDispatchDate(null)
                       .build();
    // when
    boolean result = conditionProvider.isVehicleDispatched(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsProductionCompleted() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .vehicleProductionEndDate(LocalDate.now())
                       .build();
    // when
    boolean result = conditionProvider.isProductionCompleted(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotProductionCompleted() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .vehicleProductionEndDate(null)
                       .build();
    // when
    boolean result = conditionProvider.isProductionCompleted(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsVehicleInProduction() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .vehicleProductionStartDate(LocalDate.now())
                       .build();
    // when
    boolean result = conditionProvider.isVehicleInProduction(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotVehicleInProduction() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .vehicleProductionStartDate(null)
                       .build();
    // when
    boolean result = conditionProvider.isVehicleInProduction(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsDeliveryDateChanged() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .oldDeliveryDateQuota(LocalDate.of(2020, 10, 10))
                       .deliveryDateQuota(LocalDate.of(2020, 11, 10))
                       .build();
    // when
    boolean result = conditionProvider.isDeliveryDateChanged(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotDeliveryDateChanged() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .oldDeliveryDateQuota(LocalDate.of(2020, 10, 10))
                       .deliveryDateQuota(LocalDate.of(2020, 10, 10))
                       .build();
    // when
    boolean result = conditionProvider.isDeliveryDateChanged(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsConfigChanged() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    List<VehicleConfigurationEquipmentDto> equipments = List
        .of(getVehicleConfigurationEquipmentFor("1", false));
    List<VehicleConfigurationEquipmentDto> approvedEquipments = List
        .of(getVehicleConfigurationEquipmentFor("2", false));
    Order order = Order.builder()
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
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    List<VehicleConfigurationEquipmentDto> equipments = List
        .of(getVehicleConfigurationEquipmentFor("1", false));
    VehicleConfiguration vehicleConfiguration = getVehicleConfigurationFor(equipments);
    Order order = Order.builder()
                       .vehicleConfiguration(vehicleConfiguration)
                       .approvedConfig(vehicleConfiguration)
                       .build();
    // when
    boolean result = conditionProvider.isConfigChanged(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsNewDealRequired() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = mock(Order.class);
    // when
    boolean result = conditionProvider.isNewDealRequired(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsFactoryOrderConfirmed() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .replicationTimestamp(Instant.now())
                       .build();
    // when
    boolean result = conditionProvider.isFactoryOrderConfirmed(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotFactoryOrderConfirmed() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .replicationTimestamp(null)
                       .build();
    // when
    boolean result = conditionProvider.isFactoryOrderConfirmed(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsFactoryOrderNotConfirmed() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .hinweis("DISP")
                       .build();
    // when
    boolean result = conditionProvider.isFactoryOrderNotConfirmed(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotFactoryOrderNotConfirmed() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .hinweis(null)
                       .build();
    // when
    boolean result = conditionProvider.isFactoryOrderNotConfirmed(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsWorkbox() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .hinweis("not disp")
                       .build();
    // when
    boolean result = conditionProvider.isWorkbox(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotWorkbox() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .hinweis(null)
                       .build();
    // when
    boolean result = conditionProvider.isWorkbox(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsCreated() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .transferTimestamp(Instant.now())
                       .build();
    // when
    boolean result = conditionProvider.isCreated(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotCreated() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .transferTimestamp(null)
                       .build();
    // when
    boolean result = conditionProvider.isCreated(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsValidationFailed() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = mock(Order.class);
    // when
    boolean result = conditionProvider.isValidationFailed(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsTransmissionFailed() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .afabProcessCount(1L)
                       .build();
    // when
    boolean result = conditionProvider.isTransmissionFailed(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotTransmissionFailed() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .afabProcessCount(1L)
                       .transferTimestamp(Instant.now())
                       .createdInAfab(true)
                       .build();
    // when
    boolean result = conditionProvider.isTransmissionFailed(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsCreationRequestSent() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .transferRequestTimestamp(Instant.now())
                       .build();
    // when
    boolean result = conditionProvider.isCreationRequestSent(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotCreationRequestSent() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .transferRequestTimestamp(null)
                       .build();
    // when
    boolean result = conditionProvider.isCreationRequestSent(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsGcPending() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    List<VehicleConfigurationEquipmentDto> equipments = List.of(
        VehicleConfigurationEquipmentDto.builder()
                                        .legacyCodeType("5")
                                        .build());
    VehicleConfiguration vehicleConfiguration = getVehicleConfigurationFor(equipments);
    Order order = Order.builder()
                       .vehicleConfiguration(vehicleConfiguration)
                       .build();
    // when
    boolean result = conditionProvider.isGcPending(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotGcPending() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    List<VehicleConfigurationEquipmentDto> equipments = List.of(
        VehicleConfigurationEquipmentDto.builder()
                                        .legacyCodeType("not5")
                                        .build());
    VehicleConfiguration vehicleConfiguration = getVehicleConfigurationFor(equipments);
    Order order = Order.builder()
                       .vehicleConfiguration(vehicleConfiguration)
                       .build();
    // when
    boolean result = conditionProvider.isGcPending(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsInvalidOrder() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .errorReason("Example error reason")
                       .build();
    // when
    boolean result = conditionProvider.isInvalidOrder(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotInvalidOrder() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .errorReason(null)
                       .build();
    // when
    boolean result = conditionProvider.isInvalidOrder(order);
    // then
    assertFalse(result);
  }

  @ParameterizedTest
  @ValueSource(strings = {CCS_BBC_FAILURE, PORTFOLIO_MODEL_NOT_BUILDABLE})
  void should_checkIsNotBuildable(String errorReasonPrefix) {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .errorReason(errorReasonPrefix + "Example error reason")
                       .build();
    // when
    boolean result = conditionProvider.isNotBuildable(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsBuildable() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = Order.builder()
                       .errorReason(null)
                       .build();
    // when
    boolean result = conditionProvider.isNotBuildable(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsNewOrder() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = mock(Order.class);
    // when
    boolean result = conditionProvider.isNewOrder(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsConfigChanged_whenVisibleOptionRemoved() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    List<VehicleConfigurationEquipmentDto> approvedEquipments = List
            .of(getVehicleConfigurationEquipmentFor("1", false),
                    getVehicleConfigurationEquipmentFor("2", true));
    List<VehicleConfigurationEquipmentDto> equipments = List
            .of(getVehicleConfigurationEquipmentFor("2", true));
    Order order = Order.builder()
            .vehicleConfiguration(getVehicleConfigurationFor(equipments))
            .approvedConfig(getVehicleConfigurationFor(approvedEquipments))
            .build();
    // when
    boolean result = conditionProvider.isConfigChanged(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotConfigChanged_whenHiddenOptionRemoved() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    List<VehicleConfigurationEquipmentDto> approvedEquipments = List
            .of(getVehicleConfigurationEquipmentFor("1", false),
                    getVehicleConfigurationEquipmentFor("2", true));
    List<VehicleConfigurationEquipmentDto> equipments = List
            .of(getVehicleConfigurationEquipmentFor("1", false));
    Order order = Order.builder()
            .vehicleConfiguration(getVehicleConfigurationFor(equipments))
            .approvedConfig(getVehicleConfigurationFor(approvedEquipments))
            .build();
    // when
    boolean result = conditionProvider.isConfigChanged(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsConfigChanged_whenBothRemoved() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    List<VehicleConfigurationEquipmentDto> approvedEquipments = List
            .of(getVehicleConfigurationEquipmentFor("1", false),
                    getVehicleConfigurationEquipmentFor("2", true),
                    getVehicleConfigurationEquipmentFor("3", false));
    List<VehicleConfigurationEquipmentDto> equipments = List
            .of(getVehicleConfigurationEquipmentFor("3", false));
    Order order = Order.builder()
            .vehicleConfiguration(getVehicleConfigurationFor(equipments))
            .approvedConfig(getVehicleConfigurationFor(approvedEquipments))
            .build();
    // when
    boolean result = conditionProvider.isConfigChanged(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsConfigChanged_whenVisibleOptionAdded() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    List<VehicleConfigurationEquipmentDto> equipments = List
            .of(getVehicleConfigurationEquipmentFor("1", false),
                    getVehicleConfigurationEquipmentFor("2", true));
    List<VehicleConfigurationEquipmentDto> approvedEquipments = List
            .of(getVehicleConfigurationEquipmentFor("2", true));
    Order order = Order.builder()
            .vehicleConfiguration(getVehicleConfigurationFor(equipments))
            .approvedConfig(getVehicleConfigurationFor(approvedEquipments))
            .build();
    // when
    boolean result = conditionProvider.isConfigChanged(order);
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotConfigChanged_whenHiddenOptionAdded() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    List<VehicleConfigurationEquipmentDto> equipments = List
            .of(getVehicleConfigurationEquipmentFor("1", false),
                    getVehicleConfigurationEquipmentFor("2", true));
    List<VehicleConfigurationEquipmentDto> approvedEquipments = List
            .of(getVehicleConfigurationEquipmentFor("1", false));
    Order order = Order.builder()
            .vehicleConfiguration(getVehicleConfigurationFor(equipments))
            .approvedConfig(getVehicleConfigurationFor(approvedEquipments))
            .build();
    // when
    boolean result = conditionProvider.isConfigChanged(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_checkIsConfigChanged_whenBothAdded() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    List<VehicleConfigurationEquipmentDto> equipments = List
            .of(getVehicleConfigurationEquipmentFor("1", false),
                    getVehicleConfigurationEquipmentFor("2", true),
                    getVehicleConfigurationEquipmentFor("3", false));
    List<VehicleConfigurationEquipmentDto> approvedEquipments = List
            .of(getVehicleConfigurationEquipmentFor("3", false));
    Order order = Order.builder()
            .vehicleConfiguration(getVehicleConfigurationFor(equipments))
            .approvedConfig(getVehicleConfigurationFor(approvedEquipments))
            .build();
    // when
    boolean result = conditionProvider.isConfigChanged(order);
    // then
    assertTrue(result);
  }

  public static VehicleConfiguration getVehicleConfigurationFor(
      List<VehicleConfigurationEquipmentDto> equipments) {
    return VehicleConfiguration.builder()
                               .vehicleConfigurationEquipments(equipments)
                               .build();
  }

  public static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipmentFor(String code, boolean hidden) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .code(code)
                                           .hidden(hidden)
                                           .build();
  }
}
