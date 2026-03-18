package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.OrderTransmissionDto;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderInfoMetadata;
import com.mercedesbenz.om.common.mapper.OrderInfoSettingsMapper;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/order-info/v1",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class BrandOrderInfoController {

    private final BrandOrderInfoService service;

    @GetMapping("/order-transmission")
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_GS_CRUD_GENERAL_SETTINGS_ORDER')")
    public ResponseEntity<OrderTransmissionDto> getOrderTransmissionSettings(@RequestParam Long brandId, @RequestParam String languageCode) {
        log.info("Entering getOrderTransmissionSettings with brandId: {}, languageCode: {}", brandId, languageCode);
        OrderInfoMetadata orderInfoMetadata = service.getOrderTransmissionMetadata(languageCode);
        OrderTransmissionDto dto = OrderInfoSettingsMapper.INSTANCE.toDto(service.getOrderTransmissionSettings(brandId));
        dto.setOrderInfoMetadata(orderInfoMetadata);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/order-transmission")
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_GS_CRUD_GENERAL_SETTINGS_ORDER')")
    public ResponseEntity<Long> updateOrderTransmissionSettings(@RequestParam Long brandId,
                                                                @RequestBody OrderTransmissionDto orderTransmission) {
        log.info("Entering updateOrderTransmissionSettings with brandId: {}, request:{}", brandId, orderTransmission);
        return ResponseEntity.ok(service.updateOrderTransmissionSettings(OrderInfoSettingsMapper.INSTANCE.toModel(orderTransmission), brandId));
    }
}
