package com.mercedesbenz.om.rpa.service.amendment;

import com.mercedesbenz.om.common.dto.rpa.AfabOrderAmendmentDto;
import com.mercedesbenz.om.common.dto.rpa.EmptyRpaResult;
import com.mercedesbenz.om.common.dto.rpa.RpaResult;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.mapper.OrderMapper;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.rpa.factory.ConverterFactory;
import com.mercedesbenz.om.rpa.manager.BaseManager;
import com.mercedesbenz.om.rpa.manager.ManagerProvider;
import com.mercedesbenz.om.rpa.script.Script;
import com.mercedesbenz.om.rpa.script.ScriptFactory;
import com.mercedesbenz.om.rpa.service.AfabInput;
import com.mercedesbenz.om.rpa.service.AfabInputService;
import com.mercedesbenz.om.rpa.service.OrderInputComponentsFactory;
import com.mercedesbenz.om.rpa.service.OrderTask;
import com.mercedesbenz.om.rpa.service.PostProcessingTask;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class StandardOrderAmendmentComponentsFactory implements OrderInputComponentsFactory {

  private final ManagerProvider managerProvider;
  private final OrderService orderService;
  private final AfabInputService afabInputService;

  @Override
  public AfabInput createInput(Order order) {
    AfabOrderAmendmentDto rpaOrder = OrderMapper.INSTANCE.toAfabOrderAmendment(order);
    rpaOrder.validate(order.getOptions());
    Map<String, Object> inputData = new HashMap<>(
        rpaOrder.convert(ConverterFactory.getConverter()));
    afabInputService.addBrandData(order, inputData);
    return AfabInput.builder()
                    .commissionNumber(rpaOrder.getCommissionNumber())
                    .inputData(inputData)
                    .build();
  }

  @Override
  public BaseManager createManager(OrderTask orderTask) {
    return managerProvider.getAmendmentManagerFor(orderTask);
  }

  @Override
  public Script<EmptyRpaResult> createScript() {
    return ScriptFactory.getStandardAmendmentScript();
  }

  @Override
  public PostProcessingTask createOrderStatusUpdate() {
    return (Order order, RpaResult result) -> {
      result.update(order);
      orderService.setStatusAndSave(order);
    };
  }

  @Override
  public boolean isFor(OrderTask task) {
    return task.isStandardAmendment();
  }
}
