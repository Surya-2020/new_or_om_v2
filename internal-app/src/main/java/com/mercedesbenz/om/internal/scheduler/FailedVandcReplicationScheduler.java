package com.mercedesbenz.om.internal.scheduler;

import com.mercedesbenz.om.common.service.FailedVandcReplicationService;
import com.mercedesbenz.om.common.util.LogUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_FAILED_VANDC;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class FailedVandcReplicationScheduler {

    private final FailedVandcReplicationService failedVandcReplicationService;

    @Scheduled(cron = "${om-schedule.van-dc-deletion-cron}")
    public void deleteOldEntries(){
        LogUtil.logStart(PROCESS_FAILED_VANDC);
        log.info("Deleting Old VanDC Replication Failed Entries Started");
        failedVandcReplicationService.deleteOldEntries();
        LogUtil.logEnd();
    }
}
