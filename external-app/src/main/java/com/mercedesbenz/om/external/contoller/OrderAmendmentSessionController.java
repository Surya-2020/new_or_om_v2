package com.mercedesbenz.om.external.contoller;

import com.mercedesbenz.om.common.OrderAmendmentSessionRequest;
import com.mercedesbenz.om.common.dto.amend.AmendOrderRequest;
import com.mercedesbenz.om.common.dto.amend.OrderRequestId;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.orderamendment.OrderAmendmentConfigOverviewDto;
import com.mercedesbenz.om.common.dto.session.*;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.OrderAmendmentSessionService;
import com.mercedesbenz.om.common.util.OmConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/order-amendment-session/v1")
public class OrderAmendmentSessionController {

  private final OrderAmendmentSessionService orderAmendmentSessionService;
  private final AuthorityHelper authorityHelper;

  @PostMapping("/init")
  @PreAuthorize("hasAnyRole('OR_EXT_OM_AMENDMENT_SINGLE_ORDERS')")
  public ResponseEntity<Long> init(@RequestBody OrderAmendmentSessionRequest request) {
    log.info("Entering order amendment session init with request: {}, {}", request.getOrderId(), request.getMasterDataId());
    return ResponseEntity.ok(orderAmendmentSessionService.init(request));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('OR_EXT_OM_AMENDMENT_SINGLE_ORDERS')")
  public ResponseEntity<SessionView> retrieve(@PathVariable long id,
                                              @RequestParam(defaultValue = OmConstants.DEFAULT_LANGUAGE) String language,
                                              @RequestParam(defaultValue = "true") boolean buildability) {
    log.info("Entering order amendment session retrieve with request: {}, {}", id, language);
    return ResponseEntity.ok(orderAmendmentSessionService.retrieve(id, language, buildability));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('OR_EXT_OM_AMENDMENT_SINGLE_ORDERS')")
  public ResponseEntity<SessionAlternatives> alternatives(@PathVariable long id,
                                                          @RequestBody SessionChangeOption option) {
    log.info("Entering alternatives with id: {}, option: {}", id, option);
    return ResponseEntity.ok(orderAmendmentSessionService.alternatives(id, SessionChangeOptions.builder()
            .options(
                    List.of(
                            option))
            .build()));
  }

  @PutMapping("/{id}/configuration")
  @PreAuthorize("hasAnyRole('OR_EXT_OM_AMENDMENT_SINGLE_ORDERS')")
  public ResponseEntity<Long> updateConfigurationId(@PathVariable long id,
                                                    @RequestBody SessionAlternative alternative) {
    log.info("Entering applyAlternatives with id: {}, alternative: {}", id, alternative);
    return ResponseEntity.ok(orderAmendmentSessionService.updateConfigurationId(id, alternative));
  }
  
  @GetMapping("/get-config")
  @PreAuthorize("hasAnyRole('OR_EXT_OM_AMENDMENT_SINGLE_ORDERS')")
  public ResponseEntity<OrderAmendmentConfigOverviewDto> getConfigurationOverview(@RequestParam(value = "sessionId") Long sessionId) {
    return ResponseEntity.ok(orderAmendmentSessionService.getConfigOverview(sessionId));
  }
  
  @PutMapping("/{id}/configuration/weight")
  @PreAuthorize("hasAnyRole('OR_EXT_OM_AMENDMENT_SINGLE_ORDERS')")
  public ResponseEntity<Long> updateDeltaWeight(@PathVariable long id, @RequestBody WeightDto weight) {
	  return ResponseEntity.ok(orderAmendmentSessionService.updateDeltaWeight(id,weight));
  }
  
  @PostMapping("/amend-order")
  @PreAuthorize("hasAnyRole('OR_EXT_OM_AMENDMENT_SINGLE_ORDERS')")
  public ResponseEntity<Long> amendOrder(@RequestBody AmendOrderRequest amendOrderRequest) {
	  return ResponseEntity.ok(orderAmendmentSessionService.amendOrder(amendOrderRequest)) ;
  }
  
  @PutMapping("/restore-order")
  @PreAuthorize("hasAnyRole('OR_EXT_OM_AMENDMENT_SINGLE_ORDERS')")
  public void restoreOrder(@RequestBody OrderRequestId orderRequestId) {
	  orderAmendmentSessionService.restoreOrder(orderRequestId);
  }
  
  @PutMapping("/update/ext-order-id")
  @PreAuthorize("hasAnyRole('OR_EXT_OM_AMENDMENT_SINGLE_ORDERS')")
  public void updateExternalOrderId(@RequestBody AmendOrderRequest amendOrderRequest) {
	  orderAmendmentSessionService.updateExternalOrderId(amendOrderRequest);
  }
}
