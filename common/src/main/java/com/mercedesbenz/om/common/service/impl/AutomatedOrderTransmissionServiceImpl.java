package com.mercedesbenz.om.common.service.impl;


import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.exception.CesarMandatoryFieldException;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.AutomatedOrderTransmissionService;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import com.mercedesbenz.om.common.service.OrderStatusService;
import com.mercedesbenz.om.common.service.OrderTransferService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.util.ValidationUtils;

import jakarta.persistence.PersistenceException;
import static com.mercedesbenz.om.common.util.OmConstants.BULK_ORDER_REQUEST;
import static com.mercedesbenz.om.common.util.OmConstants.AUTOMATED_ERROR_MSG;
import static org.apache.commons.lang3.StringUtils.EMPTY;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AutomatedOrderTransmissionServiceImpl implements AutomatedOrderTransmissionService {

  private final OrderTransferService orderTransferService;
  private final OrderStatusService orderStatusService;
  private final BrandOrderInfoService brandOrderInfoService;
  private final SessionFactory sessionFactory;
  private final AuthorityHelper authorityHelper;

  List<Order> filterAFABOrdersForAutomatedTransmission(List<Order> orders) {
    return orders.stream()
                 .filter(Objects::nonNull)
//                 .filter(order -> BooleanUtils.isFalse(order.getBrand()
//                                                            .isPrebooking()))
                 .filter(order -> Objects.isNull(order.getTransferRequestTimestamp()))
                 .filter(order -> BooleanUtils.isNotTrue(order.getAbhRelevant()))
                 .filter(order -> StringUtils.isNotBlank(order.getNumber()))
                 .filter(AutomatedOrderTransmissionServiceImpl::isNewOrderRequest)
                 .toList();
  }

  private static boolean isNewOrderRequest(Order order) {
    return StatusState.NEW_ORDER_REQUEST_RECEIVED
        .equals(order.getStatus()
                     .getState());
  }



@Override
  public void transmitOrders(Long brandId, List<Order> orders) {
    BrandAdditionalOrderInfo brandFeatures = brandOrderInfoService.getOrderTransmissionSettings(
        brandId);
    if (isOrderTransmissionEnabled(brandFeatures)) {
      filterAFABOrdersForAutomatedTransmission(orders).forEach(order -> {
        try {
          orderTransferService.transfer(order);
          order.setStatus(orderStatusService.determineStatus(order));
        } catch (Exception e) {
          log.error(AUTOMATED_ERROR_MSG, order.getId(),
              e.getMessage());
        }
      });
    }
  }

  @Override
	public void transmitOrdersUsingStatelessSession(Long brandId, List<Order> orders, boolean isBulkOrder) {
	    BrandAdditionalOrderInfo brandFeatures = brandOrderInfoService.getOrderTransmissionSettings(
		        brandId);
		    if (isOrderTransmissionEnabled(brandFeatures)) {
		      filterAFABOrdersForAutomatedTransmission(orders).forEach(order -> {
		        try {
		        	transferAndUpdateOrder(order,isBulkOrder);
		        } catch (Exception e) {
		          log.error(AUTOMATED_ERROR_MSG, order.getId(),
		              e.getMessage());
		        	        }
		      });
		    }
		}
  
    @Override
	public void transmitOrdersToCesarViaDeliveryPlan(BrandAdditionalOrderInfo brandFeatures , List<Order> orders, CustomerInfo customerInfo) {
		    if (isOrderTransmissionEnabled(brandFeatures)) {
		      filterAFABOrdersForAutomatedTransmission(orders).forEach(order -> {  
		    	  try {
		        	transferAndUpdateOrder(order,brandFeatures,customerInfo);	
		    	  } catch (Exception e) {
			          log.error(AUTOMATED_ERROR_MSG, order.getId(),
			              e.getMessage());
			        	        }
		      });
		    }
	}
  
    @Override
	public void transmitOrdersToCesar(BrandAdditionalOrderInfo brandFeatures, List<Order> orders,CustomerInfo customerInfo) {
        if (isOrderTransmissionEnabled(brandFeatures)) {
		      filterAFABOrdersForAutomatedTransmission(orders).forEach(order -> {
		       		  validateFields(order);
		        	  orderTransferService.transferWithCesar(order,brandFeatures,customerInfo);
		              order.setStatus(orderStatusService.determineStatus(order));
		      });
		    }		
	}
  
	private void validateFields(Order order) {
		var emptyFields=ValidationUtils.validateOrderFields(new ArrayList<>(), order);
		if (!emptyFields.isEmpty()) {
			log.error("Missing some mandatory fields {} for creating cesar request payload. OrderId : {} ",
					emptyFields,order.getId());
			throw new CesarMandatoryFieldException(EMPTY, String.join(OmConstants.COMMA, emptyFields));
		}
	}

	public void transferAndUpdateOrder(Order order, BrandAdditionalOrderInfo brandFeatures, CustomerInfo customerInfo) {
		orderTransferService.transferWithCesar(order,brandFeatures,customerInfo);
		order.setStatus(orderStatusService.determineStatus(order));
		update(order, false);	
}

	public void transferAndUpdateOrder(Order order, boolean isBulkOrder) {
		orderTransferService.transfer(order);
		order.setStatus(orderStatusService.determineStatus(order));
		update(order, isBulkOrder);
	}

  private void update(Order order, boolean isBulkOrder) {
		StatelessSession statelessSession = null;
		Transaction tx = null;
		try {
			statelessSession = sessionFactory.openStatelessSession();
			tx = statelessSession.beginTransaction();
			order.setLastModifiedBy(isBulkOrder ? BULK_ORDER_REQUEST : authorityHelper.extractUser());
			order.setLastModifiedDate(ZonedDateTime.now());
			statelessSession.update(order);
			tx.commit();

		} catch (Exception exp) {
			log.error("Exception occured while saving the orders {}",
					Arrays.toString(exp.getStackTrace()));
			throw new PersistenceException();
		} finally {
			try {
				if (statelessSession != null)
					statelessSession.close();
			} catch (Exception e) {
				log.error("Failed to close session", e);
			}
		}
}

private static boolean isOrderTransmissionEnabled(BrandAdditionalOrderInfo brandAdditionalInfo) {
    return Objects.nonNull(brandAdditionalInfo)
        && Objects.nonNull(brandAdditionalInfo.getOrderTransmission())
            && BooleanUtils.isTrue(brandAdditionalInfo.getOrderTransmission().getAutomatedTransmission());
  }
}
