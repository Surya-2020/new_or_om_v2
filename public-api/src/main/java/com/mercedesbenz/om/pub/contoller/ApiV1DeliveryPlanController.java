package com.mercedesbenz.om.pub.contoller;

import com.mercedesbenz.om.common.dto.response.ApiV1DeliveryPlanResponse;
import com.mercedesbenz.om.common.dto.response.ApiV1DeliveryPlanVersionResponse;
import com.mercedesbenz.om.common.mapper.DeliveryPlanMapper;
import com.mercedesbenz.om.common.service.DeliveryPlanService;
import com.mercedesbenz.om.common.util.CustomerAuthorizationUtils;
import java.util.List;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(path = "/api/v1/delivery-plan")
@Hidden
public record ApiV1DeliveryPlanController(DeliveryPlanService deliveryPlanService) {
    @GetMapping
    public ResponseEntity<List<ApiV1DeliveryPlanResponse>> findByYear(
            @RequestParam(required = false, defaultValue = "#{T(java.time.LocalDateTime).now().getYear()}") Integer year,
            @RequestParam(required = false) Long version) {
        log.info("Entering findByYear with year: {}, version: {}, customer number: {}", year, version, CustomerAuthorizationUtils.getCustomerNumber());
        return ResponseEntity.ok(DeliveryPlanMapper.INSTANCE.toResponse(deliveryPlanService.findByYearAndVersionAndCustomerNumber(year, version, CustomerAuthorizationUtils.getCustomerNumber())));
    }

    @PostMapping("/{version}/approve")
    public ResponseEntity<ApiV1DeliveryPlanVersionResponse> approve(@PathVariable long version) {
        log.info("Entering approve with version: {}, customer number: {}", version, CustomerAuthorizationUtils.getCustomerNumber());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(DeliveryPlanMapper.INSTANCE.toResponse(deliveryPlanService.approve(version, CustomerAuthorizationUtils.getCustomerNumber())));
    }
}
