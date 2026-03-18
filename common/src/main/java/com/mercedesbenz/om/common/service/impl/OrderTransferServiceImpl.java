package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.repository.AfabOrderQueueRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.OrderCesarCreationService;
import com.mercedesbenz.om.common.service.OrderTransferService;
import com.mercedesbenz.om.common.service.OrderVanBdiAmendmentService;
import static java.util.Objects.nonNull;
import com.mercedesbenz.om.common.service.OrderVanBdiCreationService;
import com.mercedesbenz.om.common.util.OrderConfirmationUtils;

import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderTransferServiceImpl implements OrderTransferService {

  private static final long PRIORITY_ONE = 1L;

  private final OrderVanBdiAmendmentService orderVanBdiAmendmentService;
  private final OrderVanBdiCreationService orderVanBdiCreationService;
  private final OrderCesarCreationService orderCesarCreationService;
  private final AfabOrderQueueRepository afabOrderQueueRepository;
  private final BrandService brandService;

  private void transferWithRpa(Order order) {
    QueueType queueType = getQueueType(order.getBrand());
    AfabOrderQueue task = getTaskFor(order, queueType);
    afabOrderQueueRepository.save(task);
    log.info("Queue task for order with id={} and commission number={} was placed", order.getId(),
        order.getNumber());
  }



  @Override
  public void transfer(Order order) {
	order.setTransferRequestTimestamp(Instant.now());
    if (isForVanBdiTransfer(order)) {
      log.info("VanBDI transfer execution for commission number={}", order.getNumber());    
      transferWithVanBdi(order);
    }else {
	  log.info("RPA transfer execution for commission number={}", order.getNumber());
	  transferWithRpa(order);
    }
  }
  
  @Override
  public void transferWithCesar(Order order, BrandAdditionalOrderInfo brandFeatures, CustomerInfo customerinfo) {
  	if(isForCesarTransfer(order)) {
  	     log.info("Cesar transfer execution for commission number={}", order.getNumber());    
  		 orderCesarCreationService.create(order,brandFeatures,customerinfo);	  
  	}	
  }


private boolean isForCesarTransfer(Order order) {
	return brandService.isCesarTransferBrand(order);	
  }



private void transferWithVanBdi(Order order) {
    Brand brand = order.getBrand();
    if (brand.isPrebooking() || nonNull(order.getAmendmentTimestamp()) || OrderConfirmationUtils.isOrderConfirmationEnabled(order) ) {
      orderVanBdiAmendmentService.amend(order);
    } else {
      orderVanBdiCreationService.create(order);
    } 
  }

  private boolean isForVanBdiTransfer(Order order) {
    return brandService.isVanBdiTransferBrand(order);
  }

  private QueueType getQueueType(Brand brand) {
    QueueType queueType;
    if (brand.isPrebooking()) {
      queueType = QueueType.AMENDMENT;
    } else if (brand.isEnhancedPrebooking()) {
      queueType = QueueType.ENHANCED_AMENDMENT;
    } else {
      queueType = QueueType.CREATION;
    }
    return queueType;
  }

  private static AfabOrderQueue getTaskFor(Order order, QueueType queueType) {
    return AfabOrderQueue.builder()
                         .orderId(order.getId())
                         .type(queueType)
                         .priority(PRIORITY_ONE)
                         .build();
  }

}
