package com.mercedesbenz.om.external.scheduler.process;

import static com.mercedesbenz.om.common.util.OmConstants.BULK_ORDER_PLACEMENT_GENERIC_FAILURE_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.BULK_ORDER_PLACEMENT_PROCESSING_FAILED_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.DB_EXCEPTION;
import static com.mercedesbenz.om.common.util.OmConstants.NULL_FIELD;
import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_BULK_ORDER;
import static java.util.Objects.isNull;

import java.util.Arrays;

import org.springframework.stereotype.Component;

import com.mercedesbenz.om.common.config.MemoryMonitorLogger;
import com.mercedesbenz.om.common.entity.BulkOrderDetails;
import com.mercedesbenz.om.common.entity.enumerated.BulkOrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.ConfigValidationStatus;
import com.mercedesbenz.om.common.service.BulkOrderService;
import com.mercedesbenz.om.common.service.UserNotificationService;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.external.NotificationWebSocketHandler;

import jakarta.persistence.PersistenceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class BulkSchedulerProcessHelper {

	private final BulkOrderService bulkOrderService;
	private final NotificationWebSocketHandler notificationWebSocketHandler;
	private final UserNotificationService userNotificationService;
	private final MemoryMonitorLogger memoryMonitorLogger;

	public void processBuildabilityCheck() {
		var details = bulkOrderService.getBulkOrderDetailsForBuildabilityCheck();
		var bulkMasterIds=bulkOrderService.getAllUniqueBulkMasterFromDetails();
		for (var detail : details) {
			try {
				if (detail.getValidationStatus() == ConfigValidationStatus.CREATED) {
					var bulkMaster = detail.getBulkOrderMaster();
					if (isNull(bulkMaster.getIsbuildabilityLog())) {
						LogUtil.logStart(PROCESS_BULK_ORDER);
						memoryMonitorLogger.logMemoryUsage("Memeory usage before buildabilityCheck process");
						log.info("Bulk Order Buildability check Job started for masterId: {} ", bulkMaster.getId());
					}
					bulkOrderService.processBuildabilityCheck(detail, bulkMaster);
				}
			} catch (Exception exp) {
				log.error("Exception caught during buildability check {}", exp.getMessage());
				bulkOrderService.saveErrorMessageForBuildabilityCheck(detail, exp.getMessage());
			}
		}
		bulkMasterIds.stream().forEach(bulkMasterId->{
			bulkOrderService.getBulkOrderMasterFromMasterId(bulkMasterId).ifPresent(bulkMaster ->{
				if( Boolean.TRUE.equals(bulkMaster.getIsActive())) {
					if (isNull(bulkMaster.getBuildabilityNotification()) && bulkOrderService.areAllBulkOrderDetailsInGreen(bulkMasterId)) {
						bulkOrderService.setBuildabilityNotificationFlag(bulkMaster);
						userNotificationService.populateNotificationForBuildabilityCheckSuccess(
								bulkMaster.getBrand().getId(), bulkMaster.getId().intValue());
						notificationWebSocketHandler.broadcastOnEvent();
						memoryMonitorLogger.logMemoryUsage("Memeory usage after buildabilityCheck process");
						log.info("Bulk Order Buildability check Job ended for masterId: {} ", bulkMaster.getId());
						LogUtil.logEnd();
					}
				}
			});
			
		});
	}

	public void processOrderPlacement() {
		var details = bulkOrderService.getBulkOrderDetailsForOrderPlacement();
		var bulkMasterIds=bulkOrderService.getAllUniqueBulkMasterFromDetails();
		for (var detail : details) {
			try {
				if (detail.getOrderStatus() == BulkOrderStatus.PLACED) {
					var bulkMaster = detail.getBulkOrderMaster();
					if (isNull(bulkMaster.getIsOrderPlacementLog())) {
						LogUtil.logStart(PROCESS_BULK_ORDER);
						memoryMonitorLogger.logMemoryUsage("Memory usage before processBulkOrderPlacement");
						log.info("Bulk Order placement Job started for masterId: {} ", bulkMaster.getId());
					}
					bulkOrderService.processBulkOrderPlacement(detail, bulkMaster);
				}
			} catch (NullPointerException exp) {
				saveErrorMsg(exp, detail, BULK_ORDER_PLACEMENT_PROCESSING_FAILED_MSG + NULL_FIELD);
			}  catch (PersistenceException  exp) {
				saveErrorMsg(exp, detail, BULK_ORDER_PLACEMENT_PROCESSING_FAILED_MSG + DB_EXCEPTION);
			} catch (Exception exp) {
				saveErrorMsg(exp, detail, BULK_ORDER_PLACEMENT_GENERIC_FAILURE_MSG);

			}
		}
		bulkMasterIds.forEach(bulkMasterId->{
			bulkOrderService.getBulkOrderMasterFromMasterId(bulkMasterId).ifPresent(bulkMaster ->{
				if (Boolean.TRUE.equals(bulkMaster.getIsActive())) {
					if (isNull(bulkMaster.getOrderNotification()) && bulkOrderService.getBulkOrderDetailsCountAndActive(bulkMasterId) == bulkOrderService.getCountForBulkOrderDetailsProcessed(bulkMasterId) ) {
						bulkOrderService.setOrderNotificationFlag(bulkMaster);
						bulkOrderService.disableBulkOrderMasterFromBrandId(bulkMaster.getBrand().getId());
						bulkOrderService.populateNotificationAfterBulkOrderPlacement(bulkMaster.getBrand().getId(),
								bulkMaster.getId().intValue());
						notificationWebSocketHandler.broadcastOnEvent();
						memoryMonitorLogger.logMemoryUsage("Memory usage after processBulkOrderPlacement");
						log.info("Bulk Order placement Job ended for masterId: {} ", bulkMaster.getId());
						LogUtil.logEnd();
					}
				}
			});
			
			
		});

	}

	

	private void saveErrorMsg(Exception exp, BulkOrderDetails detail, String errorMsg) {
		logException(exp);
		bulkOrderService.saveErrorMessageForOrderPlacement(detail,errorMsg);	
	}

	private void logException(Exception exp) {
		log.error("Exception caught during bulk order placement: {}", Arrays.toString(exp.getStackTrace()));
	}

}
