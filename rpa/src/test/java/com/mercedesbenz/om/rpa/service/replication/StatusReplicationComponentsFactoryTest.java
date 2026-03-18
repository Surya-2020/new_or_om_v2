package com.mercedesbenz.om.rpa.service.replication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.rpa.AfabDataReplicationDto;
import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.rpa.manager.BaseManager;
import com.mercedesbenz.om.rpa.manager.ManagerProvider;
import com.mercedesbenz.om.rpa.script.Script;
import com.mercedesbenz.om.rpa.script.ScriptFactory;
import com.mercedesbenz.om.rpa.service.AfabInput;
import com.mercedesbenz.om.rpa.service.OrderTask;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusReplicationComponentsFactoryTest {

  @Mock
  private ManagerProvider managerProvider;
  @Mock
  private OrderService orderService;
  @InjectMocks
  private StatusReplicationComponentsFactory factory;

  @Test
  void should_createManager() {
    // given
    OrderTask task = OrderTask.of(null, null, null);
    BaseManager manager = mock(BaseManager.class);
    when(managerProvider.getReplicationManagerFor(task)).thenReturn(manager);

    // when
    BaseManager result = factory.createManager(task);

    // then
    assertNotNull(result);
    assertEquals(manager, result);
    verify(managerProvider).getReplicationManagerFor(task);
  }

  @Test
  void should_createScript() {
    // given
    Script<AfabDataReplicationDto> expected = ScriptFactory.getStatusReplicationScript();
    // when
    Script<AfabDataReplicationDto> result = factory.createScript();
    // then
    assertNotNull(result);
    assertEquals(expected, result);
  }

  @Test
  void should_createInput() {
    // given
    String commissionNumber = "1234";
    Order order = Order.builder()
                       .number(commissionNumber)
                       .build();
    // when
    AfabInput result = factory.createInput(order);
    // then
    assertEquals(commissionNumber, result.getCommissionNumber());
    Map<String, Object> inputData = result.getInputData();
    assertEquals(1, inputData.size());
    assertEquals(commissionNumber, inputData.get("commissionNumber"));
  }

  @Test
  void should_checkIsFor() {
    // given
    OrderTask task = OrderTask.of(null, AfabOrderQueue.builder()
                                                      .type(QueueType.STATUS_REPLICATION)
                                                      .build(), null);
    // when
    boolean result = factory.isFor(task);

    // then
    assertTrue(result);
  }

  @Test
  void should_executeReplicationTask_whenRetrievedDataIsNull() {
    // given
    Order order = Order.builder()
                       .build();

    // when
    factory.createOrderStatusUpdate()
           .execute(order, new AfabDataReplicationDto());

    // then
    verify(orderService).setStatusAndSave(order);
  }

  @Test
  void should_executeReplicationTask_whenRetrievedData() {
    // given
    Order order = Order.builder()
                       .build();
    AfabDataReplicationDto replicationDto = AfabDataReplicationDto
        .builder()
        .hinweis("hinweis")
        .build();

    // when
    factory.createOrderStatusUpdate()
           .execute(order, replicationDto);

    // then
    verify(orderService).setStatusAndSave(order);
  }
}
