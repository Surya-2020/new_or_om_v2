package com.mercedesbenz.om.rpa.service.creation;

import com.mercedesbenz.om.common.dto.rpa.AfabFleetOrderCreationDto;
import com.mercedesbenz.om.common.dto.rpa.AfabOrderCreation;
import com.mercedesbenz.om.common.dto.rpa.EmptyRpaResult;
import com.mercedesbenz.om.common.dto.rpa.RpaResult;
import com.mercedesbenz.om.common.entity.Order;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TremoniaOrderCreationComponentsFactory implements OrderInputComponentsFactory {

  private static final String TREMONIA_CONFIG_NAME = "tremonia";
  private final ManagerProvider managerProvider;
  private final OrderService orderService;
  private final AfabInputService afabInputService;

  @Override
  public AfabInput createInput(Order order) {
    AfabFleetOrderCreationDto orderCreation = AfabFleetOrderCreationDto.map(order);
    HashMap<String, Object> inputData = new HashMap<>(
        orderCreation.convert(ConverterFactory.getConverter()));
    inputData.put("incoterm", "CIP");
    inputData.put("firstAdditionalCostKey", "N33");
    inputData.put("secondAdditionalCostKey", pickSecondAdditionalCostKey(orderCreation));
    afabInputService.addBrandData(order, inputData);
    return AfabInput.builder()
                    .commissionNumber(orderCreation.getCommissionNumber())
                    .inputData(inputData)
                    .build();
  }

  @Override
  public BaseManager createManager(OrderTask orderTask) {
    return managerProvider.getCreationManagerFor(orderTask, TREMONIA_CONFIG_NAME);
  }

  @Override
  public Script<EmptyRpaResult> createScript() {
    return ScriptFactory.getFleetCreationScript();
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
        && TREMONIA_CONFIG_NAME.equalsIgnoreCase(orderTask.getBrandName());
  }

  // TODO give menagful names to 1,2,6,7 when defined with buisness what do they mean
  private static String pickSecondAdditionalCostKey(AfabOrderCreation order) {
    return switch (order.getBaumuster()
                        .charAt(3)) {
      case '1', '2' -> "P44"; //closed baumuster
      case '6', '7' -> "K44"; // open baumuster
      default -> Strings.EMPTY;
    };
  }
  // n33 transportation insurance code
  // p44 clsed transporation insuracne cost
  // k44
}
