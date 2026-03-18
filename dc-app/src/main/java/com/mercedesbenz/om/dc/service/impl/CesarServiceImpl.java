package com.mercedesbenz.om.dc.service.impl;

import com.mercedesbenz.om.common.dto.cesar.OrderInfo;
import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.cesar.OrderResponse;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.mapper.CesarReplicationDataMapper;
import com.mercedesbenz.om.common.mapper.CesarResponseMapper;
import com.mercedesbenz.om.common.service.CesarFailureService;
import com.mercedesbenz.om.common.service.CesarMessageService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.dc.replication.CesarProcessHelper;
import com.mercedesbenz.om.dc.service.CesarService;
import java.util.Arrays;
import java.util.Objects;

import static com.mercedesbenz.om.common.util.OmConstants.*;
import static java.util.Objects.nonNull;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;


@Slf4j
@Service
@RequiredArgsConstructor
public class CesarServiceImpl implements CesarService {

  private final OrderService orderService;
  private final CesarProcessHelper cesarProcessHelper;
  private final CesarMessageService cesarMessageService;
  private final CesarFailureService cesarFailureService;

  
  @Override
  @Transactional
  public void processReplication(OrderReplication replication) {
    if (Objects.nonNull(replication) && isValidDataForCesarReplication(replication)) {
      try {
        cesarMessageService
            .save(CesarReplicationDataMapper.INSTANCE.toModel(replication));
        Optional.ofNullable(replication.getOrderInfo())
                .ifPresent(orderInfo -> {
                  String orderNum = orderInfo.getCustomerOrderNumber();
                  String commissionNumber = orderInfo.getCommissionNumber();
                  boolean isSpain=ES.equalsIgnoreCase(replication.getCountryPlant());
                  Optional<Order> foundOrder = isSpain ?
                          orderService.findByCommissionNumber(commissionNumber) :
                          orderService.findByOrderNumber(orderNum);

                  foundOrder.ifPresentOrElse(
                          order -> {
                        	  if(checkToAllowReplicationAndResponse(isSpain,order)) {
                        		  replicate(replication, order);
                        	  }                	 
                          },
                          () -> handleNoOrderWhenReplicating(orderNum, commissionNumber)
                      );
                });

      } catch (Exception exp) {
        handleReplicationException(replication, exp);
        log.info("Transaction Rollback started");
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        log.info("Transaction Rollback ended");
      }
    }
  }
  private boolean isValidDataForCesarReplication(OrderReplication replication) {
        if(nonNull(replication.getOrderInfo()) &&
                "LFOP".equals(replication.getOrderInfo().getPrimaryStatus()) &&
                "N".equals(replication.getOrderInfo().getIdrIndicator())) {
            return false;
        }
        return true;
    }
	private boolean checkToAllowReplicationAndResponse(boolean isSpain, Order order) {
		if (isSpain) {
			var isTriggerd = nonNull(order.getTransferRequestTimestamp());
			if (isTriggerd) {
				log.info("Order is already triggerd to Cesar. CommissionNumber: {}", order.getNumber());
			} else {
				log.info("Order is not yet triggerd to Cesar. CommissionNumber: {}", order.getNumber());
			}
			return isTriggerd;
		}
		return true;
	}

private void handleReplicationException(OrderReplication replication, Exception exp) {
    OrderInfo orderInfo = replication.getOrderInfo();
    log.error(
        "Replication for order with customerOrderNumber={} and commissionNumber={} failed. Reason={}",
        orderInfo.getCustomerOrderNumber(), orderInfo.getCommissionNumber(), exp.getMessage());
    logFailureDetails(exp);
    saveCesarReplicationFailure(replication, exp.getMessage());
    LogUtil.clearTags();
  }

  private static void logFailureDetails(Exception exp) {
	log.info("Detailed Exception : {}",exp);
    log.info("Cause: ", exp.getCause());
    log.info("Stack: {}", Arrays.toString(exp.getStackTrace()));
  }

  private static void handleNoOrderWhenReplicating(String orderNum, String commissionNumber) {
    log.error(
        "Order not found for Cesar Replication with CustomerOrderNumber {}, commissionNumber {} ",
        orderNum,  commissionNumber);
    LogUtil.clearTags();
  }

  private void replicate(OrderReplication replicationData, Order order) {
    initializeReplicationLogTags(order);
    cesarProcessHelper.updateOrderWithCesarReplicationData(order, replicationData);
    LogUtil.logEnd();
  }

  
  @Override
  @Transactional
  public void processResponse(OrderResponse response) {
    if (Objects.nonNull(response)) {
      try {
        cesarMessageService.save(CesarResponseMapper.INSTANCE.toModel(response));
        Optional.ofNullable(response.getOrderInfo())
                .ifPresent(orderInfo -> {
                  String orderNum = orderInfo.getCustomerOrderNumber();
                  String commissionNumber = orderInfo.getCommissionNumber();
                  boolean isSpain=ES.equalsIgnoreCase(response.getCountryPlant());
                  Optional<Order> foundOrder = isSpain ?
                          orderService.findByCommissionNumber(commissionNumber) :
                          orderService.findByOrderNumber(orderNum);

                  foundOrder.ifPresentOrElse(
                          order -> {
                        	  if(checkToAllowReplicationAndResponse(isSpain,order)) {
                        		  update(response, order);
                        	  } 	  
                          },
                          () -> handleNoOrderWhenUpdating(orderNum, commissionNumber));
                });

      } catch (Exception exp) {
        handleResponseUpdateException(response, exp);
        log.info("Transaction Rollback started");
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        log.info("Transaction Rollback ended");
      }
    }
  }

  private void handleResponseUpdateException(OrderResponse response, Exception exp) {
    Optional.ofNullable(response.getOrderInfo())
            .ifPresent(orderInfo -> {
              log.error(
                  "Response for order with customerOrderNumber={} and commissionNumber={} failed. Reason={}",
                  orderInfo.getCustomerOrderNumber(), orderInfo.getCommissionNumber(),
                  exp.getMessage());
              logFailureDetails(exp);
              saveCesarResponseFailure(response, exp.getMessage());
            });
    LogUtil.clearTags();
  }

  private static void handleNoOrderWhenUpdating(String orderNum, String commissionNumber) {
    log.error("Order not found for Cesar Response with CustomerOrderNumber {}, commissionNumber {}",
        orderNum, commissionNumber);
    LogUtil.clearTags();
  }

  private void update(OrderResponse orderResponseDto, Order order) {
    initializeResponseLogTags(order);
    cesarProcessHelper.setCesarResponse(order, orderResponseDto);
    LogUtil.logEnd();
  }

  private void saveCesarResponseFailure(OrderResponse orderResponseDto, String message) {
    cesarFailureService.handleCesarResponseFailure(orderResponseDto, message);

  }

  private void saveCesarReplicationFailure(OrderReplication replicationData, String message) {
    cesarFailureService.handleCesarReplicationFailure(replicationData, message);
  }

  private static void initializeResponseLogTags(Order order) {
    initializeLogTags(order, SUBPROCESS_RESPONSE);
  }

  private static void initializeReplicationLogTags(Order order) {
    initializeLogTags(order, SUBPROCESS_REPLICATE);
  }

  private static void initializeLogTags(Order order, String subprocess) {
    LogUtil.initializeTags(
        String.valueOf(order.getId()),
        order.getExternalReferenceNumber(),
        order.getBrand()
             .getId(),
        PROCESS_CESAR,
        subprocess,
        TYPE_ORDER
    );
  }
}
