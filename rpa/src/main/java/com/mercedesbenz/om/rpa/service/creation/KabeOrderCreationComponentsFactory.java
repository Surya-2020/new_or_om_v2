package com.mercedesbenz.om.rpa.service.creation;

import com.mercedesbenz.om.common.dto.rpa.AfabFleetOrderCreationDto;
import com.mercedesbenz.om.common.dto.rpa.AfabOrderCreation;
import com.mercedesbenz.om.common.dto.rpa.EmptyRpaResult;
import com.mercedesbenz.om.common.dto.rpa.RpaResult;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.util.OmConstants;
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
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class KabeOrderCreationComponentsFactory implements OrderInputComponentsFactory {

  public static final String DELIVERY_AT_PLACE_ICOTERM = "DAP";
  public static final String CARRIAGE_AND_INSURANCE_PAID_TO_ICOTERM = "CIP";
  private static final int INDEX_OF_FOURTH_BAUMASTER_DIGIT = 3;
  private static final String KABE_CONFIG_NAME = "kabe";
  private final ManagerProvider managerProvider;
  private final MasterDataService masterDataService;
  private final OrderService orderService;
  private final AfabInputService afabInputService;

  private static Optional<String> pickIcoterm(AfabOrderCreation rpaOrder, MasterData masterData) {
    Optional<String> maybeIcoterm = Optional.empty();
    if (isRangeVS30(masterData) && isBaumasterFourthDigitSix(rpaOrder)) {
      maybeIcoterm = Optional.of(CARRIAGE_AND_INSURANCE_PAID_TO_ICOTERM);
    }
    if (isRangeVS30(masterData) && isBaumasterFourthDigitZero(rpaOrder)) {
      maybeIcoterm = Optional.of(DELIVERY_AT_PLACE_ICOTERM);
    }
    return maybeIcoterm;
  }

  private static boolean isBaumasterFourthDigitSix(AfabOrderCreation rpaOrder) {
    return rpaOrder.getBaumuster()
                   .charAt(INDEX_OF_FOURTH_BAUMASTER_DIGIT) == '6';
  }

  private static boolean isBaumasterFourthDigitZero(AfabOrderCreation rpaOrder) {
    return rpaOrder.getBaumuster()
                   .charAt(INDEX_OF_FOURTH_BAUMASTER_DIGIT) == '0';
  }

  private static boolean isRangeVS30(MasterData masterData) {
    return OmConstants.VS30.equalsIgnoreCase(masterData.getRange());
  }

  @Override
  public AfabInput createInput(Order order) {
    AfabFleetOrderCreationDto rpaOrder = AfabFleetOrderCreationDto.map(order);
    MasterData masterData = masterDataService.fetchPortfolioByPortfolioIdAndBrandId(
        order.getPortfolioId(), order.getBrand()
                                     .getId());
    HashMap<String, Object> inputData = new HashMap<>(
        rpaOrder.convert(ConverterFactory.getConverter()));
    Optional<String> maybeIcoterm = pickIcoterm(rpaOrder, masterData);
    maybeIcoterm.ifPresent(icoterm -> {
      inputData.put("incoterm", icoterm);
      if ("CIP".equals(icoterm)) {
        inputData.put("firstAdditionalCostKey", "NO2");
        inputData.put("secondAdditionalCostKey", "N03");
      }
    });
    afabInputService.addBrandData(order, inputData);
    return AfabInput.builder()
                    .commissionNumber(rpaOrder.getCommissionNumber())
                    .inputData(inputData)
                    .build();
  }

  @Override
  public BaseManager createManager(OrderTask orderTask) {
    return managerProvider.getCreationManagerFor(orderTask, KABE_CONFIG_NAME);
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
        && KABE_CONFIG_NAME.equalsIgnoreCase(orderTask.getBrandName());
  }
}
