package com.mercedesbenz.om.common.order.status;

import com.mercedesbenz.om.common.entity.Order;

interface ConditionProvider {

  boolean isInvoiceSent(Order order);

  boolean isVehicleDispatched(Order order);

  boolean isProductionCompleted(Order order);

  boolean isVehicleInProduction(Order order);

  boolean isDeliveryDateChanged(Order order);

  boolean isConfigChanged(Order order);

  boolean isNewDealRequired(Order order);

  boolean isFactoryOrderConfirmed(Order order);

  boolean isFactoryOrderNotConfirmed(Order order);

  boolean isWorkbox(Order order);

  boolean isCreated(Order order);

  boolean isValidationFailed(Order order);

  boolean isTransmissionFailed(Order order);

  boolean isCreationRequestSent(Order order);

  boolean isGcPending(Order order);

  boolean isInvalidOrder(Order order);

  boolean isNotBuildable(Order order);

  boolean isNewOrder(Order order);

  boolean isVersionMismatch(Order order);
  
  boolean isOrderMatchingFailed(Order order);
  
  boolean isAmendmentDeclined(Order order);
  
  boolean isAmendmentRequestSent(Order order);
  
  boolean isAmendmentConfirmed(Order order);
  
  boolean isNstMatchingFailed(Order order);

  boolean isOrderRequestSent(Order order);

}
