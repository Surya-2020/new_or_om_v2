package com.mercedesbenz.om.internal.scheduler;

import com.mercedesbenz.om.common.service.SalesOrderService;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.internal.NotificationWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_SOD_NOTIFICATION_JOB;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class SalesOrderScheduler {

    private final SalesOrderService salesOrderService;
    private final NotificationWebSocketHandler notificationWebSocketHandler;

    @Scheduled(cron = "${om-schedule.sod-notification-job}")
    public void sodCronJob(){
        LogUtil.logStart(PROCESS_SOD_NOTIFICATION_JOB);
        log.info("SOD Cron Job started");
        salesOrderService.sodNotificationJob();
        notificationWebSocketHandler.broadcastOnEvent();
        LogUtil.logEnd();
    }
}
