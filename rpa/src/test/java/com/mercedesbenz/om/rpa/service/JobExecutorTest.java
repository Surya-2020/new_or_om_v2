package com.mercedesbenz.om.rpa.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.entity.AfabFailedOrder;
import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.repository.FailedOrderRepository;
import com.mercedesbenz.om.common.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JobExecutorTest {

  @Mock
  private OrderService orderService;
  @Mock
  private OrderTaskExecutor taskExecutor;
  @Mock
  private FailedOrderRepository failedOrderRepository;
  @InjectMocks
  private JobExecutor jobExecutor;

  @Test
  void should_executeJob() {
    // given
    OrderJob job = new OrderJob(JobName.AMEND_BETA, getAfabOrderQueue());
    when(orderService.findById(1L)).thenReturn(getOrder());
    // when
    jobExecutor.execute(job);
    // then
    verify(orderService).findById(1L);
    verify(taskExecutor).execute(any());
  }

  @Test
  void should_HandleException() {
    // given
    OrderJob job = new OrderJob(JobName.AMEND_BETA, getAfabOrderQueue());
    when(orderService.findById(1L)).thenReturn(getOrder());
    doThrow(new RuntimeException("Error")).when(taskExecutor)
                                          .execute(any());
    ArgumentCaptor<AfabFailedOrder> afabFailedOrderArgumentCaptor = ArgumentCaptor
        .forClass(AfabFailedOrder.class);
    // when
    jobExecutor.execute(job);
    // then
    verify(orderService).findById(1L);
    verify(failedOrderRepository).save(afabFailedOrderArgumentCaptor.capture());
    verify(orderService).setStatusAndSave(any(Order.class));
    AfabFailedOrder captorValue = afabFailedOrderArgumentCaptor.getValue();
    assertEquals("Error", captorValue.getDescription());
    assertEquals("123", captorValue.getCommissionNumber());
    assertEquals(1L, captorValue.getOrderId());
    assertEquals(QueueType.AMENDMENT, captorValue.getType());
  }

  private static Order getOrder() {
    return Order.builder()
                .id(1L)
                .brand(getBrand())
                .number("123")
                .build();
  }

  private static Brand getBrand() {
    return Brand.builder()
                .id(2L)
                .build();
  }

  private static AfabOrderQueue getAfabOrderQueue() {
    return AfabOrderQueue.builder()
                         .orderId(1L)
                         .type(QueueType.AMENDMENT)
                         .build();
  }
}
