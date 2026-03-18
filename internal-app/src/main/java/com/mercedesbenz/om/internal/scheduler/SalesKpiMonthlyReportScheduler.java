package com.mercedesbenz.om.internal.scheduler;

import java.time.LocalDateTime;

import com.mercedesbenz.om.common.util.LogUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import com.mercedesbenz.om.common.service.SalesOrderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_MONTHLY_SALES_KPI_JOB;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class SalesKpiMonthlyReportScheduler {

	private final SalesOrderService salesOrderService;

	@Scheduled(cron = "${om-schedule.sd-sales-kpi-monthly-report-cron}")
	public void notifySalesKpiMonthlyReport() {
		LogUtil.logStart(PROCESS_MONTHLY_SALES_KPI_JOB);
		log.info("Entering Sales KPI monthly report generator at :{}", LocalDateTime.now());
		salesOrderService.notifySalesKpiMonthlyReport();
		LogUtil.logEnd();
	}	
}
