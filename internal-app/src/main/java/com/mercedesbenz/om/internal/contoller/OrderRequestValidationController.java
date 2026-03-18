package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.OrderRequestValidationDto;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.mapper.OrderRequestValidationMapper;
import com.mercedesbenz.om.common.service.OrderRequestValidationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    @GetMapping
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_VALIDATIONRULES')")
    public ResponseEntity<List<OrderRequestValidationDto>> all(@RequestParam long brandId,
                                                               @RequestParam(required = false) String query) {
        log.info("Entering all with brandId: {}, query : {}", brandId, query);
        return ResponseEntity.ok(orderRequestValidationService.all(brandId, query).stream().map(
                OrderRequestValidationMapper.INSTANCE::toDto
        ).toList());
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_VALIDATIONRULES')")
    public void deleteById(@RequestBody IdSetRequest<Long> request) {
        log.info("Entering delete with request: {}", request);
        orderRequestValidationService.deleteByIds(request.getIds());
    }

    @PostMapping("/create-or-update")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_VALIDATIONRULES')")
    public ResponseEntity<OrderRequestValidationDto> createOrUpdate(@RequestBody OrderRequestValidationDto dto) {
        log.info("Entering createOrUpdate with dto: {}", dto);
        return ResponseEntity.ok(
                OrderRequestValidationMapper.INSTANCE.toDto(
                        orderRequestValidationService.createOrUpdate(OrderRequestValidationMapper.INSTANCE.toModel(dto))
                )
        );
    }

    @GetMapping("/time-span")
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_VALIDATIONRULES')")
    public ResponseEntity<Long> getTimeSpan(@RequestParam long brandId, @RequestParam String range) {
        log.info("Entering getTimeSpan with brandId: {}, range : {}", brandId, range);
        return ResponseEntity.ok(orderRequestValidationService.getTimeSpan(brandId, range));
    }
}
