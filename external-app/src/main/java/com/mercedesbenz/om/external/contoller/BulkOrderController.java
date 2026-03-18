package com.mercedesbenz.om.external.contoller;


import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.enumeration.FileType.XLSX;
import static org.springframework.http.HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS;
import static org.springframework.http.HttpHeaders.CONTENT_DISPOSITION;

import java.io.IOException;
import static java.util.Objects.nonNull;
import org.springframework.core.io.ByteArrayResource;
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
import org.springframework.web.multipart.MultipartFile;

import com.mercedesbenz.om.common.dto.bulkorder.BulkOrderDto;
import com.mercedesbenz.om.common.dto.request.ExportIdSetRequest;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.service.BulkOrderService;
import com.mercedesbenz.om.common.service.SalesOrderService;
import com.mercedesbenz.om.common.service.UserNotificationService;
import com.mercedesbenz.om.external.NotificationWebSocketHandler;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/bulk-order/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class BulkOrderController {

	private final BulkOrderService bulkOrderService;
	private final SalesOrderService salesOrderService;
	private final NotificationWebSocketHandler notificationWebSocketHandler;
	private final UserNotificationService userNotificationService;

  @PostMapping("/upload")
  @PreAuthorize("hasAnyRole('OR_EXT_BULK_ORDER')")
  public ResponseEntity<Long> uploadExcel(@RequestParam("file") MultipartFile file,
										  @RequestParam("brandId") Long brandId,
										  @RequestParam("language") String language,
										  @RequestParam("userId") String userId) {
    log.info("Entering bulk order upload");
    return ResponseEntity.ok(bulkOrderService.processExcel(file, brandId, language,userId));
  }
  
	@PostMapping("/place-bulk-orders")
	@PreAuthorize("hasAnyRole('OR_EXT_BULK_ORDER')")
	public ResponseEntity<Long> placeBulkOrders(@RequestParam("brandId") long brandId) {
		log.info("Entering bulk order placement");
	    return ResponseEntity.ok(bulkOrderService.placeBulkOrders(brandId));
	}

	@GetMapping("/status")
	@PreAuthorize("hasAnyRole('OR_EXT_BULK_ORDER')")
	public ResponseEntity<BulkOrderDto> getStatus(@RequestParam("brandId") Long brandId) {
		log.info("Entering bulk order status");
		return ResponseEntity.ok(bulkOrderService.getUploadStatus(brandId));
		
	}
	
	@GetMapping("/notification-link")
	@PreAuthorize("hasAnyRole('OR_EXT_BULK_ORDER')")
	public ResponseEntity<BulkOrderDto> getOrderStatus(@RequestParam("brandId") Long brandId,@RequestParam("masterId") Long masterId ) {
		log.info("Entering bulk order process status");
		return ResponseEntity.ok(bulkOrderService.getOrderStatus(brandId,masterId));		
	}
	
	
	@GetMapping("/refresh-buildability-check")
	@PreAuthorize("hasAnyRole('OR_EXT_BULK_ORDER')")
	public ResponseEntity<Long> refresh(@RequestParam("brandId") Long brandId) {
		log.info("Entering bulk order refresh");
		var optionalBulkOrderMaster = bulkOrderService.getBulkOrderMaster(brandId);
		Long id = 0L;
		if(optionalBulkOrderMaster.isPresent()) {
			var bulkMaster = optionalBulkOrderMaster.get();
			id=bulkMaster.getId();
			if (!bulkOrderService.isBuildable(bulkMaster)) {
				var bulkDetails = bulkOrderService.getBulkOrderDetails(bulkMaster.getId());
				if (!bulkOrderService.isBuildable(bulkMaster)) {
					bulkOrderService.refreshBuildabilityCheck(bulkDetails);
					bulkOrderService.saveLastBuildabilityCheckDate(bulkMaster);
					if (bulkOrderService.areAllBulkOrderDetailsInGreen(bulkMaster.getId())) {
						bulkOrderService.setBuildabilityNotificationFlag(bulkMaster);
						userNotificationService.populateNotificationForBuildabilityCheckSuccess(brandId, bulkMaster.getId().intValue());
						notificationWebSocketHandler.broadcastOnEvent();
					}
				}
			}
		}	
		return ResponseEntity.ok(id);
	}
	@PostMapping("/apply")
	@PreAuthorize("hasAnyRole('OR_EXT_BULK_ORDER')")
	public ResponseEntity<Long> apply(@RequestParam("detailId") Long detailId,
			@RequestBody SessionAlternative sessionAlternative) {
		log.info("Entering bulk order apply");
		var optionalDetail = bulkOrderService.getBulkDetail(detailId);
		Long id = 0L;
		if (optionalDetail.isPresent()) {
			var bulkDetails = optionalDetail.get();
			id = bulkOrderService.updateConfigurationId(bulkDetails, sessionAlternative);
			var bulkOrderMaster = bulkDetails.getBulkOrderMaster();
			if (bulkOrderService.areAllBulkOrderDetailsInGreen(bulkOrderMaster.getId())) {
				bulkOrderService.setBuildabilityNotificationFlag(bulkOrderMaster);
				userNotificationService.populateNotificationForBuildabilityCheckSuccess(bulkOrderMaster.getBrand().getId(), bulkOrderMaster.getId().intValue());
				notificationWebSocketHandler.broadcastOnEvent();
			}
		}
		return ResponseEntity.ok(id);
	}

	@GetMapping("/buildability-check")
	@PreAuthorize("hasAnyRole('OR_EXT_BULK_ORDER')")
	public ResponseEntity<SessionAlternatives> buildabilityCheck(@RequestParam("detailId") Long detailId) {
		log.info("Entering bulk order buildability check");
		return ResponseEntity.ok(bulkOrderService.buildabilityCheck(detailId));
	}

	@GetMapping("/retrieve")
	@PreAuthorize("hasAnyRole('OR_EXT_BULK_ORDER')")
	public ResponseEntity<Long> retrieve(@RequestParam("detailId") Long detailId) {
		log.info("Entering bulk order retrieve");
		return ResponseEntity.ok(bulkOrderService.retrieve(detailId));
	}


	@DeleteMapping("/delete-detail")
	@PreAuthorize("hasAnyRole('OR_EXT_BULK_ORDER')")
	public ResponseEntity<Long> deleteDetail(@RequestParam("detailId") Long detailId) {
		log.info("Entering delete detail");
		var bulkOrderMaster=bulkOrderService.deleteDetail(detailId);
		if(nonNull(bulkOrderMaster) && Boolean.TRUE.equals(bulkOrderMaster.getIsActive())) {
			if (bulkOrderService.areAllBulkOrderDetailsInGreen(bulkOrderMaster.getId())) {
				bulkOrderService.setBuildabilityNotificationFlag(bulkOrderMaster);
				userNotificationService.populateNotificationForBuildabilityCheckSuccess(bulkOrderMaster.getBrand().getId(), bulkOrderMaster.getId().intValue());
				notificationWebSocketHandler.broadcastOnEvent();
			}
		}
		return ResponseEntity.ok(detailId);
	}

	@PostMapping("/export/bulk-orders")
	@PreAuthorize("hasAnyRole('OR_EXT_BULK_ORDER')")
	public ResponseEntity<ByteArrayResource> exportBulkOrders(@RequestParam long brandId,
			@RequestBody @Valid ExportIdSetRequest<Long> request) throws IOException {
		log.info("Entering bulk order downloads");
		request.validateFileType(CSV, XLSX);
		var fileName = salesOrderService.generateGeneralFileName(brandId, request.getIds(), request.getFileType());
		return ResponseEntity.ok().contentType(MediaType.asMediaType(request.getFileType().getMediaType()))
				.header(CONTENT_DISPOSITION, fileName.get(1))
				.header(ACCESS_CONTROL_EXPOSE_HEADERS, CONTENT_DISPOSITION)
				.body(
				 new ByteArrayResource(salesOrderService.exportGeneral(brandId, request.getIds(),
						request.getFileType(), fileName.get(0))));
	}

  @DeleteMapping("/delete-session")
  @PreAuthorize("hasAnyRole('OR_EXT_BULK_ORDER')")
  public ResponseEntity<Long> deleteBulkOrderMaster(@RequestParam("brandId") Long brandId) {
    log.info("Entering delete session");
    return ResponseEntity.ok(bulkOrderService.disableBulkOrderMasterFromBrandId(brandId));
  }

}
