package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.AFAB_FAILURE_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.COMMISSION_NUMBER;
import static com.mercedesbenz.om.common.util.OmConstants.ELIGIBLE_STATUS;
import static com.mercedesbenz.om.common.util.OmConstants.EXTERNAL_ORDER_ID;
import static com.mercedesbenz.om.common.util.OmConstants.MANUAL;
import static com.mercedesbenz.om.common.util.OmConstants.ORDER_CONFIRMATION_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.AUTOMATIC;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.orderconfirmation.OrderConfirmationRequestDto;
import com.mercedesbenz.om.common.entity.Contact;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderConfirmationRequest;
import com.mercedesbenz.om.common.entity.OrderConfirmationStatus;
import com.mercedesbenz.om.common.enumeration.ConfirmationStatus;
import com.mercedesbenz.om.common.enumeration.OrderConfirmationOriginEnum;
import com.mercedesbenz.om.common.exception.ValidationException;
import com.mercedesbenz.om.common.repository.OrderConfirmationRequestRepository;
import com.mercedesbenz.om.common.repository.OrderConfirmationStatusRepository;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.ContactService;
import com.mercedesbenz.om.common.service.OrderConfirmationService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.util.OrderConfirmationUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderConfirmationServiceImpl implements OrderConfirmationService {

	private final OrderService orderService;
	private final OrderVanBdiAmendmentServiceImpl orderVanBdiAmendmentServiceImpl;
	private final SessionFactory sessionFactory;
	private final AuthorityHelper authorityHelper;
	private final OrderConfirmationRequestRepository orderConfirmationRepo;
	private final ContactService contactService;
	private final OrderConfirmationStatusRepository orderConfirmationStatusRepository;

	@Override
	public Long triggerOrderConfirmation(OrderConfirmationOriginEnum orderConfirmationOriginEnum, OrderConfirmationRequestDto request,Long brandId) {
		if (OrderConfirmationOriginEnum.COMMISSION_NUMBER_RANGE.equals(orderConfirmationOriginEnum)) {
			processCNRangeOrders(request,brandId);	
		} else if (OrderConfirmationOriginEnum.EXTERNAL_ORDER_ID_RANGE.equals(orderConfirmationOriginEnum)) {
			processExtOrderIdRangeOrders(request,brandId);
		}else if(OrderConfirmationOriginEnum.ORDER_DATE_RANGE.equals(orderConfirmationOriginEnum)) {
			processOrderDateRangeOrders(request,brandId);
		}
		return brandId;
	}
	
	@Override
	public List<OrderConfirmationRequest> getActiveOrderConfirmationRequest() {		
		return orderConfirmationRepo.getAllActiveOrderConfirmationRequest();
	}
	
	
	@Override
	public void saveOrderConfirmationRequest(OrderConfirmationRequest request) {
		orderConfirmationRepo.save(request);
	}
	
	@Override
	public List<Contact> getAllContactsFromBrand(Long brandId) {	
		return contactService.all(brandId) ;
	}

	private void processOrderDateRangeOrders(OrderConfirmationRequestDto request, Long brandId) {
		var orderDates=OrderConfirmationUtils.expandOrderDateRanges(request.getOrderDateRange());
		var orders=orderService.getAllOrdersFromOrderDate(orderDates,brandId);
		OrderConfirmationUtils.validateOrderState(getOrdersMap(orders));
		validateContactInfo(orders);
		triggerOrderConfirmationAndSave(orders,MANUAL);
		logInfoOrderDate(orderDates, "OrderDate");	
	}

	private void logInfoOrderDate(List<LocalDate> orderDates, String msg) {
		if(!orderDates.isEmpty()) {
			if(orderDates.size()==1)
				log.info("Order confirmation request is created for OrderDate: {}", orderDates.get(0));
			else
				log.info("Order confirmation request is created for OrderDate range: {} - {}", orderDates.get(0),
						orderDates.get(orderDates.size() - 1));
		}
	}

	private void processExtOrderIdRangeOrders(OrderConfirmationRequestDto request, Long brandId) {
		var extOrderIds = OrderConfirmationUtils.expandExtOrderIdRange(request.getExternalOrderId());
		var orders = orderService.getAllOrdersFromExtOrderId(extOrderIds,brandId);
		var dbExtOrderIds = orders.stream().map(o -> o.getExternalOrderId()).toList();
		OrderConfirmationUtils.validate(extOrderIds, dbExtOrderIds, EXTERNAL_ORDER_ID,getOrdersMap(orders));
		validateContactInfo(orders);
		triggerOrderConfirmationAndSave(orders,MANUAL);
		logInfo(extOrderIds, "ExternalOrderId");
	}

	private void processCNRangeOrders(OrderConfirmationRequestDto request, Long brandId) {
		var commissionNumbers = OrderConfirmationUtils.expandCommissionNumRange(request.getCommissionNumRange());
		var orders = orderService.getAllOrdersFromCommissionNumber(commissionNumbers,brandId);
		var dbCommissionNumbers = orders.stream().map(o -> o.getNumber()).toList();
		OrderConfirmationUtils.validate(commissionNumbers, dbCommissionNumbers, COMMISSION_NUMBER,getOrdersMap(orders));
		validateContactInfo(orders);
		triggerOrderConfirmationAndSave(orders,MANUAL);
		logInfo(commissionNumbers, "Commission number");
	
	}

	private void logInfo(List<String> input, String msg) {
		if(!input.isEmpty() ) {
			if (input.size() == 1)
				log.info("Order confirmation request is created for "+ msg + " : {}", input.get(0));
			else
				log.info("Order confirmation request is created for "+ msg+ " range: {} - {}", input.get(0),
						input.get(input.size() - 1));
		}	
	}

	private void validateContactInfo(List<Order> orders) {
		if (!orders.isEmpty()) {
			var brandIds = getBrand(orders);
			var contacts = contactService.findAllContactsByBrandId(brandIds);
			if (contacts.isEmpty()) {
				throw new ValidationException("Contact info is missing. Please update the Contact info.");
			}
			var contactBrand = new HashSet<String>();
			contacts.stream().forEach(contact -> {
				if (nonNull(contact) && StringUtils.isBlank(contact.getEmail())) {
					contactBrand.add(contact.getBrand().getName());
				}
			});
			if (!contactBrand.isEmpty()) {
				var msg = String.join(", ", contactBrand);
				contactBrand.clear();
				throw new ValidationException("Contact info is missing. Please update the Contact info for the following brands " + msg);
			}
		}
	}

	private Map<String, List<String>> getOrdersMap(List<Order> orders) {
		return orders.stream().filter(o -> nonNull(o.getStatus()) && nonNull(o.getStatus().getState()))
				.collect(Collectors.groupingBy(order -> order.getStatus().getState().toString(),
						Collectors.mapping(Order::getNumber, Collectors.toList())));
	}
	
	private Set<Long> getBrand(List<Order> orders) {
		return orders.stream().map(m->m.getBrand().getId()).collect(Collectors.toSet());		
	}

	private void triggerOrderConfirmationAndSave(List<Order> orders, String source) {
		orders.stream().filter(o-> isEligibleForOrderConfirmation(o)).
		forEach(order -> {
			setMetaData(order);
			triggerBdi(order);
		});
				
		saveOrderConfirmationRequest(orders,source);		
	}

	public void triggerBdi(Order order) {
		orderVanBdiAmendmentServiceImpl.amend(order);			
	}

	private boolean isEligibleForOrderConfirmation(Order o) {
		var isEligible = ELIGIBLE_STATUS.stream().anyMatch(
				status -> nonNull(o.getStatus()) && nonNull(o.getStatus().getState()) && status.equals(o.getStatus().getState()));
		if (isEligible) {
			log.info("The order is eligible for order confirmation trigger. CN- {} statusState: {}", o.getNumber(), o.getStatus().getState());
		} else {
			log.info("The order is not eligible for order confirmation trigger. CN- {} statusState: {}", o.getNumber(),  o.getStatus().getState());
		}
		return isEligible;
	}

	public void setMetaData(Order order) {
	   OrderConfirmationStatus status = orderConfirmationStatusRepository.findByConfirmationStatus(ConfirmationStatus.REQUEST_SENT.getStatus());
	   var metaData=order.getMetadata();
	   if(isNull(metaData)) {
		   metaData=new HashMap<>();
	   }
	   metaData.put(ORDER_CONFIRMATION_KEY, "true");
	   order.setMetadata(metaData);
	   order.setAfabProcessCount(0l);
	   order.setOrderConfirmationStatus(status);
	   }

	public void saveOrderConfirmationRequest(List<Order> orders, String source) {
		if(!orders.isEmpty()) {
			StatelessSession statelessSession = null;
			Transaction tx = null;
			try {
				statelessSession = sessionFactory.openStatelessSession();
				tx = statelessSession.beginTransaction();
				for (Order order : orders) {
					var orderConfirmationRequest = getOrderConfirmationRequest(order,source);
					orderConfirmationRequest.setCreatedDate(ZonedDateTime.now());
					orderConfirmationRequest.setCreatedBy(authorityHelper.extractUser());
					orderConfirmationRequest.setLastModifiedBy(authorityHelper.extractUser());
					orderConfirmationRequest.setLastModifiedDate(ZonedDateTime.now());
					statelessSession.insert(orderConfirmationRequest);
                     if(source.equals(AUTOMATIC)) {
                    	 order.setIsAOCTriggerEligible(false);
                     }
					updateOrder(order, statelessSession);
				}
				tx.commit();
			} catch (Exception exp) {
				if (tx != null) {
					tx.rollback();
				}
				log.error("Exception occured while saving the order confirmation request {}",
						Arrays.toString(exp.getStackTrace()));
			} finally {
				try {
					if (statelessSession != null)
						statelessSession.close();
				} catch (Exception e) {
					log.error("Failed to close session", e);
				}
			}
		}
	}

	private void updateOrder(Order order, StatelessSession statelessSession) {
		order.setLastModifiedBy(authorityHelper.extractUser());
		order.setLastModifiedDate(ZonedDateTime.now());
		statelessSession.update(order);
	}

	private OrderConfirmationRequest getOrderConfirmationRequest(Order order, String source) {
		var isAfabFailed=Boolean.TRUE.equals(order.getTransmissionFailure());
		var orderConfirmationRequest=OrderConfirmationRequest.builder()
		.sourceOfTrigger(source)
		.commissionNumber(order.getNumber())
		.afabStatus(isAfabFailed ? Boolean.FALSE : Boolean.TRUE)
        .errorAfab(isAfabFailed ? AFAB_FAILURE_MSG :null) 
		.isActive(Boolean.TRUE)
		.order(order)
		.brand(order.getBrand())
	    .build();
		if (isAfabFailed)
			orderConfirmationRequest.incrementAfabSentCount();
		return orderConfirmationRequest;
	}
}
