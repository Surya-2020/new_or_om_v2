package com.mercedesbenz.om.pub.contoller;

import static com.mercedesbenz.om.common.util.OmConstants.GERMANY_ISO_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_ORDER;
import static com.mercedesbenz.om.common.util.OmConstants.SUBPROCESS_CREATE;
import static com.mercedesbenz.om.common.util.OmConstants.TYPE_ORDER;
import static java.lang.Boolean.TRUE;

import com.mercedesbenz.om.common.dto.request.rmh.ApiV1RmhOrderRequest;
import com.mercedesbenz.om.common.dto.response.ApiV1RmhOrderResponse;
import com.mercedesbenz.om.common.dto.response.ApiV1RmhOrdersResponse;
import com.mercedesbenz.om.common.exception.SystemDownException;
import com.mercedesbenz.om.common.mapper.OrderMapper;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.SystemStatusService;
import com.mercedesbenz.om.common.util.CustomerAuthorizationUtils;
import com.mercedesbenz.om.common.util.LogUtil;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(
        path = "/rmh/api/v1/order",
        consumes = MediaType.APPLICATION_XML_VALUE,
        produces = MediaType.APPLICATION_XML_VALUE
)
@Hidden
public record ApiV1RmhOrderController(OrderService orderService, SystemStatusService systemStatusService) {
    @GetMapping
    public ResponseEntity<ApiV1RmhOrdersResponse> findAllByExternalReferenceNumber(
            @RequestParam(required = false) String externalReferenceNumber) {
        log.info("Entering find by externalReferenceNumber: {}", externalReferenceNumber);
        return ResponseEntity.ok(ApiV1RmhOrdersResponse.builder()
                .order(OrderMapper.INSTANCE.toRmhResponse(
                        orderService.findAllByExternalReferenceNumberAndVisible(externalReferenceNumber, TRUE, CustomerAuthorizationUtils.getCustomerNumber())))
                .build());
    }

    @GetMapping("/{orderNumber}")
    public ResponseEntity<ApiV1RmhOrderResponse> findByNumber(
            @PathVariable("orderNumber") String number) {
        log.info("Entering find by order number: {}", number);
        return ResponseEntity.ok(OrderMapper.INSTANCE.toRmhResponse(
                orderService.findByNumberAndVisible(number, CustomerAuthorizationUtils.getCustomerNumber(), TRUE)));
    }

    @PostMapping
    public ResponseEntity<ApiV1RmhOrderResponse> create(
            @RequestBody @Valid ApiV1RmhOrderRequest request,
            @RequestParam(required = false, defaultValue = GERMANY_ISO_CODE) String consumingMarket) {
        LogUtil.initializeTags(
            StringUtils.EMPTY,
            request.getOrderData().getExternalOrderId(),
            0L,
            PROCESS_ORDER,
            SUBPROCESS_CREATE,
            TYPE_ORDER
        );
        log.info("Entering create with customer number: {}, request: {}, consumingMarket: {}",
            CustomerAuthorizationUtils.getCustomerNumber(), request, consumingMarket);
        systemStatusService.validateSystemStatus();
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(OrderMapper.INSTANCE.toRmhResponse(
                        orderService.create(CustomerAuthorizationUtils.getCustomerNumber(), request)));
    }
}
