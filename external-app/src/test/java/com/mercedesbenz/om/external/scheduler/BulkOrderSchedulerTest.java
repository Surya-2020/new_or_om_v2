package com.mercedesbenz.om.external.scheduler;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mercedesbenz.om.external.scheduler.process.BulkSchedulerProcessHelper;

@ExtendWith(MockitoExtension.class)
class BulkOrderSchedulerTest {

    @Mock
    private BulkSchedulerProcessHelper bulkSchedulerProcessHelper;

    @InjectMocks
    private BulkOrderScheduler bulkOrderScheduler;

    @Test
    void buildabilityCheckJob_shouldDelegateToBulkSchedulerProcessHelper() {
        doNothing().when(bulkSchedulerProcessHelper).processBuildabilityCheck();

        bulkOrderScheduler.buildabilityCheckJob();

        verify(bulkSchedulerProcessHelper, times(1)).processBuildabilityCheck();
    }

    @Test
    void bulkOrderPlacementJob_shouldDelegateToBulkSchedulerProcessHelper() {
        doNothing().when(bulkSchedulerProcessHelper).processOrderPlacement();

        bulkOrderScheduler.bulkOrderPlacementJob();

        verify(bulkSchedulerProcessHelper, times(1)).processOrderPlacement();
    }
}
