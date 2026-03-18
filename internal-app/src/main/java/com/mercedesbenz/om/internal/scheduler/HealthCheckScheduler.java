package com.mercedesbenz.om.internal.scheduler;

import com.mercedesbenz.om.common.service.HealthCheckService;
import com.mercedesbenz.om.common.util.LogUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_HEALTHCHECK;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class HealthCheckScheduler {

    private final HealthCheckService service;

    @Scheduled(cron = "${om-schedule.health}")
    public void run(){
        LogUtil.logStart(PROCESS_HEALTHCHECK);
        service.checkHealth();
        LogUtil.logEnd();
    }
}
