package com.mercedesbenz.om.internal.contoller;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.annotation.RequestScope;

import com.mercedesbenz.om.common.dto.CommissionNumberRange;
import com.mercedesbenz.om.common.dto.CreateOrderRequestDto;
import com.mercedesbenz.om.common.dto.RequestDto;
import com.mercedesbenz.om.common.dto.cusmes.MessageResponseEnvelope;
import com.mercedesbenz.om.common.dto.delas.OrderConfirmationResponse;
import com.mercedesbenz.om.common.dto.orderconfirmation.OrderConfirmationRequestDto;
import com.mercedesbenz.om.common.enumeration.OrderConfirmationOriginEnum;
import com.mercedesbenz.om.common.property.DelasProperty;
import com.mercedesbenz.om.common.service.CusmesService;
import com.mercedesbenz.om.common.service.DelasService;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.OrderConfirmationService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.util.RequestPayloadUtils;
import com.mercedesbenz.om.internal.scheduler.process.OrderConfirmationProcessHelper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/util/v1")
public class UtilityController {
	
	@Value("${order.request.create.api.enabled}")
	public boolean orderRequestCreateApiEnabled;

	private final OrderService orderService;
	private final OrderConfirmationService orderConfirmationService;
	private final OrderConfirmationProcessHelper orderConfirmationProcessHelper;
	private final MasterDataService masterDataService;
	private final DelasService delasService;
	private final CusmesService cusmesService;
	private final DelasProperty delasProperty;

	@GetMapping(value="/create-order-request", produces = "application/json")
	public ResponseEntity<CreateOrderRequestDto> createOrderRequest(@RequestParam Long portfolioId) {
		log.info("Entering createOrderRequest with portfolioId: {}", portfolioId);
		if (!orderRequestCreateApiEnabled) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		return ResponseEntity.status(HttpStatus.OK)
				.body(orderService.createOrderRequest(portfolioId));
	}
	
	@PostMapping("/update-master-data")
	public void updateMasterData(@RequestParam Long brandId, @RequestBody List<Long> portfolioId) {
		log.info("update master data: {} : {}", brandId, portfolioId);		
		masterDataService.updateMasterData(brandId, portfolioId);
	}
	
	@PostMapping("/update-order")
	public void updateOrders(@RequestParam Long brandId, @RequestBody List<String> commissionNumbers) {
		log.info("update orders: {} : {}",brandId,  commissionNumbers);
		orderService.updateOrders(brandId, commissionNumbers);
	}

	@PostMapping("/adjust-number")
	public String adjustCommissionNumbers(@RequestParam Long brandId,
							 @RequestParam Long portfolioId,
							 @RequestParam String baumuster,
							 @RequestParam int seqStart,
							 @RequestParam int seqEnd) {
		log.info("Entering process orders: brandId: {},  portfolioId: {}, baumuster: {}, seqStart: {}, seqEnd: {}", brandId,  portfolioId, baumuster, seqStart, seqEnd);
		orderService.adjustCommissionNumbers(brandId, portfolioId, baumuster, seqStart, seqEnd);
		return "Adjusted Commission Numbers Successfully";
	}

	@PostMapping("/process-order")
	public String processOrder(@RequestParam Long brandId,
							 @RequestParam(required = false, defaultValue = "") String commissionNumberFrom,
							 @RequestParam(required = false, defaultValue = "") String commissionNumberTo,
							 @RequestBody List<String> commissionNumbers) {
		log.info("Entering process orders: brandId: {},  commissionNumberFrom: {}, commissionNumberTo: {}, commissionNumbers: {}", brandId,  commissionNumberFrom, commissionNumberTo, commissionNumbers);
		orderService.processOrders(brandId, commissionNumberFrom, commissionNumberTo, commissionNumbers);
		return "Orders Processed Successfully";
	}
	
	@PostMapping("/order-matching")
	public String executeOrderMatching(@RequestBody List<Long> orderIds) {
		log.info("Entering Execute OrderMatching for orders:  orderIds: {}", orderIds);
		orderService.executeOrderMatching(orderIds);
		return "Orders Processed Successfully";
	}
	
	@GetMapping(value="/pdf-document", produces = "application/json")
	public ResponseEntity<OrderConfirmationResponse> getPdfDocument(@RequestParam String commissionNumber) {
		var order = orderService.findByCommissionNumber(commissionNumber);
		String plantId = null;
		if (order.isPresent()) {
			plantId = order.get().getPlantId();
		}
		var response = delasService.getOrderConfirmationPdfDocument(RequestPayloadUtils.getRequestForDelas(commissionNumber, delasProperty.techUser(), plantId));
		return ResponseEntity.ok(response);
	}
	
	@PostMapping(value="/cusmes",consumes = {MediaType.APPLICATION_JSON_VALUE},produces = {MediaType.APPLICATION_JSON_VALUE})
	public ResponseEntity<MessageResponseEnvelope> getCusmesResponse(@RequestBody RequestDto request) {
		return ResponseEntity.ok(cusmesService.getCusmesResponse(RequestPayloadUtils.getRequestForCusmes(request)));
	}
	
	@PostMapping(value="/order-confirmation",consumes = {MediaType.APPLICATION_JSON_VALUE},produces = {MediaType.APPLICATION_JSON_VALUE})
	public ResponseEntity<String> triggerOrderConfirmation(@RequestParam Long brandId, @RequestBody OrderConfirmationRequestDto req) {
		 orderConfirmationService.triggerOrderConfirmation(OrderConfirmationOriginEnum.COMMISSION_NUMBER_RANGE, req,brandId);
		 return ResponseEntity.ok("Success");
	}

	@GetMapping(value="/trigger-scheduler")
	public ResponseEntity<String> triggerSchedulerProcess() {
		orderConfirmationProcessHelper.processOrderConfirmation();
		return ResponseEntity.ok("Success");
	}
	
	@GetMapping(value="/trigger-automated-scheduler")
	public ResponseEntity<String> triggerAutomatedSchedulerProcess() {
		orderConfirmationProcessHelper.triggerAutomatedOrderConfirmation();
		return ResponseEntity.ok("Success");
	}
	

}
