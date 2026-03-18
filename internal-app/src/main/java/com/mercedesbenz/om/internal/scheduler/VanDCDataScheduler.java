package com.mercedesbenz.om.internal.scheduler;

import com.mercedesbenz.om.common.service.VanDCDataService;
import com.mercedesbenz.om.common.util.LogUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_VANDC_DATA;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class VanDCDataScheduler {

    private final VanDCDataService vanDCDataService;
    @Scheduled(cron = "${om-schedule.van-dc-cron}")
    public void deleteEntries(){
        LogUtil.logStart(PROCESS_VANDC_DATA);
        log.info("VanDC Entries Deletion Job started");
        vanDCDataService.deleteEntries();
        log.info("VanDC Entries Deletion Job completed");
        LogUtil.logEnd();
    }
}
