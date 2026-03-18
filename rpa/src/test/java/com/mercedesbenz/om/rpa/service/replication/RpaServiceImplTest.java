package com.mercedesbenz.om.rpa.service.replication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.repository.AfabOrderQueueRepository;
import com.mercedesbenz.om.rpa.property.RpaProperty;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RpaServiceImplTest {

  @Mock
  private RpaProperty rpaProperty;
  @Mock
  private AfabOrderQueueRepository afabOrderQueueRepository;
  @InjectMocks
  private RpaServiceImpl rpaService;

  @Test
  void should_amendOrder() {
    // given
    long id = 6L;
    ArgumentCaptor<AfabOrderQueue> afabOrderQueueArgumentCaptor = ArgumentCaptor
        .forClass(AfabOrderQueue.class);

    // when
    rpaService.amendOrder(id);

    // then
    verify(afabOrderQueueRepository).save(afabOrderQueueArgumentCaptor.capture());
    AfabOrderQueue afabOrderQueue = afabOrderQueueArgumentCaptor.getValue();
    assertEquals(id, afabOrderQueue.getOrderId());
    assertEquals(QueueType.AMENDMENT, afabOrderQueue.getType());
  }

  @Test
  void should_replicateOrder() {
    // given
    long id = 6L;
    ArgumentCaptor<AfabOrderQueue> afabOrderQueueArgumentCaptor = ArgumentCaptor
        .forClass(AfabOrderQueue.class);

    // when
    rpaService.replicateOrder(id);

    // then
    verify(afabOrderQueueRepository).save(afabOrderQueueArgumentCaptor.capture());
    AfabOrderQueue afabOrderQueue = afabOrderQueueArgumentCaptor.getValue();
    assertEquals(id, afabOrderQueue.getOrderId());
    assertEquals(QueueType.FULL_REPLICATION, afabOrderQueue.getType());
  }
}
