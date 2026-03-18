package com.mercedesbenz.om.internal.service;

import com.mercedesbenz.om.common.service.SalesOrderService;
import com.mercedesbenz.om.internal.scheduler.SalesKpiMonthlyReportScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SalesKpiMonthlyReportSchedulerTest {
    @Mock
    private SalesOrderService salesOrderService;

    @InjectMocks
    private SalesKpiMonthlyReportScheduler scheduler;

    @Test
    void shouldNotifySalesKpiMonthlyReport() {
        doNothing().when(salesOrderService).notifySalesKpiMonthlyReport();
        scheduler.notifySalesKpiMonthlyReport();
        verify(salesOrderService, times(1)).notifySalesKpiMonthlyReport();
    }
}
