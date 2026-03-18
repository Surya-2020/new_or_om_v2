package com.mercedesbenz.om.internal.service;

import com.mercedesbenz.om.common.service.SalesOrderService;
import com.mercedesbenz.om.internal.NotificationWebSocketHandler;
import com.mercedesbenz.om.internal.scheduler.SalesOrderScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SalesOrderSchedulerTest {

  @Mock
  private SalesOrderService salesOrderService;
  @Mock
  private NotificationWebSocketHandler notificationWebSocketHandler;

  @InjectMocks
  private SalesOrderScheduler scheduler;

  @Test
  void shouldNotifySalesKpiMonthlyReport() {
    doNothing().when(salesOrderService).sodNotificationJob();
    doNothing().when(notificationWebSocketHandler).broadcastOnEvent();
    scheduler.sodCronJob();
    verify(salesOrderService, times(1)).sodNotificationJob();
    verify(notificationWebSocketHandler, times(1)).broadcastOnEvent();
  }
}
