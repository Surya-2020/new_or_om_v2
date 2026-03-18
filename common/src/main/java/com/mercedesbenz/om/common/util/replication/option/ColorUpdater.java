package com.mercedesbenz.om.common.util.replication.option;

import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_CURRENCY;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.exception.DataValidationException;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
class ColorUpdater extends OrderVehicleConfigurationUpdater {

  private static void getColorFromInitConfig(Order order) {
    order.getInitialOptions()
         .stream()
         .filter(ColorUpdater::isColour)
         .findFirst()
         .ifPresentOrElse(
             color -> addColor(order, color),
             () -> {
               throw new DataValidationException("Color is missing");
             });
  }

  private static void addColor(Order order, VehicleConfigurationEquipmentDto color) {
    order.getVehicleConfiguration()
         .getVehicleConfigurationEquipments()
         .add(color);
  }

  private static PriceInformationDto getDefaultPriceInformation() {
    return PriceInformationDto.builder()
                              .netPrice(ZERO)
                              .price(ZERO)
                              .currency(DEFAULT_CURRENCY)
                              .build();
  }

  private static Optional<VehicleConfigurationEquipmentDto> findColorInConfig(Order order) {
    return order.getOptions()
                .stream()
                .filter(ColorUpdater::isColour)
                .findFirst();
  }

  private static boolean isColour(VehicleConfigurationEquipmentDto option) {
    return StringUtils.equals(option.getCodeType(), COLOUR_CODE_TYPE);
  }

  @Override
  Order execute(OptionUpdateTask task) {
    if (task instanceof VandcOrderOptionUpdateTask vandcTask) {
      log.info("Vandc color update: {}", vandcTask.getColor());
      processColorUpdate(vandcTask);  
    }
    
    if(task instanceof CesarOptionUpdaterTask cesarTask  ) {
    	  log.info("Cesar color update: {}", cesarTask.getColorCode());
    	  processColorUpdate(cesarTask);  	
    }
    
    if(task instanceof MocRentalOptionUpdaterTask mocRentalTask) {
  	     log.info("Cesar color update: {}", mocRentalTask.getColorCode());
  	     processColorUpdate(mocRentalTask);
    }
    
    if (task.doesNotHaveAddedColor()) {
      Order order = task.getOrder();
      findColorInConfig(order)
          .ifPresentOrElse(s -> log.info("Color already exists in config"),
              () -> getColorFromInitConfig(order));
    }
    return executeNextFor(task);
  }

	private void processColorUpdate(OptionUpdateTask task) {
		findColorInConfig(task.getOrder()).ifPresentOrElse(
				colorInConfig -> handleExistingColorInConfig(task, colorInConfig),
				() -> handleMissingColorInConfig(task));
	}

private void handleMissingColorInConfig(OptionUpdateTask task) {
    VehicleConfigurationEquipmentDto createdColor =
        getVehicleConfigurationEquipmentFor(task.getColorCode());
    task.addAdded(createdColor);
  }

  private void handleExistingColorInConfig(OptionUpdateTask task,
      VehicleConfigurationEquipmentDto colorInConfig) {
    String color = task.getColorCode();
    String colorInConfigCode = colorInConfig.getCode();
    if (doesColorMatch(color, colorInConfig)) {
      log.info("Matching color(current: {}, received: {}) already exists in the order",
          colorInConfigCode, color);
    } else {
      log.info("Removing invalid color: {} from order to add received color: {}",
          colorInConfigCode, color);
      task.addRemoved(colorInConfig);
      task.addAdded(getVehicleConfigurationEquipmentFor(color));
    }
  }

  private boolean doesColorMatch(String color, VehicleConfigurationEquipmentDto colorInConfig) {
    return StringUtils.equals(color, colorInConfig.getCode());
  }

  private VehicleConfigurationEquipmentDto getVehicleConfigurationEquipmentFor(String color) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .code(color)
                                           .codeType(COLOUR_CODE_TYPE)
                                           .priceInformation(getDefaultPriceInformation())
                                           .build();
  }
}
