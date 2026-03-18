package com.mercedesbenz.om.external.contoller;

import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_ORDER;
import static com.mercedesbenz.om.common.util.OmConstants.SUBPROCESS_CREATE;
import static com.mercedesbenz.om.common.util.OmConstants.TYPE_SESSION;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mercedesbenz.om.common.dto.SessionOrderRequest;
import com.mercedesbenz.om.common.dto.amend.OrderRequestId;
import com.mercedesbenz.om.common.dto.response.ApiV1OrderResponse;
import com.mercedesbenz.om.common.mapper.OrderMapper;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.OrderTransferService;
import com.mercedesbenz.om.common.util.LogUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/create-order/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class CreateOrderController {

	private final OrderService orderService;
	private final OrderTransferService orderTransferService;
	private final OrderRepository repository;

	@PostMapping("/session-request")
	public ResponseEntity<List<ApiV1OrderResponse>> createBySession(@RequestBody @Valid SessionOrderRequest request) {
		LogUtil.initializeTags(request.getId().toString(), StringUtils.EMPTY, 0L, PROCESS_ORDER, SUBPROCESS_CREATE,
				TYPE_SESSION);
		log.info("Entering create with request: {}", request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(OrderMapper.INSTANCE.toResponse(orderService.createClone(request)));
	}
	
	@PostMapping("/transfer-request")
	public ResponseEntity<String> transferToAfab(@RequestBody OrderRequestId orderRequestId) {
		var optionalOrder=repository.findById(orderRequestId.getOrderId());
		optionalOrder.ifPresent(order->{
			orderTransferService.transfer(order); 
		});	
		return ResponseEntity.ok("Success");
	}
}
