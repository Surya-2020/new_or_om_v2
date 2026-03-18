package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.BrandAmendmentSettingsDto;
import com.mercedesbenz.om.common.dto.OrderAmendmentSettingsDto;
import com.mercedesbenz.om.common.mapper.OrderAmendmentSettingsMapper;
import com.mercedesbenz.om.common.service.OrderAmendmentSettingsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/order-amendment-settings/v1",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class OrderAmendmentSettingsController {

    private final OrderAmendmentSettingsService service;

    @GetMapping()
    @PreAuthorize("hasAnyRole('OR_MD_READ_GENERIC_CONTROLTABLE_ORDERAMENDMENT')")
    public ResponseEntity<OrderAmendmentSettingsDto> getOrderAmendmentSettings(@RequestParam Long brandId) {
        log.debug("Entering getOrderAmendmentSettings with brandId: {},", brandId);
        return ResponseEntity.ok(OrderAmendmentSettingsMapper.INSTANCE.toDto(service.getOrderAmendmentSettings(brandId)));
    }

    @PutMapping()
    @PreAuthorize("hasAnyRole('OR_MD_READ_GENERIC_CONTROLTABLE_ORDERAMENDMENT')")
    public ResponseEntity<Long> updateOrderAmendmentSettings(@RequestParam Long brandId,
                                                                @RequestBody OrderAmendmentSettingsDto orderAmendmentSettingsDto) {
        log.debug("Entering updateOrderAmendmentSettings with brandId: {}, request:{}", brandId, orderAmendmentSettingsDto);
        return ResponseEntity.ok(service.updateOrderAmendmentSettings(OrderAmendmentSettingsMapper.INSTANCE.toModel(orderAmendmentSettingsDto), brandId));
    }

}
