package com.mercedesbenz.om.external.contoller;

import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_DELIVERY_PLAN_FILENAME;

import com.mercedesbenz.om.common.dto.DeliveryPlanDto;
import com.mercedesbenz.om.common.dto.response.ApiV1OrderResponse;
import com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanStatus;
import com.mercedesbenz.om.common.entity.json.VehicleRequest;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.mapper.DeliveryPlanMapper;
import com.mercedesbenz.om.common.mapper.OrderMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.DeliveryPlanService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.external.NotificationWebSocketHandler;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/delivery-plan/v1")
public class DeliveryPlanController {

  private final AuthorityHelper authorityHelper;
  private final DeliveryPlanService deliveryPlanService;
  private final NotificationWebSocketHandler notificationWebSocketHandler;

  @GetMapping("/search")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_DP_READ_DELIVERYPLAN')")
  public ResponseEntity<DeliveryPlanDto> search(@RequestParam long brandId,
      @Valid @RequestParam @Min(1900) @Max(2100) int year,
      @RequestParam(defaultValue = OmConstants.DEFAULT_LANGUAGE) String language) {
    log.info("Entering search with brand id: {}, year: {}, language: {}", brandId, year, language);
    return ResponseEntity.ok(DeliveryPlanMapper.INSTANCE.toDto(
        deliveryPlanService.externalSearch(brandId, year, language)));
  }

  @GetMapping("/history")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_DP_READ_DELIVERYPLAN')")
  public ResponseEntity<List<DeliveryPlanDto>> history(@RequestParam long brandId,
      @Valid @RequestParam @Min(1900) @Max(2100) int year,
      @RequestParam(defaultValue = OmConstants.DEFAULT_LANGUAGE) String language) {
    log.info("Entering history with brandId: {}, year: {}, language: {}", brandId, year, language);
    return ResponseEntity.ok(
        DeliveryPlanMapper.INSTANCE.toDto(deliveryPlanService.history(brandId, year, language)));
  }

  @PutMapping("/{id}/{status}")
  @PreAuthorize("hasAnyRole('OR_EXT_DP_UPDATE_DELIVERYPLAN')")
  public ResponseEntity<DeliveryPlanDto> save(@PathVariable long id,
      @PathVariable DeliveryPlanStatus status,
      @RequestBody List<VehicleRequest> request) {
    log.info("Entering edit with id: {}, request: {}, status: {}", id, request, status);
    var response = ResponseEntity.ok(
        DeliveryPlanMapper.INSTANCE.toDto(deliveryPlanService.save(id, status, request)));
    notificationWebSocketHandler.broadcastOnEvent();
    return response;
  }

  @GetMapping("/export")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_DP_READ_DELIVERYPLAN')")
  public ResponseEntity<ByteArrayResource> exportCsv(@RequestParam long brandId,
      @Valid @RequestParam @Min(1900) @Max(2100) int year, @RequestParam FileType fileType) {
    log.info("Entering exportCsv with brandId: {}, year: {}, fileType: {}", brandId, year,
        fileType);

    return ResponseEntity.ok()
                         .contentType(MediaType.asMediaType(fileType.getMediaType()))
                         .header(HttpHeaders.CONTENT_DISPOSITION,
                             deliveryPlanService.getFileName(brandId, year,
                                 ATTACHMENT_DELIVERY_PLAN_FILENAME + fileType.getExtension()))
                         .header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
                             HttpHeaders.CONTENT_DISPOSITION)
                         .body(new ByteArrayResource(
                             deliveryPlanService.export(brandId, year, fileType)));
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasAnyRole('OR_EXT_DP_UPDATE_DELIVERYPLAN')")
  public ResponseEntity<Long> updateComment(@PathVariable long id, @RequestParam String comment) {
    log.info("Entering updateComment with deliveryPlanId: {}, comment: {}", id, comment);
    var response =  ResponseEntity.ok(deliveryPlanService.updateComment(id, comment));
    notificationWebSocketHandler.broadcastOnEvent();
    return response;
  }

  @PostMapping("/orders")
  @PreAuthorize("hasAnyRole('OR_EXT_DP_UPDATE_DELIVERYPLAN')")
  public ResponseEntity<List<ApiV1OrderResponse>> createByDeliveryPlan(
      @RequestParam long deliveryPlanId) {
    log.info("Entering createByDeliveryPlan with deliveryPlanId: {}", deliveryPlanId);
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(OrderMapper.INSTANCE.toResponse(
            deliveryPlanService.createOrdersFromDeliveryPlan(deliveryPlanId)));
  }

}
