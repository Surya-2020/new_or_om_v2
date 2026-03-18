package com.mercedesbenz.om.common.order.status;

import static com.mercedesbenz.om.common.util.OmConstants.DISPOSITIVE_EQUALS_PRODUCTIVE_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.RETURN_CODE_KEY;
import static com.mercedesbenz.om.common.order.option.OptionPicker.filterVisibleCodes;
import static java.util.Objects.nonNull;
import static org.apache.commons.collections4.MapUtils.emptyIfNull;

import com.mercedesbenz.om.common.entity.Order;
import java.util.Map;
import java.util.Optional;

class VanBdiConditionProvider extends RpaConditionProvider {

  private static final String FACTORY_ORDER_NOT_CONFIRMED_CODE = "9999";
  private static final String WORKBOX_CODE = "0008";
  private static final String FACTORY_ORDER_CONFIRMED_CODE = "0000";
  private static final String VERSION_MISMATCH_CODE = "0004";
  private static final int FIRST_VERSION_MISMATCH_PROCESS_COUNT = 1;
  private static final int SECOND_VERSION_MISMATCH_PROCESS_COUNT = 2;

  @Override
  public boolean isFactoryOrderNotConfirmed(Order order) {
    return FACTORY_ORDER_NOT_CONFIRMED_CODE.equals(getReturnCode(order));
  }
  
  @Override
	public boolean isConfigChanged(Order order) {	
		if(nonNull(order.getAmendmentTimestamp())) {
			return !isFactoryOrderNotConfirmed(order) && !isWorkbox(order) && !isVersionMismatch(order) && (!filterVisibleCodes(order.getAddedOptions()).isEmpty() || !filterVisibleCodes(order.getRemovedOptions()).isEmpty()) ;
		}else {
			return !isFactoryOrderNotConfirmed(order) && !isWorkbox(order) && !isVersionMismatch(order) && super.isConfigChanged(order);
		}
				
	}
  
  @Override
	public boolean isDeliveryDateChanged(Order order) {		
		return !isFactoryOrderNotConfirmed(order) && !isWorkbox(order)
				&& !isVersionMismatch(order) && super.isDeliveryDateChanged(order);
	}

  @Override
  public boolean isFactoryOrderConfirmed(Order order) {
    return isDispositiveEqualsProductive(order)
        && FACTORY_ORDER_CONFIRMED_CODE.equals(getReturnCode(order));
  }

  @Override
  public boolean isWorkbox(Order order) {
    return (!isDispositiveEqualsProductive(order)
        && FACTORY_ORDER_CONFIRMED_CODE.equals(getReturnCode(order)))
        || WORKBOX_CODE.equals(getReturnCode(order));
  }

  @Override
  public boolean isVersionMismatch(Order order) {
    return VERSION_MISMATCH_CODE.equals(getReturnCode(order))
        && ((isProcessedMoreThanOnce(order) && nonNull(order.getReplicationTimestamp()))
        || isProcessedMoreThanTwice(order));
  }
  
  @Override
	public boolean isTransmissionFailed(Order order) {		
		return nonNull(order.getTransmissionFailure()) && order.getTransmissionFailure();
	}
  
  @Override
  public boolean isAmendmentDeclined(Order order) {	
	 return nonNull(order.getAmendmentTimestamp()) && isFactoryOrderNotConfirmed(order);
	}
  
  @Override
  public boolean isAmendmentConfirmed(Order order) {
	 return nonNull(order.getAmendmentTimestamp()) && isFactoryOrderConfirmed(order);
	}
  
  @Override
  public boolean isAmendmentRequestSent(Order order) {
	 return nonNull(order.getAmendmentTimestamp());
	}
  
  @Override
  public boolean isCreated(Order order) {
	 return false;
	}
  
  @Override
  public boolean isCreationRequestSent(Order order) {
	 return false;
    }
  
  @Override
  public boolean isOrderRequestSent(Order order) {
	  return nonNull(order.getTransferTimestamp());
	}

  private boolean isProcessedMoreThanTwice(Order order) {
    return getAfabProcessCountFor(order) > SECOND_VERSION_MISMATCH_PROCESS_COUNT;
  }

  private static Long getAfabProcessCountFor(Order order) {
    return Optional.ofNullable(order.getAfabProcessCount())
                   .orElse(0L);
  }

  private static boolean isDispositiveEqualsProductive(Order order) {
    Map<String, String> metadata = emptyIfNull(order.getMetadata());
    return Boolean.TRUE.toString()
                       .equals(metadata.get(DISPOSITIVE_EQUALS_PRODUCTIVE_KEY));
  }

  private static boolean isProcessedMoreThanOnce(Order order) {
    return getAfabProcessCountFor(order) > FIRST_VERSION_MISMATCH_PROCESS_COUNT;
  }

  private static String getReturnCode(Order order) {
    return emptyIfNull(order.getMetadata()).get(RETURN_CODE_KEY);
  }
}
