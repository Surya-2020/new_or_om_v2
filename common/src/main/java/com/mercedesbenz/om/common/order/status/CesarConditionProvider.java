package com.mercedesbenz.om.common.order.status;

import static com.mercedesbenz.om.common.order.status.ConfigChecker.areOptionsAndApprovedOptionsNotEqual;
import static com.mercedesbenz.om.common.order.status.DeliveryDateChangeChecker.hasDeliveryDateChanged;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_FACTORY_ORDER_CONFIRMED_STATUS;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_FACTORY_ORDER_NOT_CONFIRMED_STATUS;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_FACTORY_ORDER_STATUS_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_PRIMARY_STATUS_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_PRODUCTION_COMPLETED_CODE_VALUES;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_SECONDARY_STATUS_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_VEHICLE_IDENTIFIER_EXISTS;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_VEHICLE_IDENTIFIER_NONEXISTENT;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_VEHICLE_IN_PRODUCTION_CODE_VALUES;
import static com.mercedesbenz.om.common.util.OmConstants.PRICE_CHANGED_ERROR;
import static java.util.Objects.nonNull;

import com.mercedesbenz.om.common.entity.Order;
import java.util.List;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

class CesarConditionProvider implements ConditionProvider {

  private static final List<String> CESAR_VALIDATION_FAILED_ERROR_CODES = List.
      of("E01", "E02", "E03", "E04","E05","E06","E07", "E08","E13","E14");

  private static boolean hasPriceChanged(Order order) {
    String errorReason = order.getErrorReason();
    return nonNull(errorReason) && errorReason.contains(PRICE_CHANGED_ERROR);
  }

  private static boolean isCesarPrimaryStatusFactoryOrderConfirmed(Order order) {
    return CESAR_FACTORY_ORDER_CONFIRMED_STATUS
        .equals(getMetadataValueOrDefaultEmpty(order, CESAR_PRIMARY_STATUS_KEY));
  }

  private static boolean isCesarPrimaryStatusFactoryOrderNotConfirmed(Order order) {
    return CESAR_FACTORY_ORDER_NOT_CONFIRMED_STATUS
        .equals(getMetadataValueOrDefaultEmpty(order, CESAR_PRIMARY_STATUS_KEY));
  }


  private static boolean hasVehicleIdentifier(Order order) {
    return CESAR_VEHICLE_IDENTIFIER_EXISTS
        .equals(MapUtils
            .emptyIfNull(order.getMetadata())
            .getOrDefault(CESAR_SECONDARY_STATUS_KEY, CESAR_VEHICLE_IDENTIFIER_NONEXISTENT));
  }

  private static String getCesarFactoryOrderStatus(Order order) {
    return String.valueOf(getMetadataValueOrDefaultEmpty(order, CESAR_FACTORY_ORDER_STATUS_KEY));
  }

  private static String getMetadataValueOrDefaultEmpty(Order order, String metadataKey) {
    return MapUtils.emptyIfNull(order.getMetadata())
                   .getOrDefault(metadataKey, StringUtils.EMPTY);
  }

  @Override
  public boolean isInvoiceSent(Order order) {
	  if(order.getBrand().isOrganizationLevelEs()) {
		  return false;
	  }
    return nonNull(order.getInvoiceDate());
  }

  @Override
  public boolean isVehicleDispatched(Order order) {
    return !isCesarPrimaryStatusFactoryOrderNotConfirmed(order)
        && !hasVehicleIdentifier(order)
        && nonNull(order.getVehicleDispatchDate());
  }

  @Override
  public boolean isProductionCompleted(Order order) {
    return !isCesarPrimaryStatusFactoryOrderNotConfirmed(order)
        && !hasVehicleIdentifier(order)
        && (nonNull(order.getVehicleProductionEndDate())
        || CESAR_PRODUCTION_COMPLETED_CODE_VALUES.contains(getCesarFactoryOrderStatus(order)));
  }

  @Override
  public boolean isVehicleInProduction(Order order) {
    return !isCesarPrimaryStatusFactoryOrderNotConfirmed(order)
        && !hasVehicleIdentifier(order)
        && CESAR_VEHICLE_IN_PRODUCTION_CODE_VALUES.contains(getCesarFactoryOrderStatus(order));
  }

  @Override
  public boolean isDeliveryDateChanged(Order order) {
    return !isCesarPrimaryStatusFactoryOrderNotConfirmed(order)
        && !hasVehicleIdentifier(order)
        && hasDeliveryDateChanged(order);
  }

  @Override
  public boolean isConfigChanged(Order order) {
	  if(order.getBrand().isOrganizationLevelEs()) {
		  return !isCesarPrimaryStatusFactoryOrderNotConfirmed(order)
			        && !hasVehicleIdentifier(order) && areOptionsAndApprovedOptionsNotEqual(order);
	  }
    return false;
  }

  @Override
  public boolean isNewDealRequired(Order order) {
	 if( order.getBrand().isOrganizationLevelEs()) {
		 return false;
	 }
    return !isCesarPrimaryStatusFactoryOrderNotConfirmed(order)
        && !hasVehicleIdentifier(order)
        && (hasPriceChanged(order) || areOptionsAndApprovedOptionsNotEqual(order));
  }

  @Override
  public boolean isFactoryOrderConfirmed(Order order) {
    return nonNull(order.getReplicationTimestamp())
        && isCesarPrimaryStatusFactoryOrderConfirmed(order)
        && !hasVehicleIdentifier(order);
  }

  @Override
  public boolean isFactoryOrderNotConfirmed(Order order) {
    return isCesarPrimaryStatusFactoryOrderNotConfirmed(order)
        && !hasVehicleIdentifier(order);
  }

  @Override
  public boolean isWorkbox(Order order) {
    return hasVehicleIdentifier(order);
  }

  @Override
  public boolean isCreated(Order order) {
    return false;
  }

  @Override
  public boolean isValidationFailed(Order order) {
    String errorReason = order.getErrorReason();
    return nonNull(errorReason)
        && CESAR_VALIDATION_FAILED_ERROR_CODES.stream()
                                              .anyMatch(errorReason::contains);
  }

  @Override
  public boolean isTransmissionFailed(Order order) {
	return nonNull(order.getTransmissionFailure()) && order.getTransmissionFailure();
  }

  @Override
  public boolean isCreationRequestSent(Order order) {
    return nonNull(order.getTransferRequestTimestamp());
  }

  @Override
  public boolean isGcPending(Order order) {
    return false;
  }

  @Override
  public boolean isInvalidOrder(Order order) {
    return false;
  }

  @Override
  public boolean isNotBuildable(Order order) {
    return false;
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
