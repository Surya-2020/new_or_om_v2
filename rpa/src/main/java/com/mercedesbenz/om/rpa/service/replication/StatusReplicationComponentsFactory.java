package com.mercedesbenz.om.rpa.service.replication;

import static java.util.Objects.nonNull;

import com.mercedesbenz.om.common.dto.rpa.AfabDataReplicationDto;
import com.mercedesbenz.om.common.dto.rpa.RpaResult;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.mapper.OrderMapper;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.rpa.manager.BaseManager;
import com.mercedesbenz.om.rpa.manager.ManagerProvider;
import com.mercedesbenz.om.rpa.script.Script;
import com.mercedesbenz.om.rpa.script.ScriptFactory;
import com.mercedesbenz.om.rpa.service.AfabInput;
import com.mercedesbenz.om.rpa.service.OrderTask;
import com.mercedesbenz.om.rpa.service.PostProcessingTask;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatusReplicationComponentsFactory implements OrderReplicationComponentsFactory {

  private final ManagerProvider managerProvider;
  private final OrderService orderService;

  @Override
  public BaseManager createManager(OrderTask orderTask) {
    return managerProvider.getReplicationManagerFor(orderTask);
  }

  @Override
  public Script<AfabDataReplicationDto> createScript() {
    return ScriptFactory.getStatusReplicationScript();
  }

  @Override
  public PostProcessingTask createOrderStatusUpdate() {
    return (Order order, RpaResult result) -> {
      Order replicatedOrder = replicate(order, (AfabDataReplicationDto) result);
      result.update(replicatedOrder);
      orderService.setStatusAndSave(order);
    };
  }

  @Override
  public boolean isFor(OrderTask orderTask) {
    return orderTask.isStatusReplicationTask();
  }

  @Override
  public AfabInput createInput(Order order) {
    String commissionNumber = order.getNumber();
    return AfabInput.builder()
                    .inputData(Map.of("commissionNumber", commissionNumber))
                    .commissionNumber(commissionNumber)
                    .build();
  }

  @SneakyThrows
  private Order replicate(Order order, AfabDataReplicationDto retrievedData) {
    if (nonNull(retrievedData)) {
      Optional.ofNullable(retrievedData.getHinweis())
              .ifPresent(hinweis -> order.setHinweis(OrderMapper.INSTANCE.mapHinweis(hinweis)));
    }
    return order;
  }
}
