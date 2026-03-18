package com.mercedesbenz.om.dc.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.*;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.mercedesbenz.om.common.dto.vandc.Afab;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.order.status.TransferPathProvider;
import com.mercedesbenz.om.common.service.FailedVandcReplicationService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.OrderTransferService;
import com.mercedesbenz.om.common.service.VanDCDataService;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.dc.replication.VanBdiReplicationData;
import com.mercedesbenz.om.dc.service.OrderReplicationService;
import com.mercedesbenz.om.dc.service.VanBDIService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
@RequiredArgsConstructor
public class VanBDIServiceImpl implements VanBDIService {

  private static final String VERSION_MISMATCH_CODE = "0004";
  private static final String VERSION_NUM_IN_ORDER="Version Number is in order";
  private static final String VERSION_NUM_NOT_IN_ORDER="Version Number is not in order";
  private static final long NO_PROCESS_COUNT = 0L;
  private static final String ORDER_IN_PRODUCTIVE_STATE="Order is Productive eligible for replication process";
  private static final String ORDER_NOT_IN_PRODUCTIVE_STATE="Order is not Productive and not eligible for replication process";
  private static final String ORDER_NOT_RESTORED_MSG="Amended Order is not restored not eligible for response and replication process";
  private static final String VERSION_MISMATCH_MSG_PROCESS="Version mismatch message will be processed.  returnCode- {} , commissionNumber- {} , versionNumber- {}";
  private static final String VERSION_MISMATCH_MSG_PROCESSED="Version mismatch message is already processed.  returnCode- {} , commissionNumber- {} , versionNumber- {}";
  private static final String VERSION_MISMATCH_MSG_NOT_PROCESSED="Version mismatch message is not yet processed.  returnCode- {} , commissionNumber- {} , versionNumber- {}";
  private final OrderService orderService;
  private final OrderReplicationService replicationService;
  private final VanDCDataService vanDCDataService;
  private final TransferPathProvider transferPathProvider;
  private final FailedVandcReplicationService failedVandcReplicationService;
  private final OrderTransferService orderTransferService;

  private static boolean isAfabProcessCountUnderTheLimit(Order order) {
    return Optional.ofNullable(order.getAfabProcessCount())
                   .orElse(NO_PROCESS_COUNT) <= AMENDMENT_RETRY_LIMIT;
  }

  private static boolean isVersionIncorrect(Order order) {
    OrderStatus status = order.getStatus();
    return StatusState.VERSION_MISMATCH.equals(status.getState())
        || VERSION_MISMATCH_CODE.equals(getReturnCode(order));
  }

  private static String getReturnCode(Order order) {
    return MapUtils.emptyIfNull(order.getMetadata())
                   .get(RETURN_CODE_KEY);
  }

  private static Map<String, String> getMetadata(VanDCDataDto responseData, Order order) {
     Map<String,String> map=new HashMap<>();
     map.put(DISPOSITIVE_EQUALS_PRODUCTIVE_KEY, String.valueOf(responseData.isDispositiveEqualsProductive()));
     map.put(RETURN_CODE_KEY, responseData.getReturnCode());
     map.put(WORKBOX_KEY, responseData.getWorkbox());
	 if (nonNull(order.getMetadata()) && nonNull(MapUtils.emptyIfNull(order.getMetadata()).get(ORDER_CONFIRMATION_KEY))) {
			map.put(ORDER_CONFIRMATION_KEY, "true");
		}
     return map;
  }

  private static void closeLogTags() {
    LogUtil.logEnd();
  }

  private static void clearTags() {
    LogUtil.clearTags();
  }

  private static void initializeLogTags(Order order) {
    LogUtil.initializeTags(
        String.valueOf(order.getId()),
        order.getExternalReferenceNumber(),
        order.getBrand()
             .getId(),
        PROCESS_DC,
        SUBPROCESS_RESPONSE,
        TYPE_ORDER
    );
  }

  @Override
  @Transactional
  public void processReplication(VanDCDataDto replicationData, boolean fromKafka) {
		try {
			Optional.of(replicationData)
			.filter(this::isForVanBdiProcessing)
			.ifPresent(data -> replicate(data, fromKafka));
		} catch (Exception exp) {
			log.error("Exception occured in BDI replication flow commissionNumber: {} , stackTrace : {}",replicationData.getCommissionNumber(), Arrays.toString(exp.getStackTrace()));
			storeFailedMessage(replicationData, null, exp.getMessage());
			 log.info("Transaction Rollback started");
		      TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
		      log.info("Transaction Rollback ended");
		}
  }

  private boolean isForVanBdiProcessing(VanDCDataDto vanDCDataDto) {
    String customerNumber = vanDCDataDto.getCustomerNumber();
    boolean isVanBdiTransferPath = transferPathProvider
        .isCustomerNumberInVanBdiTransferPath(customerNumber);
    if (!isVanBdiTransferPath) {
      log.info(
          "VanDCDataDto with commissionNumber={} and customerNumber={} is not for VAN_BDI processing",
          vanDCDataDto.getCommissionNumber(), customerNumber);
    }
    return isVanBdiTransferPath;
  }
  private boolean isVanBdiOrderingMarketInScope(VanDCDataDto replicationData) {
        Afab afab = replicationData.getAfab();
        return nonNull(afab) && nonNull(afab.getOrderingMarket()) && VANBDI_MARKETS.contains(afab.getOrderingMarket());
  }

  private void replicate(VanDCDataDto vanDCDataDto, boolean fromKafka) {
      log.info("Order replication update start");
      if (isVanBdiOrderingMarketInScope(vanDCDataDto)) {
          var maybeOrder = orderService
                  .getForCommissionNumberActive(vanDCDataDto.getCommissionNumber());
          if(fromKafka) {
              maybeOrder.ifPresent(order -> {
                  vanDCDataService.saveRelevantVanBDIReplicationData(vanDCDataDto, order);
              });
              vanDCDataService.updatePreBookingIfDeleted(vanDCDataDto);
          }

          maybeOrder.filter(order -> isValidOrder(order))
                  .filter(order -> ignoreEventMessageIfNotSentToAfab(vanDCDataDto.getCommissionNumber(), order))
                  .filter(order -> checkVersionMismatchProcessed(vanDCDataDto.getReturnCode(), order, vanDCDataDto.getCommissionNumber(), vanDCDataDto.getVersionNumber()))
                  .filter(order -> isAmendOrderRestored(order))
                  .filter(order -> isVersionNumberInOrderForReplication(order.getVersionNumber(), vanDCDataDto.getVersionNumber(), order.getNumber()))
                  .ifPresent(order -> {
                      order.setMetadata(getMetadata(vanDCDataDto,order));
                      order.setSource(vanDCDataDto.getSource());
                      order.setVersionNumber(vanDCDataDto.getVersionNumber());
                      orderService.setStatusAndSave(order);
                      if (isVersionIncorrect(order)) {
                          retryOrderTransferIfNecessary(order);
                          orderService.setStatusAndSave(order);
                      } else if (isOrderProductive(order)) {
                          VanBdiReplicationData replicationData = VanBdiReplicationData.of(vanDCDataDto);
                          replicationService.replicate(replicationData);
                      }
                  });
      }else {
          String orderingMarket=Optional.ofNullable(vanDCDataDto.getAfab()).map(Afab::getOrderingMarket).orElse(null);
          log.info("VanBdi Ordering market is not in scope. CommissionNumber={}, OrderingMarket={} ",vanDCDataDto.getCommissionNumber(), orderingMarket);
      }
  }

	private boolean checkVersionMismatchProcessed(String returnCode, Order order, String commissionNum, String versionNum) {
	if(isNull(order.getAmendmentTimestamp()) && nonNull(order.getBrand()) && Boolean.TRUE.equals(order.getBrand().isPrebooking())) {
		boolean isVersionMismatch=VERSION_MISMATCH_CODE.equalsIgnoreCase(returnCode);
		var isProcessed= isVersionMismatch || Boolean.TRUE.equals(order.getVersionMismatchProcessed()) ;
		if(isProcessed) {
			if (isVersionMismatch)
				log.info(VERSION_MISMATCH_MSG_PROCESS,returnCode, commissionNum, versionNum);
			else
				log.info(VERSION_MISMATCH_MSG_PROCESSED,returnCode, commissionNum, versionNum);
		}else {
			log.info(VERSION_MISMATCH_MSG_NOT_PROCESSED,returnCode,commissionNum,versionNum );
		}
		return isProcessed;
	}
		return true;		
	}

	private boolean ignoreEventMessageIfNotSentToAfab(String commissionNumber, Order order) {
		if (isSentToAfabNotTriggered(order)) {
			return false;
		}
		return true;
	}
  
  private boolean isSentToAfabNotTriggered(Order order) {
	  return order.isOrderMatched() && !order.getCreatedInAfab();
  }

private boolean isVersionNumberInOrderForResponse(String oldVersionNum, String newVersionNum, String commissionNum) {
	var inOrder= isNull(oldVersionNum) || Long.compare(getLongValue(newVersionNum), getLongValue(oldVersionNum)) ==1;
	if(inOrder) {
		logVersionNumInOrder( oldVersionNum,  newVersionNum,  commissionNum, VERSION_NUM_IN_ORDER);
	}else {
		logVersionNumInOrder( oldVersionNum,  newVersionNum,  commissionNum, VERSION_NUM_NOT_IN_ORDER);
	}
	return inOrder;
}

    private boolean isVersionNumberInOrderForReplication(String oldVersionNum, String newVersionNum, String commissionNum) {
        var inOrder= isNull(oldVersionNum) || Long.compare(getLongValue(newVersionNum), getLongValue(oldVersionNum)) >=0;
        if(inOrder) {
            logVersionNumInOrder( oldVersionNum,  newVersionNum,  commissionNum, VERSION_NUM_IN_ORDER);
        }else {
            logVersionNumInOrder( oldVersionNum,  newVersionNum,  commissionNum, VERSION_NUM_NOT_IN_ORDER);
        }
        return inOrder;
    }

private void logVersionNumInOrder(String oldVersionNum, String newVersionNum, String commissionNum, String msg) {
	log.info(msg + ": commission No. {}, oldVersion No. {}, newVersion No. {} ", commissionNum,
			oldVersionNum, newVersionNum);
}

private Long getLongValue(String oldVersionNum) {
	return Optional.ofNullable(oldVersionNum).map(versionNum -> Long.parseLong(versionNum)).orElse(0L);
}

private boolean isOrderProductive(Order order) {
    OrderStatus orderStatus = order.getStatus();
    StatusState state = orderStatus.getState();
    boolean isOrderProductive= !(StatusState.WORKBOX.equals(state) || StatusState.AMENDMENT_DECLINED.equals(state)
        || StatusState.FACTORY_ORDER_NOT_CONFIRMED.equals(state));
	if (isOrderProductive) {
		log.info(ORDER_IN_PRODUCTIVE_STATE + " Commission No. {} , Status : {}", order.getNumber(), state);
	} else {
        log.info(ORDER_NOT_IN_PRODUCTIVE_STATE + " Commission No. {} , Status : {}",order.getNumber(), state);
	}	

    return isOrderProductive;
  }


	@Override
    @Transactional
    public void processResponse(VanDCDataDto responseData) {    
    try {
    	Optional.of(responseData)
        .filter(this::isForVanBdiProcessing)
        .ifPresentOrElse(vanDCDataDto -> processOrderUpdate(responseData),
            () -> log.info("VanBdi Response with commissionNumber: {} not relevant",
                responseData.getCommissionNumber()));
    	}catch(Exception exp) {
			log.error("Exception occured in BDI response flow for commissionNumber: {} , stackTrace: {} ",responseData.getCommissionNumber() ,Arrays.toString(exp.getStackTrace()));
			storeFailedMessage(responseData, null, exp.getMessage());
    	}
  }

  private void processOrderUpdate(VanDCDataDto responseData) {
    log.info("Order response update start");
      if (isVanBdiOrderingMarketInScope(responseData)) {
          var maybeOrder = orderService
                  .getForCommissionNumberActive(responseData.getCommissionNumber());
          maybeOrder.ifPresent(order -> {
              vanDCDataService.saveRelevantVanBDIResponseData(responseData, order);
          });
          vanDCDataService.updatePreBookingIfDeleted(responseData);
          maybeOrder.filter(order -> isValidOrder(order))
                  .filter(order -> ignoreReplyMessageIfNotSentToAfab(responseData.getCommissionNumber(), order))
                  .filter(order -> checkVersionMismatchProcessed(responseData.getReturnCode(), order, responseData.getCommissionNumber(), responseData.getVersionNumber()))
                  .filter(order -> isAmendOrderRestored(order))
                  .filter(order -> isVersionNumberInOrderForResponse(order.getVersionNumber(), responseData.getVersionNumber(), order.getNumber()))
                  .ifPresentOrElse(order -> update(responseData, order), () -> log.info(
                          "VanBdi message with commission number {} will not be processed",
                          responseData.getCommissionNumber()));
      }else {
          String orderingMarket=Optional.ofNullable(responseData.getAfab()).map(Afab::getOrderingMarket).orElse(null);
          log.info("VanBdi Ordering market is not in scope. CommissionNumber={}, OrderingMarket={} ",responseData.getCommissionNumber(), orderingMarket);
      }
   
  }


	private boolean ignoreReplyMessageIfNotSentToAfab(String commissionNumber, Order order) {
		if(isSentToAfabNotTriggered(order)) {
			return false;
		}
		return true;
	}

	private boolean isAmendOrderRestored(Order order) {
		if (nonNull(order.getAmendmentTimestamp())) {
			if ((nonNull(order.getStatus()) && !StatusState.AMENDMENT_DECLINED.equals(order.getStatus().getState()))) {
				return true;
			} else {
				logMessage(ORDER_NOT_RESTORED_MSG,order.getNumber());
				return false;
			}
		}
		return true;
	}

private void logMessage(String message, String commissionNumber) {
		log.info(message + ": {}", commissionNumber);
	}

private boolean isOrderConfirmationEnabled(Order order) {
	return String.valueOf(true).equals(
			MapUtils.emptyIfNull(order.getMetadata()).getOrDefault(ORDER_CONFIRMATION_KEY, StringUtils.EMPTY));
}


private void update(VanDCDataDto responseData, Order order) {
    try {
      initializeLogTags(order);
      log.info("Perform order response update for order with id={} and commissionNumber={}",
          order.getId(), order.getNumber());
      order.setMetadata(getMetadata(responseData,order));
      order.setSource(responseData.getSource());
      order.setVersionNumber(responseData.getVersionNumber());
      retryOrderTransferIfNecessary(order);
      orderService.setStatusAndSave(order);
      closeLogTags();
    } catch (Exception e) {
      var message = e.getMessage();
      log.error("Update for order with id={} and commissionNumber={} failed. Reason={}",
          order.getId(), order.getNumber(), message);
      log.info("Detailed", e);
      storeFailedMessage(responseData, order.getId(), message);
      log.info("Transaction Rollback started");
      TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
      log.info("Transaction Rollback ended");
      clearTags();
    }
  }

  private void retryOrderTransferIfNecessary(Order order) {
    String commissionNumber = order.getNumber();
    if (isOrderRetryable(order)) {
      log.info("Order with commission number {} will be retried for transfer, process count {}",
          commissionNumber, order.getAfabProcessCount());
      try {
        orderTransferService.transfer(order);
        order.setVersionMismatchProcessed(true);
      } catch (UnsupportedOperationException e) {
        log.info("Order with commission number {} cannot be send due to {}", commissionNumber,
            e.getMessage());
      }
    } else {
      log.info("Retry for order with commission number {} not necessary", commissionNumber);
    }
  }

	private static boolean isOrderRetryable(Order order) {
		return isVersionIncorrect(order)
				&& isAfabProcessCountUnderTheLimit(order);
	}
  

  private void storeFailedMessage(VanDCDataDto vanDCData, Long orderId, String message) {
    failedVandcReplicationService.handleMessageProcessingError(vanDCData, orderId, message);
  }

  private boolean isValidOrder(Order order) {
		if (nonNull(order.getStatus()) && (!StatusState.INVALID_ORDER.equals(order.getStatus().getState())
				|| !StatusState.NOT_BUILDABLE.equals(order.getStatus().getState()))) {
			logMessage("Valid Order", order.getNumber());
			return true;
		} else {
			logMessage("Invalid Order", order.getNumber());
			return false;
		}
	}
}
