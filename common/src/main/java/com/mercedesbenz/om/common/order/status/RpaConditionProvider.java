package com.mercedesbenz.om.common.order.status;

import static com.mercedesbenz.om.common.order.status.ConfigChecker.areOptionsAndApprovedOptionsNotEqual;
import static com.mercedesbenz.om.common.order.status.DeliveryDateChangeChecker.hasDeliveryDateChanged;
import static com.mercedesbenz.om.common.util.OmConstants.ABH_LEGACY_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.CCS_BBC_FAILURE;
import static com.mercedesbenz.om.common.util.OmConstants.PORTFOLIO_MODEL_NOT_BUILDABLE;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.util.OmConstants;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

class RpaConditionProvider implements ConditionProvider {

  private static final int NOT_EXECUTED_PROCESS_COUNT = 0;

  private static boolean isNotBuildable(String errorReason) {
    return StringUtils.isNotBlank(errorReason)
        && (errorReason.startsWith(CCS_BBC_FAILURE)
        || errorReason.startsWith(PORTFOLIO_MODEL_NOT_BUILDABLE));
  }

  private static boolean isAbhOrder(List<VehicleConfigurationEquipmentDto> options) {
    return options.stream()
                  .anyMatch(e -> ABH_LEGACY_CODE_TYPE.equals(e.getLegacyCodeType()));
  }

  @Override
  public boolean isInvoiceSent(Order order) {
    return nonNull(order.getInvoiceDate());
  }

  @Override
  public boolean isVehicleDispatched(Order order) {
    return nonNull(order.getVehicleDispatchDate());
  }

  @Override
  public boolean isProductionCompleted(Order order) {
    return nonNull(order.getVehicleProductionEndDate());
  }

  @Override
  public boolean isVehicleInProduction(Order order) {
    return nonNull(order.getVehicleProductionStartDate());
  }

  @Override
  public boolean isDeliveryDateChanged(Order order) {
    return hasDeliveryDateChanged(order);
  }

  @Override
  public boolean isConfigChanged(Order order) {
    return areOptionsAndApprovedOptionsNotEqual(order);
  }

  @Override
  public boolean isNewDealRequired(Order order) {
    return false;
  }

  @Override
  public boolean isFactoryOrderConfirmed(Order order) {
    return nonNull(order.getReplicationTimestamp());
  }

  @Override
  public boolean isFactoryOrderNotConfirmed(Order order) {
    return StringUtils.equals(OmConstants.DISP, order.getHinweis());
  }

  @Override
  public boolean isWorkbox(Order order) {
    String hinweis = order.getHinweis();
    return StringUtils.isNotBlank(hinweis)
        && !StringUtils.equals(OmConstants.DISP, hinweis);
  }

  @Override
  public boolean isCreated(Order order) {
    return nonNull(order.getTransferTimestamp())
        || order.getCreatedInAfab();
  }

  @Override
  public boolean isValidationFailed(Order order) {
    return false;
  }

  @Override
  public boolean isTransmissionFailed(Order order) {
    return nonNull(order.getAfabProcessCount())
        && order.getAfabProcessCount() > NOT_EXECUTED_PROCESS_COUNT
        && (isNull(order.getTransferTimestamp()) && !order.getCreatedInAfab());
  }

  @Override
  public boolean isCreationRequestSent(Order order) {
    return nonNull(order.getTransferRequestTimestamp());
  }

  @Override
  public boolean isGcPending(Order order) {
    return isAbhOrder(order.getOptions());
  }

  @Override
  public boolean isInvalidOrder(Order order) {
    return StringUtils.isNotBlank(order.getErrorReason());
  }

  @Override
  public boolean isNotBuildable(Order order) {
    return isNotBuildable(order.getErrorReason());
  }

  @Override
  public boolean isNewOrder(Order order) {
    return true;
  }

  @Override
  public boolean isVersionMismatch(Order order) {
    return false;
  }
  
  @Override
  public boolean isOrderMatchingFailed(Order order) {
    return false;
  }
  
  @Override
  public boolean isAmendmentDeclined(Order order) {
	return false;
  }
  
  @Override
  public boolean isAmendmentRequestSent(Order order) {
	return false;
  }
  
  @Override
  public boolean isAmendmentConfirmed(Order order) {
	return false;
 }

@Override
public boolean isNstMatchingFailed(Order order) {
	return false;
}

  @Override
  public boolean isOrderRequestSent(Order order) {
	 return false;
 }


}
