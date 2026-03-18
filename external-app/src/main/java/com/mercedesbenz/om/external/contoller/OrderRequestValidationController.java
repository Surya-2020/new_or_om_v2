package com.mercedesbenz.om.external.contoller;

import com.mercedesbenz.om.common.service.OrderRequestValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/order-request-validation/v1",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class OrderRequestValidationController {

    private final OrderRequestValidationService orderRequestValidationService;

    @GetMapping("/time-span")
    @PreAuthorize("hasRole('OR_EXT_MD_READ_PORTFOLIO')")
    public ResponseEntity<Long> getTimeSpan(@RequestParam long brandId, @RequestParam String range) {
        log.info("Entering getTimeSpan with brandId: {}, range : {}", brandId, range);
        return ResponseEntity.ok(orderRequestValidationService.getTimeSpan(brandId, range));
    }
}
