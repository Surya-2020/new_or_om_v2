package com.mercedesbenz.om.common.order.status;

import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

class StatusDefinitionFactory {

  private StatusDefinitionFactory() {
  }

  static final List<StatusStateWithCondition> STATUS_STATES_WITH_CONDITIONS = List.of(
      new StatusStateWithCondition(StatusState.INVOICE_SENT,
          (ConditionProvider cp) -> cp::isInvoiceSent),
      new StatusStateWithCondition(StatusState.VEHICLE_DISPATCHED,
          (ConditionProvider cp) -> cp::isVehicleDispatched),
      new StatusStateWithCondition(StatusState.PRODUCTION_COMPLETED,
          (ConditionProvider cp) -> cp::isProductionCompleted),
      new StatusStateWithCondition(StatusState.VEHICLE_IN_PRODUCTION,
          (ConditionProvider cp) -> cp::isVehicleInProduction),
      new StatusStateWithCondition(StatusState.DELIVERY_DATE_CHANGED,
          (ConditionProvider cp) -> cp::isDeliveryDateChanged),
      new StatusStateWithCondition(StatusState.CONFIG_CHANGED,
          (ConditionProvider cp) -> cp::isConfigChanged),
      new StatusStateWithCondition(StatusState.NEW_DEAL_REQUIRED,
          (ConditionProvider cp) -> cp::isNewDealRequired),
      new StatusStateWithCondition(StatusState.FACTORY_ORDER_CONFIRMED,
          (ConditionProvider cp) -> cp::isFactoryOrderConfirmed),
      new StatusStateWithCondition(StatusState.FACTORY_ORDER_NOT_CONFIRMED,
          (ConditionProvider cp) -> cp::isFactoryOrderNotConfirmed),
      new StatusStateWithCondition(StatusState.WORKBOX,
          (ConditionProvider cp) -> cp::isWorkbox),
      new StatusStateWithCondition(StatusState.CREATED,
          (ConditionProvider cp) -> cp::isCreated),
      new StatusStateWithCondition(StatusState.VALIDATION_FAILED,
          (ConditionProvider cp) -> cp::isValidationFailed),
      new StatusStateWithCondition(StatusState.TRANSMISSION_FAILED,
          (ConditionProvider cp) -> cp::isTransmissionFailed),
      new StatusStateWithCondition(StatusState.CREATION_REQUEST_SENT,
          (ConditionProvider cp) -> cp::isCreationRequestSent),
      new StatusStateWithCondition(StatusState.GC_PENDING,
          (ConditionProvider cp) -> cp::isGcPending),
      new StatusStateWithCondition(StatusState.INVALID_ORDER,
          (ConditionProvider cp) -> cp::isInvalidOrder),
      new StatusStateWithCondition(StatusState.NOT_BUILDABLE,
          (ConditionProvider cp) -> cp::isNotBuildable),
      new StatusStateWithCondition(StatusState.NEW_ORDER_REQUEST_RECEIVED,
          (ConditionProvider cp) -> cp::isNewOrder),
      new StatusStateWithCondition(StatusState.VERSION_MISMATCH,
          (ConditionProvider cp) -> cp::isVersionMismatch),
      new StatusStateWithCondition(StatusState.ORDER_MATCHING_FAILED,
              (ConditionProvider cp) -> cp::isOrderMatchingFailed),
      new StatusStateWithCondition(StatusState.AMENDMENT_DECLINED,
              (ConditionProvider cp) -> cp::isAmendmentDeclined),
      new StatusStateWithCondition(StatusState.AMENDMENT_CONFIRMED,
              (ConditionProvider cp) -> cp::isAmendmentConfirmed),
      new StatusStateWithCondition(StatusState.AMENDMENT_REQUEST_SENT,
              (ConditionProvider cp) -> cp::isAmendmentRequestSent),
      new StatusStateWithCondition(StatusState.NST_MATCHING_FAILED,
              (ConditionProvider cp) -> cp::isNstMatchingFailed),
      new StatusStateWithCondition(StatusState.ORDER_REQUEST_SENT,
              (ConditionProvider cp) -> cp::isOrderRequestSent)
  );

  static List<StatusDefinition> getStatusDefinitions(
      Map<TransferPath, ConditionProvider> conditionProviderByTargetSystem) {
    return STATUS_STATES_WITH_CONDITIONS
        .stream()
        .map(statusStateWithCondition -> getStatusDefinitionFor(conditionProviderByTargetSystem,
            statusStateWithCondition))
        .toList();
  }

  private static StatusDefinition getStatusDefinitionFor(
      Map<TransferPath, ConditionProvider> conditionProviderByTargetSystem,
      StatusStateWithCondition stateWithCondition) {
    StatusConditions conditions = StatusDefinitionFactory.getStatusConditionsFor(
        conditionProviderByTargetSystem, stateWithCondition.statusConditionFunction()
    );
    return StatusDefinition.createOf(stateWithCondition.statusState(), conditions);
  }

  private static StatusConditions getStatusConditionsFor(
      Map<TransferPath, ConditionProvider> conditionProviderByTargetSystem,
      Function<ConditionProvider, StatusCondition> statusConditionFunction) {
    StatusConditions statusConditions = StatusConditions.create();
    conditionProviderByTargetSystem
        .forEach((targetSystem, conditionProvider) -> statusConditions
            .add(targetSystem, statusConditionFunction.apply(conditionProvider)));
    return statusConditions;
  }


  record StatusStateWithCondition(StatusState statusState,
                                  Function<ConditionProvider, StatusCondition> statusConditionFunction) {

  }
}
