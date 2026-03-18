package com.mercedesbenz.om.external.scheduler.process;

import static com.mercedesbenz.om.common.util.OmConstants.BULK_ORDER_PLACEMENT_GENERIC_FAILURE_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.BULK_ORDER_PLACEMENT_PROCESSING_FAILED_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.DB_EXCEPTION;
import static com.mercedesbenz.om.common.util.OmConstants.NULL_FIELD;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.PersistenceException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mercedesbenz.om.common.config.MemoryMonitorLogger;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BulkOrderDetails;
import com.mercedesbenz.om.common.entity.BulkOrderMaster;
import com.mercedesbenz.om.common.entity.enumerated.BulkOrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.ConfigValidationStatus;
import com.mercedesbenz.om.common.service.BulkOrderService;
import com.mercedesbenz.om.common.service.UserNotificationService;
import com.mercedesbenz.om.external.NotificationWebSocketHandler;

@ExtendWith(MockitoExtension.class)
class BulkSchedulerProcessHelperTest {

    @Mock
    private BulkOrderService bulkOrderService;
    @Mock
    private NotificationWebSocketHandler notificationWebSocketHandler;
    @Mock
    private UserNotificationService userNotificationService;
    @Mock
    private MemoryMonitorLogger memoryMonitorLogger;

    @InjectMocks
    private BulkSchedulerProcessHelper helper;

    private Brand brand;
    private BulkOrderMaster bulkMaster;
    private BulkOrderDetails detail;

    @BeforeEach
    void setUp() {
        brand = Brand.builder().id(1L).name("TestBrand").customerNumber("111").nstPrefixes(List.of()).build();
        bulkMaster = BulkOrderMaster.builder()
                .id(10L)
                .brand(brand)
                .isActive(true)
                .isbuildabilityLog(null)
                .isOrderPlacementLog(null)
                .buildabilityNotification(null)
                .orderNotification(null)
                .build();
        detail = BulkOrderDetails.builder()
                .id(100L)
                .bulkOrderMaster(bulkMaster)
                .validationStatus(ConfigValidationStatus.CREATED)
                .orderStatus(BulkOrderStatus.PLACED)
                .build();
    }

    // ─── processBuildabilityCheck ──────────────────────────────────────────────

    @Test
    void processBuildabilityCheck_shouldCallServiceForCreatedDetail() {
        when(bulkOrderService.getBulkOrderDetailsForBuildabilityCheck()).thenReturn(List.of(detail));
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of(10L));
        when(bulkOrderService.getBulkOrderMasterFromMasterId(10L)).thenReturn(Optional.of(bulkMaster));
        when(bulkOrderService.areAllBulkOrderDetailsInGreen(10L)).thenReturn(false);
        doNothing().when(memoryMonitorLogger).logMemoryUsage(any());

        helper.processBuildabilityCheck();

        verify(bulkOrderService).processBuildabilityCheck(detail, bulkMaster);
    }

    @Test
    void processBuildabilityCheck_shouldSkipDetailWithNonCreatedStatus() {
        detail = detail.toBuilder().validationStatus(ConfigValidationStatus.RED).build();
        when(bulkOrderService.getBulkOrderDetailsForBuildabilityCheck()).thenReturn(List.of(detail));
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of());

        helper.processBuildabilityCheck();

        verify(bulkOrderService, never()).processBuildabilityCheck(any(), any());
    }

    @Test
    void processBuildabilityCheck_shouldSaveErrorOnException() {
        when(bulkOrderService.getBulkOrderDetailsForBuildabilityCheck()).thenReturn(List.of(detail));
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of());
        doNothing().when(memoryMonitorLogger).logMemoryUsage(any());
        doThrow(new RuntimeException("check failed")).when(bulkOrderService).processBuildabilityCheck(detail, bulkMaster);

        helper.processBuildabilityCheck();

        verify(bulkOrderService).saveErrorMessageForBuildabilityCheck(detail, "check failed");
    }

    @Test
    void processBuildabilityCheck_shouldSendNotificationWhenAllDetailsInGreen() {
        when(bulkOrderService.getBulkOrderDetailsForBuildabilityCheck()).thenReturn(List.of(detail));
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of(10L));
        when(bulkOrderService.getBulkOrderMasterFromMasterId(10L)).thenReturn(Optional.of(bulkMaster));
        when(bulkOrderService.areAllBulkOrderDetailsInGreen(10L)).thenReturn(true);
        doNothing().when(memoryMonitorLogger).logMemoryUsage(any());

        helper.processBuildabilityCheck();

        verify(bulkOrderService).setBuildabilityNotificationFlag(bulkMaster);
        verify(userNotificationService).populateNotificationForBuildabilityCheckSuccess(brand.getId(), bulkMaster.getId().intValue());
        verify(notificationWebSocketHandler).broadcastOnEvent();
    }

    @Test
    void processBuildabilityCheck_shouldSkipNotificationWhenMasterNotActive() {
        bulkMaster = bulkMaster.toBuilder().isActive(false).build();
        when(bulkOrderService.getBulkOrderDetailsForBuildabilityCheck()).thenReturn(List.of());
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of(10L));
        when(bulkOrderService.getBulkOrderMasterFromMasterId(10L)).thenReturn(Optional.of(bulkMaster));

        helper.processBuildabilityCheck();

        verify(bulkOrderService, never()).setBuildabilityNotificationFlag(any());
        verify(notificationWebSocketHandler, never()).broadcastOnEvent();
    }

    @Test
    void processBuildabilityCheck_shouldSkipNotificationWhenAlreadySent() {
        bulkMaster = bulkMaster.toBuilder().buildabilityNotification(true).build();
        when(bulkOrderService.getBulkOrderDetailsForBuildabilityCheck()).thenReturn(List.of());
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of(10L));
        when(bulkOrderService.getBulkOrderMasterFromMasterId(10L)).thenReturn(Optional.of(bulkMaster));

        helper.processBuildabilityCheck();

        verify(bulkOrderService, never()).setBuildabilityNotificationFlag(any());
        verify(notificationWebSocketHandler, never()).broadcastOnEvent();
    }

    @Test
    void processBuildabilityCheck_shouldSkipNotificationWhenNotAllDetailsInGreen() {
        when(bulkOrderService.getBulkOrderDetailsForBuildabilityCheck()).thenReturn(List.of());
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of(10L));
        when(bulkOrderService.getBulkOrderMasterFromMasterId(10L)).thenReturn(Optional.of(bulkMaster));
        when(bulkOrderService.areAllBulkOrderDetailsInGreen(10L)).thenReturn(false);

        helper.processBuildabilityCheck();

        verify(bulkOrderService, never()).setBuildabilityNotificationFlag(any());
        verify(notificationWebSocketHandler, never()).broadcastOnEvent();
    }

    // ─── processOrderPlacement ─────────────────────────────────────────────────

    @Test
    void processOrderPlacement_shouldCallServiceForPlacedDetail() {
        when(bulkOrderService.getBulkOrderDetailsForOrderPlacement()).thenReturn(List.of(detail));
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of(10L));
        when(bulkOrderService.getBulkOrderMasterFromMasterId(10L)).thenReturn(Optional.of(bulkMaster));
        when(bulkOrderService.getBulkOrderDetailsCountAndActive(10L)).thenReturn(1L);
        when(bulkOrderService.getCountForBulkOrderDetailsProcessed(10L)).thenReturn(0L);
        doNothing().when(memoryMonitorLogger).logMemoryUsage(any());

        helper.processOrderPlacement();

        verify(bulkOrderService).processBulkOrderPlacement(detail, bulkMaster);
    }

    @Test
    void processOrderPlacement_shouldSkipDetailWithNonPlacedStatus() {
        detail = detail.toBuilder().orderStatus(BulkOrderStatus.CREATED).build();
        when(bulkOrderService.getBulkOrderDetailsForOrderPlacement()).thenReturn(List.of(detail));
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of());

        helper.processOrderPlacement();

        verify(bulkOrderService, never()).processBulkOrderPlacement(any(), any());
    }

    @Test
    void processOrderPlacement_shouldSaveErrorOnNullPointerException() {
        when(bulkOrderService.getBulkOrderDetailsForOrderPlacement()).thenReturn(List.of(detail));
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of());
        doNothing().when(memoryMonitorLogger).logMemoryUsage(any());
        doThrow(new NullPointerException("null field")).when(bulkOrderService).processBulkOrderPlacement(detail, bulkMaster);

        helper.processOrderPlacement();

        verify(bulkOrderService).saveErrorMessageForOrderPlacement(detail,
                BULK_ORDER_PLACEMENT_PROCESSING_FAILED_MSG + NULL_FIELD);
    }

    @Test
    void processOrderPlacement_shouldSaveErrorOnPersistenceException() {
        when(bulkOrderService.getBulkOrderDetailsForOrderPlacement()).thenReturn(List.of(detail));
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of());
        doNothing().when(memoryMonitorLogger).logMemoryUsage(any());
        doThrow(new PersistenceException("db error")).when(bulkOrderService).processBulkOrderPlacement(detail, bulkMaster);

        helper.processOrderPlacement();

        verify(bulkOrderService).saveErrorMessageForOrderPlacement(detail,
                BULK_ORDER_PLACEMENT_PROCESSING_FAILED_MSG + DB_EXCEPTION);
    }

    @Test
    void processOrderPlacement_shouldSaveErrorOnGenericException() {
        when(bulkOrderService.getBulkOrderDetailsForOrderPlacement()).thenReturn(List.of(detail));
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of());
        doNothing().when(memoryMonitorLogger).logMemoryUsage(any());
        doThrow(new RuntimeException("unexpected")).when(bulkOrderService).processBulkOrderPlacement(detail, bulkMaster);

        helper.processOrderPlacement();

        verify(bulkOrderService).saveErrorMessageForOrderPlacement(detail, BULK_ORDER_PLACEMENT_GENERIC_FAILURE_MSG);
    }

    @Test
    void processOrderPlacement_shouldSendNotificationWhenAllConditionsMet() {
        when(bulkOrderService.getBulkOrderDetailsForOrderPlacement()).thenReturn(List.of(detail));
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of(10L));
        when(bulkOrderService.getBulkOrderMasterFromMasterId(10L)).thenReturn(Optional.of(bulkMaster));
        when(bulkOrderService.getBulkOrderDetailsCountAndActive(10L)).thenReturn(1L);
        when(bulkOrderService.getCountForBulkOrderDetailsProcessed(10L)).thenReturn(1L);
        doNothing().when(memoryMonitorLogger).logMemoryUsage(any());

        helper.processOrderPlacement();

        verify(bulkOrderService).setOrderNotificationFlag(bulkMaster);
        verify(bulkOrderService).disableBulkOrderMasterFromBrandId(brand.getId());
        verify(bulkOrderService).populateNotificationAfterBulkOrderPlacement(brand.getId(), bulkMaster.getId().intValue());
        verify(notificationWebSocketHandler).broadcastOnEvent();
    }

    @Test
    void processOrderPlacement_shouldSkipNotificationWhenMasterNotActive() {
        bulkMaster = bulkMaster.toBuilder().isActive(false).build();
        when(bulkOrderService.getBulkOrderDetailsForOrderPlacement()).thenReturn(List.of());
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of(10L));
        when(bulkOrderService.getBulkOrderMasterFromMasterId(10L)).thenReturn(Optional.of(bulkMaster));

        helper.processOrderPlacement();

        verify(bulkOrderService, never()).setOrderNotificationFlag(any());
        verify(notificationWebSocketHandler, never()).broadcastOnEvent();
    }

    @Test
    void processOrderPlacement_shouldSkipNotificationWhenOrderNotificationAlreadySent() {
        bulkMaster = bulkMaster.toBuilder().orderNotification(true).build();
        when(bulkOrderService.getBulkOrderDetailsForOrderPlacement()).thenReturn(List.of());
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of(10L));
        when(bulkOrderService.getBulkOrderMasterFromMasterId(10L)).thenReturn(Optional.of(bulkMaster));

        helper.processOrderPlacement();

        verify(bulkOrderService, never()).setOrderNotificationFlag(any());
        verify(notificationWebSocketHandler, never()).broadcastOnEvent();
    }

    @Test
    void processOrderPlacement_shouldSkipNotificationWhenCountsDoNotMatch() {
        when(bulkOrderService.getBulkOrderDetailsForOrderPlacement()).thenReturn(List.of());
        when(bulkOrderService.getAllUniqueBulkMasterFromDetails()).thenReturn(List.of(10L));
        when(bulkOrderService.getBulkOrderMasterFromMasterId(10L)).thenReturn(Optional.of(bulkMaster));
        when(bulkOrderService.getBulkOrderDetailsCountAndActive(10L)).thenReturn(3L);
        when(bulkOrderService.getCountForBulkOrderDetailsProcessed(10L)).thenReturn(2L);

        helper.processOrderPlacement();

        verify(bulkOrderService, never()).setOrderNotificationFlag(any());
        verify(notificationWebSocketHandler, never()).broadcastOnEvent();
    }
}
