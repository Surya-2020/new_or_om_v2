package com.mercedesbenz.om.rpa.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.repository.AfabOrderQueueRepository;
import com.mercedesbenz.om.rpa.property.JobProperty;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AfabOrderQueueServiceTest {

  @Mock
  private AfabOrderQueueRepository afabOrderQueueRepository;
  @Mock
  private JobProperty jobProperty;
  @Mock
  private JobName jobName;
  @InjectMocks
  private AfabOrderQueueService orderQueueService;

  @Test
  void should_notGetTaskForJob_whenJobIsInactive() {
    // given
    when(jobName.isActive(jobProperty)).thenReturn(false);

    // when
    Optional<AfabOrderQueue> result = orderQueueService.getTaskFor(jobName);

    // then
    assertTrue(result.isEmpty());
    verify(afabOrderQueueRepository, never()).getNextInQueueFor(anyCollection());
  }

  @Test
  void should_getTask_whenMainTaskForJobIsAvailable() {
    // given
    when(jobName.isActive(jobProperty)).thenReturn(true);
    AfabOrderQueue afabOrderQueue = AfabOrderQueue.builder()
                                                  .build();
    List<Integer> mainQueueTypes = List.of(1, 2);
    when(jobName.getOrdinalMainQueueTypes()).thenReturn(mainQueueTypes);
    when(afabOrderQueueRepository.getNextInQueueFor(anyCollection())).thenReturn(afabOrderQueue);

    // when
    Optional<AfabOrderQueue> result = orderQueueService.getTaskFor(jobName);

    // then
    assertTrue(result.isPresent());
    assertEquals(afabOrderQueue, result.get());
    verify(afabOrderQueueRepository).getNextInQueueFor(mainQueueTypes);
  }

  @Test
  void should_getTask_whenSecondaryTaskForJobIsAvailable() {
    // given
    when(jobName.isActive(jobProperty)).thenReturn(true);
    AfabOrderQueue afabOrderQueue = AfabOrderQueue.builder()
                                                  .build();
    List<Integer> mainQueueTypes = List.of(1, 2);
    when(jobName.getOrdinalMainQueueTypes()).thenReturn(mainQueueTypes);
    List<Integer> secondaryQueueTypes = List.of(1, 2, 3);
    when(jobName.getOrdinalSecondaryQueueTypes()).thenReturn(secondaryQueueTypes);
    when(afabOrderQueueRepository.getNextInQueueFor(anyCollection()))
        .thenReturn(null)
        .thenReturn(afabOrderQueue);

    // when
    Optional<AfabOrderQueue> result = orderQueueService.getTaskFor(jobName);

    // then
    assertTrue(result.isPresent());
    assertEquals(afabOrderQueue, result.get());
    verify(afabOrderQueueRepository).getNextInQueueFor(mainQueueTypes);
    verify(afabOrderQueueRepository).getNextInQueueFor(secondaryQueueTypes);
  }

  @Test
  void should_notGetTask_whenNetherMainNorSecondaryTaskForJobIsAvailable() {
    // given
    when(jobName.isActive(jobProperty)).thenReturn(true);
    List<Integer> mainQueueTypes = List.of(1, 2);
    when(jobName.getOrdinalMainQueueTypes()).thenReturn(mainQueueTypes);
    List<Integer> secondaryQueueTypes = List.of(1, 2, 3);
    when(jobName.getOrdinalSecondaryQueueTypes()).thenReturn(secondaryQueueTypes);
    when(afabOrderQueueRepository.getNextInQueueFor(anyCollection()))
        .thenReturn(null)
        .thenReturn(null);

    // when
    Optional<AfabOrderQueue> result = orderQueueService.getTaskFor(jobName);

    // then
    assertTrue(result.isEmpty());
    verify(afabOrderQueueRepository).getNextInQueueFor(mainQueueTypes);
    verify(afabOrderQueueRepository).getNextInQueueFor(secondaryQueueTypes);
  }

  @Test
  void should_deleteQueueTask() {
    // given
    AfabOrderQueue afabOrderQueue = AfabOrderQueue.builder()
                                                  .build();
    // when
    orderQueueService.deleteQueueTask(afabOrderQueue);
    // then
    verify(afabOrderQueueRepository).delete(afabOrderQueue);
  }
}
