package com.mercedesbenz.om.rpa.service.creation;

import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;
import static com.mercedesbenz.om.common.util.OmConstants.LEGACY_CODE_TYPE_NINE;
import static com.mercedesbenz.om.rpa.property.ConfigConstants.RENTAL_CREATION_CONFIG_NAME;
import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.rpa.AfabOrderCreationDto;
import com.mercedesbenz.om.common.dto.rpa.EmptyRpaResult;
import com.mercedesbenz.om.common.dto.rpa.RpaResult;
import com.mercedesbenz.om.common.entity.FrameContract;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.FrameContractService;
import com.mercedesbenz.om.common.service.MasterDataService;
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
import java.time.LocalDate;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RentalOrderCreationComponentsFactory implements OrderInputComponentsFactory {

  private static final List<String> RENTAL_BRANDS = List.of("sixt", "mbam");
  private final ManagerProvider managerProvider;
  private final OrderService orderService;
  private final FrameContractService frameContractService;
  private final AfabInputService afabInputService;
  private final MasterDataService masterDataService;

  @Value("${order-creation-rentals.shift-four-weeks}")
  private List<Integer> applicableMonths;

  private static String getFormattedValidFromFor(List<FrameContract> frameContractList) {
    return DD_MM_YYYY_DTF.format(getValidFromDateFromFrameContract(frameContractList));
  }

  private static LocalDate getValidFromDateFromFrameContract(List<FrameContract> frameContractList){
      FrameContract frameContract = getOneAndOnlyFrameContractFrom(frameContractList);
      return Objects.nonNull(frameContract.getContractSignedOn()) ?
              frameContract.getContractSignedOn() : frameContract.getValidFrom();
  }

  private static FrameContract getOneAndOnlyFrameContractFrom(List<FrameContract> frameContract) {
    return frameContract.get(0);
  }

  @Override
  public AfabInput createInput(Order order) {
    int year = order.getRequestedDeliveryDateFrom()
                    .getYear();
    Long brandId = order.getBrand()
                        .getId();
    var frameContracts = frameContractService.findAllByYearAndBrandId(year, brandId);
    var portfolio = masterDataService.findPortfolioByPortfolioId(order.getPortfolioId());
    AfabOrderCreationDto rpaOrder = mapToOrderCreationInput(order, portfolio, frameContracts);
    Map<String, Object> inputData = new HashMap<>(
        rpaOrder.convert(ConverterFactory.getConverter()));
    afabInputService.addBrandData(order, inputData);
    return AfabInput.builder()
                    .commissionNumber(rpaOrder.getCommissionNumber())
                    .inputData(inputData)
                    .legacyCodeTypeNine(hasLegacyCodeTypeNine(order.getOptions()))
                    .build();

  }

  private static Boolean hasLegacyCodeTypeNine(List<VehicleConfigurationEquipmentDto> options) {
    return emptyIfNull(options)
        .stream()
        .anyMatch(RentalOrderCreationComponentsFactory::isLegacyCodeTypeNine);
  }

  private static boolean isLegacyCodeTypeNine(VehicleConfigurationEquipmentDto o) {
    return StringUtils.equals(LEGACY_CODE_TYPE_NINE, o.getLegacyCodeType());
  }

  @Override
  public BaseManager createManager(OrderTask orderTask) {
    return managerProvider.getCreationManagerFor(orderTask, RENTAL_CREATION_CONFIG_NAME);
  }

  @Override
  public Script<EmptyRpaResult> createScript() {
    return ScriptFactory.getRentalCreationScript();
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
        && RENTAL_BRANDS
        .stream()
        .anyMatch(brandName -> brandName.equalsIgnoreCase(orderTask.getBrandName()));
  }

  private AfabOrderCreationDto mapToOrderCreationInput(Order order, MasterData portfolio,
      List<FrameContract> frameContracts) {
    return AfabOrderCreationDto.mapRentalFromOrder(order, portfolio)
                               .setConstantValues()
                               .validate(order.getOptions(), frameContracts)
                               .setValidFrom(getFormattedValidFromFor(frameContracts));
  }

}
