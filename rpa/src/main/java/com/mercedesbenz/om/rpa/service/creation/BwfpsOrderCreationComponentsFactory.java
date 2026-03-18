package com.mercedesbenz.om.rpa.service.creation;

import com.mercedesbenz.om.common.dto.rpa.EmptyRpaResult;
import com.mercedesbenz.om.common.dto.rpa.RpaResult;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.rpa.manager.BaseManager;
import com.mercedesbenz.om.rpa.manager.ManagerProvider;
import com.mercedesbenz.om.rpa.script.Script;
import com.mercedesbenz.om.rpa.script.ScriptFactory;
import com.mercedesbenz.om.rpa.service.AfabInput;
import com.mercedesbenz.om.rpa.service.OrderInputComponentsFactory;
import com.mercedesbenz.om.rpa.service.OrderTask;
import com.mercedesbenz.om.rpa.service.PostProcessingTask;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BwfpsOrderCreationComponentsFactory implements OrderInputComponentsFactory {

  private static final String BWFPS_CONFIG_NAME = "bwfps";

  private final ManagerProvider managerProvider;
  private final OrderService orderService;
  private final BwfpsInputCreator inputCreator;

  @Override
  public AfabInput createInput(Order order) {
    return inputCreator.createInput(order);
  }

  @Override
  public BaseManager createManager(OrderTask orderTask) {
    return managerProvider.getCreationManagerFor(orderTask, BWFPS_CONFIG_NAME);
  }

  @Override
  public Script<EmptyRpaResult> createScript() {
    return ScriptFactory.getBwfpsCreationScript();
  }

  @Override
  public PostProcessingTask createOrderStatusUpdate() {
    return (Order order, RpaResult result) -> {
      result.update(order);
      orderService.setStatusAndSave(order);
    };
  }

  @Override
  public boolean isFor(OrderTask orderTask) {
    return orderTask.isCreationsTask()
        && BWFPS_CONFIG_NAME.equalsIgnoreCase(orderTask.getBrandName());
  }

}
