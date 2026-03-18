package com.mercedesbenz.om.internal.scheduler;

import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.util.LogUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import static com.mercedesbenz.om.common.util.OmConstants.*;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class MasterDataScheduler {

    private final MasterDataService masterDataService;

    @Scheduled(cron = "${om-schedule.md-validation-cron}")
    public void runNightlyPortfolioValidation(){
        LogUtil.logStart(PROCESS_NIGHTLY_BUILDABILITY_JOB);
        log.info("Nightly buildability job started");
        masterDataService.validate();
        LogUtil.logEndNested(PROCESS_NIGHTLY_BUILDABILITY_JOB);
    }

    @Scheduled(cron = "${om-schedule.md-optional-code-cron}")
    public void runOptionalCodeJob(){
        LogUtil.logStart(PROCESS_NIGHTLY_OPTIONAL_CODE_JOB);
        log.info("Nightly optional code job started");
        masterDataService.optionalCodeJob();
        LogUtil.logEndNested(PROCESS_NIGHTLY_OPTIONAL_CODE_JOB);
    }

    @Scheduled(cron = "${om-schedule.md-nightly-notification-cron}")
    public void runNightlyNotificationJob(){
        LogUtil.logStart(PROCESS_NIGHTLY_NOTIFICATION_JOB);
        log.info("Notifications push started");
        masterDataService.mddNotificationJob();
        LogUtil.logEndNested(PROCESS_NIGHTLY_NOTIFICATION_JOB);
    }
}
