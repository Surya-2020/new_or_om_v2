package com.mercedesbenz.om.internal.contoller;

import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_DELIVERY_PLAN_FILENAME;
import static org.springframework.http.HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS;
import static org.springframework.http.HttpHeaders.CONTENT_DISPOSITION;

import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.dto.DeliveryPlanDto;
import com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanStatus;
import com.mercedesbenz.om.common.entity.json.VehicleRequest;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.mapper.DeliveryPlanMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.DeliveryPlanService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.internal.NotificationWebSocketHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_DP_READ_DELIVERYPLAN')")
  public ResponseEntity<DeliveryPlanDto> search(@RequestParam long brandId,
      @Valid @RequestParam @Min(1900) @Max(2100) int year,
      @RequestParam(defaultValue = OmConstants.DEFAULT_LANGUAGE) String language) {
    log.info("Entering search with brandId: {}, year: {}, language: {}", brandId, year, language);
    return ResponseEntity.ok(DeliveryPlanMapper.INSTANCE.toDto(
        deliveryPlanService.internalSearch(brandId, year, language)));
  }

  @GetMapping("/history")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_DP_READ_DELIVERYPLAN')")
  public ResponseEntity<List<DeliveryPlanDto>> history(@RequestParam long brandId,
      @Valid @RequestParam @Min(1900) @Max(2100) int year,
      @RequestParam(defaultValue = OmConstants.DEFAULT_LANGUAGE) String language) {
    log.info("Entering history with brandId: {}, year: {}, language: {}", brandId, year, language);
    return ResponseEntity.ok(
        DeliveryPlanMapper.INSTANCE.toDto(deliveryPlanService.history(brandId, year, language)));
  }

  @PutMapping("/{id}/{status}")
  @PreAuthorize("hasAnyRole('OR_DP_CREATE_UPDATE_DELIVERYPLAN')")
  public ResponseEntity<DeliveryPlanDto> save(@PathVariable long id,
      @PathVariable DeliveryPlanStatus status,
      @RequestBody List<VehicleRequest> vehicleRequest) {
    log.info("Entering edit with id: {}, vehicleRequest: {}, status: {}", id, vehicleRequest,
        status);
    var response = ResponseEntity.ok(
        DeliveryPlanMapper.INSTANCE.toDto(deliveryPlanService.save(id, status, vehicleRequest)));
    notificationWebSocketHandler.broadcastOnEvent();
    return response;
  }

  @GetMapping("/export")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_DP_READ_DELIVERYPLAN')")
  public ResponseEntity<ByteArrayResource> export(@RequestParam long brandId,
      @Valid @RequestParam @Min(1900) @Max(2100) int year, @RequestParam FileType fileType) {
    log.info("Entering exportCsv with brandId: {}, year: {}, fileType: {}", brandId, year,
        fileType);
    return ResponseEntity.ok()
                         .contentType(MediaType.asMediaType(fileType.getMediaType()))
                         .header(CONTENT_DISPOSITION,
                             deliveryPlanService.getFileName(brandId, year,
                                 ATTACHMENT_DELIVERY_PLAN_FILENAME + fileType.getExtension()))
                         .header(ACCESS_CONTROL_EXPOSE_HEADERS,
                             CONTENT_DISPOSITION)
                         .body(new ByteArrayResource(
                             deliveryPlanService.export(brandId, year, fileType)));
  }

  @Operation(
      requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
          mediaType = "application/json-patch+json",
          array = @ArraySchema(schema = @Schema(implementation = JsonPatch.class)),
          examples = @ExampleObject(value = """
              [
              \040
                  {"op":"replace","path":"/reviewed","value":true}
              \040
               ]
              """)
      ))
  )
  @PatchMapping(path = "/{id}", consumes = "application/json-patch+json")
  @PreAuthorize("hasAnyRole('OR_DP_CREATE_UPDATE_DELIVERYPLAN')")
  public ResponseEntity<DeliveryPlanDto> patch(@PathVariable long id,
      @RequestBody String jsonNode) {
    return ResponseEntity.ok(
        DeliveryPlanMapper.INSTANCE.toDto(deliveryPlanService.patch(id, jsonNode)));
  }
}
