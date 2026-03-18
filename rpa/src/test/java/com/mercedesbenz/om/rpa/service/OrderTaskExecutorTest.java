package com.mercedesbenz.om.rpa.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.rpa.EmptyRpaResult;
import com.mercedesbenz.om.common.dto.rpa.RpaResult;
import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.repository.AfabOrderQueueRepository;
import com.mercedesbenz.om.rpa.manager.BaseManager;
import com.mercedesbenz.om.rpa.script.Script;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderTaskExecutorTest {

  @Mock
  private List<OrderProcessComponentsFactory<? extends RpaResult>> factoryList;
  @Mock
  private AfabOrderQueueRepository afabOrderQueueRepository;

  @Mock
  private Script<EmptyRpaResult> script;
  @Mock
  private OrderProcessComponentsFactory factory;
  @InjectMocks
  private OrderTaskExecutor orderTaskExecutor;

  @ParameterizedTest
  @EnumSource(value = QueueType.class, names = {"CREATION", "AMENDMENT", "ENHANCED_AMENDMENT"})
  void should_executeTransferOrderTask(QueueType queueType) {
    // given
    Order order = getOrderFor(Brand.builder()
                                   .name("brand")
                                   .build());
    OrderTask orderTask = OrderTask.of(JobName.AMEND_ALPHA, getAfabOrderQueueFor(queueType), order);
    when(factoryList.stream()).thenReturn(Stream.of(factory));
    when(factory.isFor(orderTask)).thenReturn(true);
    when(factory.createInput(orderTask.getOrder())).thenReturn(mock(AfabInput.class));
    BaseManager manager = mock(BaseManager.class);
    when(factory.createManager(orderTask)).thenReturn(manager);
    when(factory.createScript()).thenReturn(script);
    when(factory.createOrderStatusUpdate()).thenReturn(mock(PostProcessingTask.class));
    when(script.executeWith(any())).thenReturn(Optional.of(new EmptyRpaResult()));

    // when
    orderTaskExecutor.execute(orderTask);

    // then
    verify(factory).createInput(order);
    verify(factory).createManager(orderTask);
    verify(manager).getScriptExecutablesFor(any());
    verify(factory).createScript();
    verify(script).executeWith(any());
    verify(factory).createOrderStatusUpdate();
    verify(afabOrderQueueRepository).save(any());
  }

  @ParameterizedTest
  @EnumSource(value = QueueType.class, names = {"CREATION", "AMENDMENT", "ENHANCED_AMENDMENT"})
  void should_executeTransferOrderTaskAndNotPutReplicationTaskWhenNotAllowed(QueueType queueType) {
    // given
    Order order = getOrderFor(Brand.builder()
                                   .name("sixt")
                                   .build());
    OrderTask orderTask = OrderTask.of(JobName.AMEND_ALPHA, getAfabOrderQueueFor(queueType), order);
    when(factory.isFor(orderTask)).thenReturn(true);
    when(factoryList.stream()).thenReturn(Stream.of(factory));
    when(factory.createInput(orderTask.getOrder())).thenReturn(mock(AfabInput.class));
    BaseManager manager = mock(BaseManager.class);
    when(factory.createManager(orderTask)).thenReturn(manager);
    when(factory.createScript()).thenReturn(script);
    when(factory.createOrderStatusUpdate()).thenReturn(mock(PostProcessingTask.class));
    when(script.executeWith(any())).thenReturn(Optional.of(new EmptyRpaResult()));

    // when
    orderTaskExecutor.execute(orderTask);

    // then
    verify(factory).createInput(order);
    verify(factory).createManager(orderTask);
    verify(manager).getScriptExecutablesFor(any());
    verify(factory).createScript();
    verify(script).executeWith(any());
    verify(factory).createOrderStatusUpdate();
    verify(afabOrderQueueRepository, never()).save(any());
  }

  @ParameterizedTest
  @EnumSource(value = QueueType.class, names = {"STATUS_REPLICATION", "FULL_REPLICATION"})
  void should_executeReplicationOrderTask(QueueType queueType) {
    // given
    Order order = getOrderFor(null);
    OrderTask orderTask = OrderTask.of(JobName.AMEND_ALPHA, getAfabOrderQueueFor(queueType), order);
    when(factory.isFor(orderTask)).thenReturn(true);
    when(factoryList.stream()).thenReturn(Stream.of(factory));
    when(factory.createInput(orderTask.getOrder())).thenReturn(mock(AfabInput.class));
    BaseManager manager = mock(BaseManager.class);
    when(factory.createManager(orderTask)).thenReturn(manager);
    when(factory.createScript()).thenReturn(script);
    when(factory.createOrderStatusUpdate()).thenReturn(mock(PostProcessingTask.class));
    when(script.executeWith(any())).thenReturn(Optional.of(new EmptyRpaResult()));

    // when
    orderTaskExecutor.execute(orderTask);

    // then
    verify(factory).createInput(order);
    verify(factory).createManager(orderTask);
    verify(manager).getScriptExecutablesFor(any());
    verify(factory).createScript();
    verify(script).executeWith(any());
    verify(factory).createOrderStatusUpdate();
    verify(afabOrderQueueRepository, never()).save(any());
  }

  @Test
  void should_throwUnsupportedOperationException_whenToManyFactoriesFound() {
    // given
    Order order = getOrderFor(null);
    OrderTask orderTask = OrderTask.of(JobName.AMEND_ALPHA,
        getAfabOrderQueueFor(QueueType.AMENDMENT), order);
    when(factory.isFor(orderTask)).thenReturn(true);
    when(factoryList.stream()).thenReturn(Stream.of(factory, factory));

    // when then
    UnsupportedOperationException result = assertThrows(UnsupportedOperationException.class,
        () -> orderTaskExecutor.execute(orderTask));
    verify(factory, times(2)).isFor(orderTask);
    assertEquals("Cannot find component factory for orderTask=AMEND_ALPHA", result.getMessage());
  }

  @Test
  void should_throwUnsupportedOperationException_whenTNoFactoryFound() {
    // given
    Order order = getOrderFor(null);
    OrderTask orderTask = OrderTask.of(JobName.AMEND_ALPHA,
        getAfabOrderQueueFor(QueueType.AMENDMENT), order);
    when(factory.isFor(orderTask)).thenReturn(false);
    when(factoryList.stream()).thenReturn(Stream.of(factory, factory));
    // when then
    UnsupportedOperationException result = assertThrows(UnsupportedOperationException.class,
        () -> orderTaskExecutor.execute(orderTask));
    verify(factory, times(2)).isFor(orderTask);
    assertEquals("Cannot find component factory for orderTask=AMEND_ALPHA", result.getMessage());
  }

  private static AfabOrderQueue getAfabOrderQueueFor(QueueType queueType) {
    return AfabOrderQueue.builder()
                         .type(queueType)
                         .build();
  }

  private static Order getOrderFor(Brand brand) {
    return Order.builder()
                .status(getOrderStatus())
                .brand(brand)
                .build();
  }

  private static OrderStatus getOrderStatus() {
    return OrderStatus.builder()
                      .build();
  }
}
