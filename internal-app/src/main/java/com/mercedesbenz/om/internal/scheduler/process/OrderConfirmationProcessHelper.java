package com.mercedesbenz.om.internal.scheduler.process;

import static com.mercedesbenz.om.common.util.OmConstants.AFAB_FAILURE_MSG;

import static com.mercedesbenz.om.common.util.OmConstants.COMMA;
import static com.mercedesbenz.om.common.util.OmConstants.AUTOMATIC;
import static com.mercedesbenz.om.common.util.OmConstants.TRUE;
import static com.mercedesbenz.om.common.util.OmConstants.DELAS_ERROR_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.PROCESSED;
import static com.mercedesbenz.om.common.util.OmConstants.ORDER_CONFIRMATION_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.ELIGIBLE_STATUSES;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import java.time.Instant;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.collections4.ListUtils;
import org.springframework.stereotype.Component;

import com.mercedesbenz.om.common.dto.Email;
import com.mercedesbenz.om.common.dto.PDFDocument;
import com.mercedesbenz.om.common.dto.RequestDto;
import com.mercedesbenz.om.common.dto.cusmes.MessageResponseEnvelope;
import com.mercedesbenz.om.common.dto.cusmes.PdfMap;
import com.mercedesbenz.om.common.dto.cusmes.ResponseStatusData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderConfirmationRequest;
import com.mercedesbenz.om.common.entity.OrderConfirmationStatus;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.enumeration.ConfirmationStatus;
import com.mercedesbenz.om.common.property.CusmesProperty;
import com.mercedesbenz.om.common.property.DelasProperty;
import com.mercedesbenz.om.common.repository.OrderConfirmationStatusRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.service.CusmesService;
import com.mercedesbenz.om.common.service.DelasService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.UserNotificationService;
import com.mercedesbenz.om.common.service.impl.OrderConfirmationServiceImpl;
import com.mercedesbenz.om.common.util.RequestPayloadUtils;
import com.mercedesbenz.om.internal.NotificationWebSocketHandler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderConfirmationProcessHelper {

	private final OrderConfirmationServiceImpl orderConfirmationService;
	private final DelasService delasService;
	private final OrderService orderService;
	private final CusmesService cusmesService;
	private final DelasProperty delasProperty;
	private final CusmesProperty cusmesProperty;
	private final OrderConfirmationStatusRepository orderConfirmationStatusRepository;
	private final OrderRepository orderRepository;
	private final NotificationWebSocketHandler notificationWebSocketHandler;
	private final UserNotificationService userNotificationService;
	

	
	public void triggerAutomatedOrderConfirmation() {		
		var orders=getEligibleOrdersForAOC();
		orders.forEach(order-> {
			log.info("The order with commissionNumber- {} and replicationTimestamp- {} is eligible for AOC trigger", order.getNumber(),order.getReplicationTimestamp());
			orderConfirmationService.setMetaData(order);
			orderConfirmationService.triggerBdi(order);
		});
		orderConfirmationService.saveOrderConfirmationRequest(orders, AUTOMATIC);
		
	}
			
	private List<Order> getEligibleOrdersForAOC() {
		return orderRepository.findOrdersForAOCTrigger(ORDER_CONFIRMATION_KEY, TRUE,ELIGIBLE_STATUSES);    
	}


	public void processOrderConfirmation() {
		var requestList = orderConfirmationService.getActiveOrderConfirmationRequest();
		if (!requestList.isEmpty()) {
			Map<Long, Set<String>> failureMap = new HashMap<>();
			var afabFailedRequest = requestList.stream().filter(request -> Boolean.FALSE.equals(request.getAfabStatus()))
					.collect(Collectors.toList());
			var retryLimit=getIntegerValue(cusmesProperty.retryLimit());
			retryFailedAfabRequests(afabFailedRequest,retryLimit,failureMap);
			requestList.removeAll(afabFailedRequest);
			processDelasAndCusmesRequests(requestList,retryLimit,failureMap);
			if (!failureMap.isEmpty())
				failureMap.forEach((brandId, value) -> {
					log.info("Failed order confirmation commissionNumbers: {} , brandId: {}", String.join(", ", value), brandId);
					userNotificationService.populateNotificationForOrderConfirmationFailure(brandId, value.size());
					notificationWebSocketHandler.broadcastOnEvent();
				});
		}
	}

	private void processDelasAndCusmesRequests(List<OrderConfirmationRequest> requestList, int retryLimit,Map<Long, Set<String>> failureMap) {
		if (!requestList.isEmpty()) {
			var brandRequestMap = requestList.stream().filter(b-> nonNull(b.getBrand())).collect(Collectors.groupingBy(r -> r.getBrand().getId()));
			brandRequestMap.forEach((brandId, initialReqList) -> {
				processDelasAndCusMes(initialReqList, retryLimit, failureMap, brandId);
			});
		}
	}

	private void processDelasAndCusMes(List<OrderConfirmationRequest> initialReqList, int retryLimit,Map<Long, Set<String>> failureMap, Long brandId) {
		var uniqueRequestList = getUniqueRequestsByCommissionNumber(initialReqList);
		
		List<List<OrderConfirmationRequest>> requestChunks = ListUtils.partition(uniqueRequestList,getIntegerValue(cusmesProperty.chunksize()));
		for (List<OrderConfirmationRequest> requestChunk : requestChunks) {
			List<OrderConfirmationRequest> reqForCusMes = new ArrayList<>();
			Map<String, PdfMap> pdfMap = new HashMap<>();
			fetchPdfStringFromDelas(requestChunk,reqForCusMes, pdfMap, retryLimit, initialReqList, failureMap);
			if (!reqForCusMes.isEmpty()) {
			    sendEmailNotificationRequestThroughCusmes(pdfMap,reqForCusMes,retryLimit, failureMap,brandId);					
			}
		}
	}


	private int getIntegerValue(String value) {
		return Integer.parseInt(value);		
	}
	
	private List<OrderConfirmationRequest> getUniqueRequestsByCommissionNumber(List<OrderConfirmationRequest> requestList) {
		return new ArrayList<>(requestList.stream().filter(r -> nonNull(r.getCommissionNumber())).collect(Collectors
				.toMap(OrderConfirmationRequest::getCommissionNumber, req -> req, (existing, replcaement) -> existing))
				.values());
	}
	
	private void fetchPdfStringFromDelas(List<OrderConfirmationRequest> requestChunk, List<OrderConfirmationRequest> reqForCusMes, Map<String, PdfMap> pdfMap, int retryLimit, List<OrderConfirmationRequest> initialReqList, Map<Long, Set<String>> failureMap) {
		for (OrderConfirmationRequest request : requestChunk) {
			OrderStatus orderStatus=null;	
			var requestList=initialReqList.stream().filter(req-> req.getCommissionNumber().equals(request.getCommissionNumber())).collect(Collectors.toList());
			try {
				if (isRetryUnderLimit(request, retryLimit)) {
					var cn = request.getCommissionNumber();
					String externalOrderId=null;
					var order=request.getOrder();
					if (nonNull(order) && nonNull(request.getOrder().getStatus())) {
						orderStatus = order.getStatus();
						externalOrderId = order.getExternalOrderId();
					}
					log.info("Delas PDF fetch request sent for commissionNumber: {} and orderStatus: {}", cn, nonNull(orderStatus) ? orderStatus.getState():null);
					var delasResponse = delasService.getOrderConfirmationPdfDocument(RequestPayloadUtils.buildDelasRequestPayload(request, delasProperty.techUser(), nonNull(order) ? order.getPlantId() : null));
					log.info("Delas PDF received for commissionNumber: {} and orderStatus: {}", cn,nonNull(orderStatus) ? orderStatus.getState():null);
					if (nonNull(delasResponse) && nonNull(delasResponse.getPdfDocument())) {
						updateRequestForDelasSuccess(requestList);		
						reqForCusMes.addAll(requestList);
						pdfMap.put(cn, PdfMap.builder().pdfString(delasResponse.getPdfDocument()).externalOrderId(externalOrderId).build());
					} else {
						log.info("Delas response not received for commissionNumber: {} and orderStatus: {}", cn, nonNull(orderStatus) ? orderStatus.getState():null);
						updateRequestForDelasError(requestList, DELAS_ERROR_MSG,retryLimit,failureMap);
					}
				}
			} catch (Exception exp) {
				log.error("Exception occured while calling delas interface for commissionNumber: {} and errorMsg: {} and orderStatus: {}",
						request.getCommissionNumber(), exp.getMessage(),nonNull(orderStatus) ? orderStatus.getState():null);
				updateRequestForDelasError(requestList, exp.getMessage(),retryLimit,failureMap);
			}
		}
	}

	private void updateRequestForDelasSuccess(List<OrderConfirmationRequest> requestList) {
		for (OrderConfirmationRequest req : requestList) {
			req.setDelasStatus(true);
			req.setErrorDelas(null);
			req.setDelasResponseDate(Instant.now());
			orderConfirmationService.saveOrderConfirmationRequest(req);
		}
	}
	private boolean isRetryUnderLimit(OrderConfirmationRequest request, int retryLimit) {
		 return (isNull(request.getDelasRetryCount()) || request.getDelasRetryCount() < retryLimit)
				&& (isNull(request.getCusmesRetryCount()) || request.getCusmesRetryCount() < retryLimit);
	}

	private void sendEmailNotificationRequestThroughCusmes(Map<String, PdfMap> pdfMap,List<OrderConfirmationRequest> reqForCusMes, int retryLimit,Map<Long, Set<String>> failureMap, Long brandId) {	
		var mailAddress = getMailAddress(brandId);
		var cns = reqForCusMes.stream().filter(req -> nonNull(req.getCommissionNumber())).map(r -> r.getCommissionNumber()).collect(Collectors.toSet());
		var optionalBrandName = reqForCusMes.stream().filter(order -> nonNull(order.getBrand())).map(b -> b.getBrand().getName()).findFirst();
		String brandName="";
		if (optionalBrandName.isPresent()) {
			brandName=optionalBrandName.get();
		}
		List<PDFDocument> docList = new ArrayList<>();
		for (String cn : cns) {
			var pdfStringMap = pdfMap.get(cn);
			docList.add(PDFDocument.builder().commissionNumber(cn).externalOrderId(pdfStringMap.getExternalOrderId()).pdfString(pdfStringMap.getPdfString()).build());
		}
		
		var cusmesBaseReq = RequestDto.builder().email(Email.builder().to(mailAddress).build()).brandName(brandName).pdfDoc(docList).build();
		log.info("Cusmes request sent for commissionNumbers: {} and BrandName: {}", cns, brandName);
		
		try {
			var cusmesResponse = cusmesService.getCusmesResponse(RequestPayloadUtils.getRequestForCusmes(cusmesBaseReq));
			docList.clear();
			var status = extractResponseStatusFromCusmes(cusmesResponse);
			log.info("Response status of CusMes interface for commissionNumbers: {} ResponseStatus: {}", cns, status);
			if (isCusmesResponseSuccessful(status)) {
				updateRequestForCusmesSuccess(reqForCusMes);
				log.info("CusMes pdf received for commissionNumbers : {}", cns);
			} else {
				var optionalErrorDes = status.stream().filter(s -> nonNull(s.getErrorObject())).map(error -> error.getErrorObject()).map(e -> e.getErrorDesc()).findFirst();
				var errorDes="";
				if(optionalErrorDes.isPresent()) {
					errorDes=optionalErrorDes.get();
				}
				log.info("CusMes response received for commissionNumbers: {} with error: {}", cns, errorDes);
				updateRequestForCusmesError(reqForCusMes, errorDes, retryLimit, failureMap);
			}
		} catch (Exception exp) {
			docList.clear();
			log.error("Excpetion occured while calling CusMes interface {}", exp.getMessage());
			updateRequestForCusmesError(reqForCusMes, exp.getMessage(), retryLimit, failureMap);
		}
		pdfMap.clear();
		reqForCusMes.clear();
	}

	
	private String getMailAddress(Long key) {
		var contacts = orderConfirmationService.getAllContactsFromBrand(key);
		return contacts.stream().filter(c -> nonNull(c.getEmail())).map(contact -> contact.getEmail())
				.collect(Collectors.joining(","));	
	}

	private void updateRequestForDelasError(List<OrderConfirmationRequest> requestList, String errorMsg, int retryLimit, Map<Long, Set<String>> failureMap) {
		List<String> commissionNumbers = new ArrayList<>();
		for (OrderConfirmationRequest request : requestList) {
			request.setDelasStatus(false);
			request.setErrorDelas(errorMsg);
			request.incrementDelasSentCount();
			if (nonNull(request.getDelasRetryCount()) && request.getDelasRetryCount() >= retryLimit) {
				log.info("Retry limit exceeds for Delas. CommissionNumber: {}", request.getCommissionNumber());
			    failureMap.computeIfAbsent(request.getBrand().getId(), v-> new HashSet<>()).add(request.getCommissionNumber());
				request.setIsActive(false);
				 if (nonNull(request.getCommissionNumber())) {
					 commissionNumbers.add(request.getCommissionNumber());
		            }
			}
			orderConfirmationService.saveOrderConfirmationRequest(request);
		}
		if (!commissionNumbers.isEmpty()) {
	        OrderConfirmationStatus orderConfirmationStatus =
	            orderConfirmationStatusRepository.findByConfirmationStatus(ConfirmationStatus.FAILED_DELAS.getStatus());
	        orderRepository.bulkUpdateConfirmationStatus(orderConfirmationStatus.getId(), commissionNumbers);
		}
	}

	private void retryFailedAfabRequests(List<OrderConfirmationRequest> afabFailedRequest, int retryLimit, Map<Long, Set<String>> failureMap) {
		if (!afabFailedRequest.isEmpty()) {
		    var uniqueFailedList=getUniqueRequestsByCommissionNumber(afabFailedRequest);
			var cn=uniqueFailedList.stream().filter(g-> nonNull(g.getCommissionNumber())).map(m-> m.getCommissionNumber()).collect(Collectors.joining(COMMA));
			log.info("Failed Afab Request, CommissionNumber: {}",cn );
			for(OrderConfirmationRequest req:uniqueFailedList) {
				if(nonNull(req.getAfabRetryCount()) && req.getAfabRetryCount() < retryLimit) {
					var optionalOrder=orderService.findByCommissionNumber(req.getCommissionNumber());
					if(optionalOrder.isPresent()) {
						var order =optionalOrder.get();
						orderConfirmationService.setMetaData(order);
						orderConfirmationService.triggerBdi(order);
						var failureList=afabFailedRequest.stream().filter(f-> f.getCommissionNumber().equals(req.getCommissionNumber())).toList();
						updateAfabRequestStatus(order, failureList,retryLimit,failureMap);
					}			
				}
			}
		}
	}

	private void updateAfabRequestStatus(Order order, List<OrderConfirmationRequest> reqList, int retryLimit, Map<Long, Set<String>> failureMap) {
		List<String> commissionNumbers = new ArrayList<>();
		var isAfabFailed = Boolean.TRUE.equals(order.getTransmissionFailure());
		for(OrderConfirmationRequest request:reqList) {			
			request.setAfabStatus(isAfabFailed ? Boolean.FALSE : Boolean.TRUE);
			request.setErrorAfab(isAfabFailed ? AFAB_FAILURE_MSG : null);
			if (isAfabFailed) {				
				request.incrementAfabSentCount();
				if(nonNull(request.getAfabRetryCount()) && request.getAfabRetryCount() >= retryLimit) {
					log.info("Retry limit exceeds for Afab. CommissionNumber: {}", request.getCommissionNumber());
				    failureMap.computeIfAbsent(request.getBrand().getId(), v-> new HashSet<>()).add(request.getCommissionNumber());
					request.setIsActive(false);
					if (nonNull(request.getCommissionNumber())) {
						commissionNumbers.add(request.getCommissionNumber());
			        }
				}
			}	
			orderConfirmationService.saveOrderConfirmationRequest(request);		
		}
		if (!commissionNumbers.isEmpty()) {
	        OrderConfirmationStatus orderConfirmationStatus =
	            orderConfirmationStatusRepository.findByConfirmationStatus(ConfirmationStatus.FAILED_AFAB.getStatus());
	        orderRepository.bulkUpdateConfirmationStatus(orderConfirmationStatus.getId(), commissionNumbers);
		}
		orderService.save(order);
	}

	private void updateRequestForCusmesError(List<OrderConfirmationRequest> reqForCusMes, String message, int retryLimit, Map<Long, Set<String>> failureMap) {		
		List<String> commissionNumbers = new ArrayList<>();
		for (OrderConfirmationRequest req : reqForCusMes) {
			req.setCusmesStatus(false);
			req.incrementCusmesSentCount();
			req.setErrorCusmes(message);
			if (nonNull(req.getCusmesRetryCount()) && req.getCusmesRetryCount() >= retryLimit) {
				log.info("Retry limit exceeds for CusMes. CommissionNumber: {}", req.getCommissionNumber());
				failureMap.computeIfAbsent(req.getBrand().getId(), v -> new HashSet<>()).add(req.getCommissionNumber());
				req.setIsActive(false);
				if (nonNull(req.getCommissionNumber())) {
					commissionNumbers.add(req.getCommissionNumber());
		        }
			}
			orderConfirmationService.saveOrderConfirmationRequest(req);
		}
		if (!commissionNumbers.isEmpty()) {
	        OrderConfirmationStatus orderConfirmationStatus =
	            orderConfirmationStatusRepository.findByConfirmationStatus(ConfirmationStatus.FAILED_CUSMES.getStatus());
	        orderRepository.bulkUpdateConfirmationStatus(orderConfirmationStatus.getId(), commissionNumbers);
		}
	}

	private boolean isCusmesResponseSuccessful(List<ResponseStatusData> status) {
		return status.stream().map(s -> s.getStatusState()).anyMatch(m -> PROCESSED.equals(m));
	}

	private void updateRequestForCusmesSuccess(List<OrderConfirmationRequest> reqForCusMes) {
		for (OrderConfirmationRequest req : reqForCusMes) {
			req.setCusmesResponseDate(Instant.now());
			req.setCusmesStatus(true);
			req.setErrorCusmes(null);
			req.setIsActive(false);
			orderConfirmationService.saveOrderConfirmationRequest(req);
		}
		List<String> commissionNumbers = reqForCusMes.stream()
		        .map(OrderConfirmationRequest::getCommissionNumber)
		        .filter(Objects::nonNull)
		        .distinct()
		        .toList();
		if (!commissionNumbers.isEmpty()) {
	        OrderConfirmationStatus sentToCustomerStatus =
	            orderConfirmationStatusRepository.findByConfirmationStatus(ConfirmationStatus.SENT_TO_CUSTOMER.getStatus());
	        orderRepository.bulkUpdateConfirmationStatus(sentToCustomerStatus.getId(), commissionNumbers);
		}

	}

	private List<ResponseStatusData> extractResponseStatusFromCusmes(MessageResponseEnvelope cusmesResponse) {
		var status = cusmesResponse.getSingleMessageResponseDataList().stream().map(msg -> msg.getStatus())
				.collect(Collectors.toList());
		return status;
	}


}
