package com.mercedesbenz.om.external.scheduler;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import com.mercedesbenz.om.external.scheduler.process.BulkSchedulerProcessHelper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class BulkOrderScheduler {

	private final BulkSchedulerProcessHelper bulkSchedulerProcessHelper;

	@Scheduled(fixedRateString = "${om-schedule.buildability-bulk-order-job}")
	public void buildabilityCheckJob() {
		bulkSchedulerProcessHelper.processBuildabilityCheck();
	}

	@Scheduled(fixedRateString = "${om-schedule.order-placement-bulk-order-job}")
	public void bulkOrderPlacementJob() {
		bulkSchedulerProcessHelper.processOrderPlacement();
	}
}
