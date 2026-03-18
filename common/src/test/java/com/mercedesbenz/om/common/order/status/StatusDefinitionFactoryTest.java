
package com.mercedesbenz.om.common.order.status;

import static com.mercedesbenz.om.common.order.status.StatusDefinitionFactory.STATUS_STATES_WITH_CONDITIONS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class StatusDefinitionFactoryTest {

  @ParameterizedTest
  @MethodSource("provideStatusStateWitchVerify")
  void should_checkStatusStatesWithConditions(StatusState statusState,
      Consumer<ConditionProvider> verify) {
    // given
    ConditionProvider conditionProvider = mock(ConditionProvider.class);
    Order order = mock(Order.class);

    // when then
    STATUS_STATES_WITH_CONDITIONS
        .stream()
        .filter(statusStateWithCondition -> statusState
            .equals(statusStateWithCondition.statusState()))
        .findFirst()
        .ifPresent(statusStateWithCondition -> {
          assertEquals(statusState, statusStateWithCondition.statusState());
          Function<ConditionProvider, StatusCondition> function = statusStateWithCondition
              .statusConditionFunction();
          assertNotNull(function);
          function.apply(conditionProvider)
                  .check(order);
          verify.accept(conditionProvider);
        });
  }

  @Test
  void should_getStatusDefinitions() {
    // given
    TransferPath transferPath = mock(TransferPath.class);
    ConditionProvider conditionProvider = mock(ConditionProvider.class);
    Map<TransferPath, ConditionProvider> conditionProviderByTargetSystem = Map
        .of(transferPath, conditionProvider);
    // when
    List<StatusDefinition> result = StatusDefinitionFactory
        .getStatusDefinitions(conditionProviderByTargetSystem);
    // then
    assertNotNull(result);
    assertEquals(StatusState.values().length, result.size());
  }

  private static Stream<Arguments> provideStatusStateWitchVerify() {
    return Stream.of(
        Arguments.of(StatusState.INVOICE_SENT,
            (Consumer<ConditionProvider>) cp -> verify(cp).isInvoiceSent(any())),
        Arguments.of(StatusState.VEHICLE_DISPATCHED,
            (Consumer<ConditionProvider>) cp -> verify(cp).isVehicleDispatched(any())),
        Arguments.of(StatusState.PRODUCTION_COMPLETED,
            (Consumer<ConditionProvider>) cp -> verify(cp).isProductionCompleted(any())),
        Arguments.of(StatusState.VEHICLE_IN_PRODUCTION,
            (Consumer<ConditionProvider>) cp -> verify(cp).isVehicleInProduction(any())),
        Arguments.of(StatusState.DELIVERY_DATE_CHANGED,
            (Consumer<ConditionProvider>) cp -> verify(cp).isDeliveryDateChanged(any())),
        Arguments.of(StatusState.CONFIG_CHANGED,
            (Consumer<ConditionProvider>) cp -> verify(cp).isConfigChanged(any())),
        Arguments.of(StatusState.NEW_DEAL_REQUIRED,
            (Consumer<ConditionProvider>) cp -> verify(cp).isNewDealRequired(any())),
        Arguments.of(StatusState.FACTORY_ORDER_CONFIRMED,
            (Consumer<ConditionProvider>) cp -> verify(cp).isFactoryOrderConfirmed(any())),
        Arguments.of(StatusState.FACTORY_ORDER_NOT_CONFIRMED,
            (Consumer<ConditionProvider>) cp -> verify(cp).isFactoryOrderNotConfirmed(any())),
        Arguments.of(StatusState.WORKBOX,
            (Consumer<ConditionProvider>) cp -> verify(cp).isWorkbox(any())),
        Arguments.of(StatusState.CREATED,
            (Consumer<ConditionProvider>) cp -> verify(cp).isCreated(any())),
        Arguments.of(StatusState.VALIDATION_FAILED,
            (Consumer<ConditionProvider>) cp -> verify(cp).isValidationFailed(any())),
        Arguments.of(StatusState.TRANSMISSION_FAILED,
            (Consumer<ConditionProvider>) cp -> verify(cp).isTransmissionFailed(any())),
        Arguments.of(StatusState.CREATION_REQUEST_SENT,
            (Consumer<ConditionProvider>) cp -> verify(cp).isCreationRequestSent(any())),
        Arguments.of(StatusState.GC_PENDING,
            (Consumer<ConditionProvider>) cp -> verify(cp).isGcPending(any())),
        Arguments.of(StatusState.INVALID_ORDER,
            (Consumer<ConditionProvider>) cp -> verify(cp).isInvalidOrder(any())),
        Arguments.of(StatusState.NOT_BUILDABLE,
            (Consumer<ConditionProvider>) cp -> verify(cp).isNotBuildable(any())),
        Arguments.of(StatusState.NEW_ORDER_REQUEST_RECEIVED,
            (Consumer<ConditionProvider>) cp -> verify(cp).isNewOrder(any())),
        Arguments.of(StatusState.VERSION_MISMATCH,
            (Consumer<ConditionProvider>) cp -> verify(cp).isVersionMismatch(any())),
        Arguments.of(StatusState.ORDER_MATCHING_FAILED,
                (Consumer<ConditionProvider>) cp -> verify(cp).isOrderMatchingFailed(any())),
        Arguments.of(StatusState.AMENDMENT_DECLINED,
                    (Consumer<ConditionProvider>) cp -> verify(cp).isAmendmentDeclined(any())),
        Arguments.of(StatusState.AMENDMENT_CONFIRMED,
                (Consumer<ConditionProvider>) cp -> verify(cp).isAmendmentConfirmed(any())),
        Arguments.of(StatusState.AMENDMENT_REQUEST_SENT,
                (Consumer<ConditionProvider>) cp -> verify(cp).isAmendmentRequestSent(any())),
        Arguments.of(StatusState.NST_MATCHING_FAILED,
                (Consumer<ConditionProvider>) cp -> verify(cp).isNstMatchingFailed(any()))
    );
  }
}

