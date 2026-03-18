
package com.mercedesbenz.om.rpa.service;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.repository.AfabOrderQueueRepository;
import com.mercedesbenz.om.common.service.BrandService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;


@ExtendWith(MockitoExtension.class)
class QueueServiceTest {

  @InjectMocks
  private QueueService queueService;
  @Mock
  private AfabOrderQueueRepository afabOrderQueueRepository;
  @Mock
  private BrandService brandService;
  @Mock
  private QueTaskService queTaskService;

  @Test
  void should_retryAmendment() {
    // given
    List<String> retryableAmendmentStatusStates = List.of(
        StatusState.CREATION_REQUEST_SENT.toString(),
        StatusState.TRANSMISSION_FAILED.toString()
    );
    List<String> rpaBrands = List.of("brand1", "brand2");
    when(brandService.getRpaTransferredBrandsNames()).thenReturn(rpaBrands);
    // when
    queueService.retryAmendment();
    // then
    verify(afabOrderQueueRepository)
        .addOrdersForAmendmentRetry(retryableAmendmentStatusStates, rpaBrands);
    verify(brandService).getRpaTransferredBrandsNames();
  }

  @Test
  void should_updateQueryWithReplicationOrders() {
    // given when
    queueService.updateQueryWithReplicationOrders();
    // then
    verify(afabOrderQueueRepository).addOrdersForReplication();
  }

  @Test
  void should_notUpdateQueryWithReplicationOrders() {
    // given
    ReflectionTestUtils.setField(queueService, "isReplicationAutoCreationOn", false);
    // when
    queueService.updateQueryWithReplicationOrders();
    // then
    verify(afabOrderQueueRepository, never()).addOrdersForReplication();
  }

  @Test
  void should_handleScheduledFixedDelayTaskOne() {
    // given when
    queueService.handleScheduledFixedDelayTaskOne();
    // then
    verify(queTaskService).handleQueueTaskFor(JobName.REPLICATE_ALPHA);
  }

  @Test
  void should_handleScheduledFixedDelayTaskTwo() {
    // given when
    queueService.handleScheduledFixedDelayTaskTwo();
    // then
    verify(queTaskService).handleQueueTaskFor(JobName.REPLICATE_BETA);
  }

  @Test
  void should_handleScheduledFixedDelayTaskThree() {
    // given when
    queueService.handleScheduledFixedDelayTaskThree();
    // then
    verify(queTaskService).handleQueueTaskFor(JobName.AMEND_BETA);
  }

  @Test
  void should_handleScheduledFixedDelayTaskFour() {
    // given when
    queueService.handleScheduledFixedDelayTaskFour();
    // then
    verify(queTaskService).handleQueueTaskFor(JobName.AMEND_ALPHA);
  }

  @Test
  void should_handleScheduledFixedDelayTaskFive() {
    // given when
    queueService.handleScheduledFixedDelayTaskFive();
    // then
    verify(queTaskService).handleQueueTaskFor(JobName.CREATE_ALPHA);
  }

  @Test
  void should_handleScheduledFixedDelayTaskSix() {
    // given when
    queueService.handleScheduledFixedDelayTaskSix();
    // then
    verify(queTaskService).handleQueueTaskFor(JobName.CREATE_BETA);
  }
}

