
package com.mercedesbenz.om.pub.contoller;

import com.fasterxml.jackson.annotation.JsonView;
import com.mercedesbenz.om.common.dto.request.ApiV1BwfpsOrderRequest;
import com.mercedesbenz.om.common.dto.response.ApiV1BwfpsBestlogResponse;
import com.mercedesbenz.om.common.dto.response.ApiV1BwfpsOrderResponse;
import com.mercedesbenz.om.common.dto.view.View;
import com.mercedesbenz.om.common.exception.SystemDownException;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.SystemStatusService;
import com.mercedesbenz.om.common.util.CustomerAuthorizationUtils;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.pub.util.LoggerUtil;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static com.mercedesbenz.om.common.util.OmConstants.*;

@Slf4j
@RestController
@RequestMapping(value = "/bwfps/api/v1",
    consumes = MediaType.TEXT_XML_VALUE,
    produces = MediaType.TEXT_XML_VALUE)
@Hidden
public record ApiV1BwfpsOrderController(OrderService orderService, SystemStatusService systemStatusService) {

  @PostMapping("/buildability_check")
  @JsonView(View.BBKP.class)
  public ResponseEntity<ApiV1BwfpsOrderResponse> buildabilityCheck(
      @Valid @RequestBody ApiV1BwfpsOrderRequest request) {
    LogUtil.logStartWithTags(PROCESS_BWFPS_BUILDABILITY_CHECK, Map.of(
            "customerNumber", CustomerAuthorizationUtils.getCustomerNumber()
    ));
    log.info("BWFPS Buildability Request: {}", LoggerUtil.convertToXml(request));
    systemStatusService.validateSystemStatus();
    var response = orderService.check(CustomerAuthorizationUtils.getCustomerNumber(), request);
    log.info("BWFPS Buildability Response: {}", LoggerUtil.convertToXml(response));
    LogUtil.logEnd();
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(response);
  }

  @PostMapping("/order")
  @JsonView(View.BESTLOG.class)
  public ResponseEntity<ApiV1BwfpsBestlogResponse> inboundBWFPSOrder(
      @Valid @RequestBody ApiV1BwfpsOrderRequest request) {
    LogUtil.logStartWithTags(PROCESS_BWFPS_ORDER, Map.of(
            "customerNumber", CustomerAuthorizationUtils.getCustomerNumber(),
            "subProcess", "CREATE"
    ));
    systemStatusService.validateSystemStatus();
    log.info("BWFPS Order Request: {}", LoggerUtil.convertToXml(request));
    var response = orderService.create(CustomerAuthorizationUtils.getCustomerNumber(), request);
    log.info("BWFPS Order Response: {}", LoggerUtil.convertToXml(response));
    LogUtil.logEnd();
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(response);
  }
}
