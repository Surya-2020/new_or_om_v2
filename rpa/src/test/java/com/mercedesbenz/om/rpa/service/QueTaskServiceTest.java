package com.mercedesbenz.om.rpa.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.enumeration.QueueType;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class QueTaskServiceTest {

  @InjectMocks
  private QueTaskService queTaskService;
  @Mock
  private AfabOrderQueueService orderQueueService;
  @Mock
  private JobExecutor jobExecutor;
  @Mock
  private Clock clock;


  public void setUpAfabClock() {
    LocalDateTime mockDateTime = getLocalDateTimeFor(14, 10, 0);
    Instant mockInstant = mockDateTime.atZone(ZoneId.systemDefault())
                                      .toInstant();
    when(clock.instant()).thenReturn(mockInstant);
    when(clock.getZone()).thenReturn(ZoneId.systemDefault());
    when(clock.withZone(ZoneId.of("CET"))).thenReturn(clock);
  }

  @ParameterizedTest
  @EnumSource(value = QueueType.class)
  void should_handleScheduledTask(QueueType queueType) {
    setUpAfabClock();
    // given
    long orderId = 123L;
    JobName jobName = mock(JobName.class);
    when(orderQueueService.getTaskFor(jobName))
        .thenReturn(Optional.of(getOrderQueueFor(queueType, orderId)));
    ArgumentCaptor<OrderJob> argumentCaptor = ArgumentCaptor.forClass(OrderJob.class);

    // when
    queTaskService.handleQueueTaskFor(jobName);

    // then
    verify(orderQueueService).getTaskFor(jobName);
    verify(jobExecutor).execute(argumentCaptor.capture());
    OrderJob captorValue = argumentCaptor.getValue();
    assertEquals(jobName, captorValue.getName());
    assertEquals(orderId, captorValue.getOrderId());
    assertEquals(queueType, captorValue.getQueueType());
  }

  @Test
  void should_doNothing_whenNoTask() {
    setUpAfabClock();
    // given
    JobName jobName = mock(JobName.class);
    when(orderQueueService.getTaskFor(jobName)).thenReturn(Optional.empty());

    // when
    queTaskService.handleQueueTaskFor(jobName);

    // then
    verify(orderQueueService).getTaskFor(jobName);
    verify(jobExecutor, never()).execute(any());
  }

  @ParameterizedTest
  @MethodSource("functionalDateTimes")
  void should_checkIsAfabNotDown(LocalDateTime functionalDateTime) {
    // given
    Instant mockInstant = functionalDateTime.atZone(ZoneId.systemDefault())
                                            .toInstant();
    when(clock.instant()).thenReturn(mockInstant);
    when(clock.getZone()).thenReturn(ZoneId.systemDefault());
    when(clock.withZone(ZoneId.of("CET"))).thenReturn(clock);

    // when
    boolean result = queTaskService.isAFABDown();

    //then
    assertFalse(result);
  }

  @ParameterizedTest
  @MethodSource("downDateTimes")
  void should_checkIsAfabDown(LocalDateTime downDateTime) {
    // given
    Instant mockInstant = downDateTime.atZone(ZoneId.systemDefault())
                                      .toInstant();
    when(clock.instant()).thenReturn(mockInstant);
    when(clock.getZone()).thenReturn(ZoneId.systemDefault());
    when(clock.withZone(ZoneId.of("CET"))).thenReturn(clock);

    // when
    boolean result = queTaskService.isAFABDown();

    //then
    assertTrue(result);
  }

  private static LocalDateTime getLocalDateTimeFor(int dayOfMonth, int hour, int minute) {
    return LocalDateTime.of(2024, 10, dayOfMonth, hour, minute);
  }


  private static AfabOrderQueue getOrderQueueFor(QueueType replicate, long orderId) {
    return AfabOrderQueue.builder()
                         .type(replicate)
                         .orderId(orderId)
                         .build();
  }

  private static List<LocalDateTime> functionalDateTimes() {
    return List.of(getLocalDateTimeFor(14, 21, 0),
        getLocalDateTimeFor(14, 23, 0),
        getLocalDateTimeFor(13, 23, 30),
        getLocalDateTimeFor(12, 21, 0)
    );
  }

  private static List<LocalDateTime> downDateTimes() {
    return List.of(getLocalDateTimeFor(14, 21, 1),
        getLocalDateTimeFor(14, 22, 59),
        getLocalDateTimeFor(13, 23, 29),
        getLocalDateTimeFor(12, 21, 1),
        getLocalDateTimeFor(12, 23, 30)
    );
  }

}
