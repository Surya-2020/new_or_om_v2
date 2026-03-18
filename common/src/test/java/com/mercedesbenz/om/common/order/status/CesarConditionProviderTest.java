package com.mercedesbenz.om.common.order.status;

import static com.mercedesbenz.om.common.util.OmConstants.CESAR_FACTORY_ORDER_CONFIRMED_STATUS;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_FACTORY_ORDER_NOT_CONFIRMED_STATUS;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_FACTORY_ORDER_STATUS_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_PRIMARY_STATUS_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_SECONDARY_STATUS_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_VEHICLE_IDENTIFIER_EXISTS;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_VEHICLE_IDENTIFIER_NONEXISTENT;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_VEHICLE_IN_PRODUCTION_CODE_VALUES;
import static com.mercedesbenz.om.common.util.OmConstants.PRICE_CHANGED_ERROR;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class CesarConditionProviderTest {

  @Test
  void shouldCheckIsInvoiceSent() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = Order.builder()
    		 .brand(Brand.builder().organization(Organization.builder().organizationLevel(OrganizationLevel.DE).build() ).build())  
                       .invoiceDate(LocalDate.now())
                       .build();
    // when
    boolean result = conditionProvider.isInvoiceSent(order);
    // then
    assertTrue(result);
  }

  @Test
  void shouldCheckIsNotInvoiceSent() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = Order.builder()
            .brand(Brand.builder().organization(Organization.builder().organizationLevel(OrganizationLevel.ES).build() ).build())

                       .invoiceDate(null)
                       .build();
    // when
    boolean result = conditionProvider.isInvoiceSent(order);
    // then
    assertFalse(result);
  }

  @Test
  void shouldCheckIsVehicleDispatched() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = Order.builder()
                       .vehicleDispatchDate(LocalDate.now())
                       .build();
    // when
    boolean result = conditionProvider.isVehicleDispatched(order);
    // then
    assertTrue(result);
  }

  @Test
  void shouldCheckIsNotVehicleDispatched() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = Order.builder()
                       .vehicleDispatchDate(null)
                       .build();
    // when
    boolean result = conditionProvider.isVehicleDispatched(order);
    // then
    assertFalse(result);
  }

  @Test
  void shouldCheckIsProductionCompleted() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Map<String, String> metadata = Map.of(
        CESAR_SECONDARY_STATUS_KEY, CESAR_VEHICLE_IDENTIFIER_NONEXISTENT
    );
    Order order = Order.builder()
                       .vehicleProductionEndDate(LocalDate.now())
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isProductionCompleted(order);
    // then
    assertTrue(result);
  }

  @Test
  void shouldCheckIsNotProductionCompleted() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Map<String, String> metadata = Map.of(
        CESAR_SECONDARY_STATUS_KEY, CESAR_VEHICLE_IDENTIFIER_EXISTS
    );
    Order order = Order.builder()
                       .vehicleProductionEndDate(null)
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isProductionCompleted(order);
    // then
    assertFalse(result);
  }

  @ParameterizedTest
  @MethodSource("cesarVehicleInProductionCodeValues")
  void shouldCheckIsVehicleInProduction(String cesarVehicleInProductionCode) {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Map<String, String> metadata = new HashMap<>();
    metadata.put(CESAR_FACTORY_ORDER_STATUS_KEY, cesarVehicleInProductionCode);
    Order order = Order.builder()
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isVehicleInProduction(order);
    // then
    assertTrue(result);
  }

  @Test
  void shouldCheckIsNotVehicleInProduction() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Map<String, String> metadata = Map.of(
        CESAR_FACTORY_ORDER_STATUS_KEY, "test",
        CESAR_SECONDARY_STATUS_KEY, CESAR_VEHICLE_IDENTIFIER_EXISTS
    );
    Order order = Order.builder()
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isVehicleInProduction(order);
    // then
    assertFalse(result);
  }

  @Test
  void shouldCheckIsDeliveryDateChanged() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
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
  void shouldCheckIsNotDeliveryDateChanged() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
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
  void shouldCheckIsNotConfigChanged() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = Order.builder()
           .brand(Brand.builder().organization(Organization.builder().organizationLevel(OrganizationLevel.DE).build() ).build())
            .build();
// when
    boolean result = conditionProvider.isConfigChanged(order);
    // then
    assertFalse(result);
  }

  @Test
  void shouldCheckIsNewDealRequired_whenOptionsChanged() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    List<VehicleConfigurationEquipmentDto> equipments = List
        .of(getVehicleConfigurationEquipmentFor("1", false));
    List<VehicleConfigurationEquipmentDto> approvedEquipments = List
        .of(getVehicleConfigurationEquipmentFor("2", false));
    Map<String, String> metadata = Map.of(
        CESAR_PRIMARY_STATUS_KEY, CESAR_FACTORY_ORDER_CONFIRMED_STATUS,
        CESAR_SECONDARY_STATUS_KEY, CESAR_VEHICLE_IDENTIFIER_NONEXISTENT
    );
    Order order = Order.builder()
                       .vehicleConfiguration(getVehicleConfigurationFor(equipments))
                       .brand(Brand.builder().organization(Organization.builder().organizationLevel(OrganizationLevel.DE).build() ).build())
                       .approvedConfig(getVehicleConfigurationFor(approvedEquipments))
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isNewDealRequired(order);
    // then
    assertTrue(result);
  }

  @Test
  void shouldCheckIsNewDealRequired_whenErrorReasonContainsPriceChangedInfo() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Map<String, String> metadata = Map.of(
        CESAR_PRIMARY_STATUS_KEY, CESAR_FACTORY_ORDER_CONFIRMED_STATUS,
        CESAR_SECONDARY_STATUS_KEY, CESAR_VEHICLE_IDENTIFIER_NONEXISTENT
    );
    Order order = Order.builder()
                       .errorReason(PRICE_CHANGED_ERROR)
                       .brand(Brand.builder().organization(Organization.builder().organizationLevel(OrganizationLevel.DE).build() ).build())
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isNewDealRequired(order);
    // then
    assertTrue(result);
  }

  @Test
  void shouldCheckIsNotNewDealRequired() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    List<VehicleConfigurationEquipmentDto> equipments = List
        .of(getVehicleConfigurationEquipmentFor("1", false));
    VehicleConfiguration vehicleConfiguration = getVehicleConfigurationFor(equipments);
    Order order = Order.builder()
                       .vehicleConfiguration(vehicleConfiguration)
                       .brand(Brand.builder().organization(Organization.builder().organizationLevel(OrganizationLevel.DE).build() ).build())
                       .approvedConfig(vehicleConfiguration)
                       .errorReason("Not price changed")
                       .build();
    // when
    boolean result = conditionProvider.isNewDealRequired(order);
    // then
    assertFalse(result);
  }

  @Test
  void shouldCheckIsFactoryOrderConfirmed() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Map<String, String> metadata = new HashMap<>();
    metadata.put(CESAR_PRIMARY_STATUS_KEY, CESAR_FACTORY_ORDER_CONFIRMED_STATUS);
    metadata.put(CESAR_SECONDARY_STATUS_KEY, CESAR_VEHICLE_IDENTIFIER_NONEXISTENT);
    Order order = Order.builder()
                       .replicationTimestamp(Instant.now())
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isFactoryOrderConfirmed(order);
    // then
    assertTrue(result);
  }

  @Test
  void shouldCheckIsNotFactoryOrderConfirmed() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = Order.builder()
                       .replicationTimestamp(null)
                       .build();
    // when
    boolean result = conditionProvider.isFactoryOrderConfirmed(order);
    // then
    assertFalse(result);
  }

  @Test
  void shouldCheckIsFactoryOrderNotConfirmed() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Map<String, String> metadata = Map.of(
        CESAR_PRIMARY_STATUS_KEY, CESAR_FACTORY_ORDER_NOT_CONFIRMED_STATUS
    );
    Order order = Order.builder()
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isFactoryOrderNotConfirmed(order);
    // then
    assertTrue(result);
  }

  @Test
  void shouldCheckIsNotFactoryOrderNotConfirmed() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = Order.builder()
                       .build();
    // when
    boolean result = conditionProvider.isFactoryOrderNotConfirmed(order);
    // then
    assertFalse(result);
  }

  @ParameterizedTest
  @ValueSource(strings = {"E10", "E11"})
  void shouldCheckIsWorkbox_whenPrimaryStatusIsFactoryOrderConfirmed(String errorCode) {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Map<String, String> metadata = Map.of(
        CESAR_PRIMARY_STATUS_KEY, CESAR_FACTORY_ORDER_NOT_CONFIRMED_STATUS,
        CESAR_SECONDARY_STATUS_KEY, CESAR_VEHICLE_IDENTIFIER_EXISTS
    );
    Order order = Order.builder()
                       .errorReason(errorCode)
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isWorkbox(order);
    // then
    assertTrue(result);
  }

  @Test
  void shouldCheckIsWorkbox_whenPrimaryStatusIsFactoryOrderNotConfirmed() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Map<String, String> metadata = Map.of(
        CESAR_PRIMARY_STATUS_KEY, CESAR_FACTORY_ORDER_CONFIRMED_STATUS,
        CESAR_SECONDARY_STATUS_KEY, CESAR_VEHICLE_IDENTIFIER_EXISTS
    );
    Order order = Order.builder()
                       .metadata(metadata)
                       .build();
    // when
    boolean result = conditionProvider.isWorkbox(order);
    // then
    assertTrue(result);
  }

  @Test
  void shouldCheckIsNotWorkbox() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = Order.builder()
                       .errorReason(null)
                       .build();
    // when
    boolean result = conditionProvider.isWorkbox(order);
    // then
    assertFalse(result);
  }

  @Test
  void shouldCheckIsCreated() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = mock(Order.class);
    // when
    boolean result = conditionProvider.isCreated(order);
    // then
    assertFalse(result);
  }

  @ParameterizedTest
  @ValueSource(strings = {"E04", "E08"})
  void shouldCheckIsValidationFailed(String errorCode) {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = Order.builder()
                       .errorReason("some error text" + errorCode + "some error text")
                       .build();
    // when
    boolean result = conditionProvider.isValidationFailed(order);
    // then
    assertTrue(result);
  }

  @ParameterizedTest
  @ValueSource(strings = {"any erro", StringUtils.EMPTY})
  @NullSource
  void shouldCheckIsNotValidationFailed(String errorCode) {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = Order.builder()
                       .errorReason(errorCode)
                       .build();
    // when
    boolean result = conditionProvider.isValidationFailed(order);
    // then
    assertFalse(result);
  }

  @Test
  void shouldCheckIsNotTransmissionFailed() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = Order.builder()
            .brand(new Brand())
            .build();
    // when
    boolean result = conditionProvider.isTransmissionFailed(order);
    // then
    assertFalse(result);
  }

  @Test
  void shouldCheckIsCreationRequestSent() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = Order.builder()
                       .transferRequestTimestamp(Instant.now())
                       .build();
    // when
    boolean result = conditionProvider.isCreationRequestSent(order);
    // then
    assertTrue(result);
  }

  @Test
  void shouldCheckIsNotCreationRequestSent() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = Order.builder()
                       .transferRequestTimestamp(null)
                       .build();
    // when
    boolean result = conditionProvider.isCreationRequestSent(order);
    // then
    assertFalse(result);
  }

  @Test
  void shouldCheckIsNotGcPending() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = mock(Order.class);
    // when
    boolean result = conditionProvider.isGcPending(order);
    // then
    assertFalse(result);
  }

  @Test
  void shouldCheckIsNotInvalidOrder() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = mock(Order.class);
    // when
    boolean result = conditionProvider.isInvalidOrder(order);
    // then
    assertFalse(result);
  }

  @Test
  void shouldCheckIsNotNotBuildable() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = mock(Order.class);
    // when
    boolean result = conditionProvider.isNotBuildable(order);
    // then
    assertFalse(result);
  }

  @Test
  void shouldCheckIsNewOrder() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    Order order = mock(Order.class);
    // when
    boolean result = conditionProvider.isNewOrder(order);
    // then
    assertTrue(result);
  }


  @Test
  void should_checkIsNotNewDealRequired_whenHiddenOptionRemoved() {
    // given
    RpaConditionProvider conditionProvider = new RpaConditionProvider();
    Order order = mock(Order.class);
    // when
    boolean result = conditionProvider.isNewDealRequired(order);
    // then
    assertFalse(result);
  }

  @Test
  void should_CheckIsNewDealRequired_whenVisibleOptionAdded() {
    // given
    CesarConditionProvider conditionProvider = new CesarConditionProvider();
    List<VehicleConfigurationEquipmentDto> approvedEquipments = List
        .of(getVehicleConfigurationEquipmentFor("1", true));
    List<VehicleConfigurationEquipmentDto> equipments = List
        .of(getVehicleConfigurationEquipmentFor("1", true),
            getVehicleConfigurationEquipmentFor("2", false));
    Order order = Order.builder()
                       .vehicleConfiguration(getVehicleConfigurationFor(equipments))
                       .approvedConfig(getVehicleConfigurationFor(approvedEquipments))
                       .brand(Brand.builder().organization(Organization.builder().organizationLevel(OrganizationLevel.DE).build() ).build())
                       .build();
    // when
    boolean result = conditionProvider.isNewDealRequired(order);
    // then
    assertTrue(result);
  }


  private static VehicleConfiguration getVehicleConfigurationFor(
      List<VehicleConfigurationEquipmentDto> equipments) {
    return VehicleConfiguration.builder()
                               .vehicleConfigurationEquipments(equipments)
                               .build();
  }

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipmentFor(String code,
      boolean hidden) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .code(code)
                                           .hidden(hidden)
                                           .build();
  }

  private static List<String> cesarVehicleInProductionCodeValues() {
    return new ArrayList<>(CESAR_VEHICLE_IN_PRODUCTION_CODE_VALUES);
  }
}
