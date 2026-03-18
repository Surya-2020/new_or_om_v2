package com.mercedesbenz.om.common.util.replication.option;

import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_CATEGORY_NAME;
import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_WEIGHT;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.ComponentCategoryDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.util.OmConstants;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
@AllArgsConstructor
class VehicleConfigurationEquipmentsPropertiesUpdater extends OrderVehicleConfigurationUpdater {

  private static final String DASH = "-";
  private final VehicleConfigProvider vehicleConfigProvider;

  private static boolean isEqual(String nodeOption, VehicleConfigurationEquipmentDto vc) {
    return getCodeTypeAndCodeSeparatedWithDash(vc).equals(nodeOption);
  }

  private static String getCodeTypeAndCodeSeparatedWithDash(VehicleConfigurationEquipmentDto vc) {
    return vc.getCodeType()
             .concat(DASH)
             .concat(vc.getCode());
  }

  private static List<VehicleConfigurationEquipmentDto> getOptionsForUpdate(Order order) {
    return order
        .getOptions()
        .stream()
        .filter(VehicleConfigurationEquipmentsPropertiesUpdater::isSecondLevelCategoryNameEmpty)
        .toList();
  }

  private static boolean isSecondLevelCategoryNameEmpty(VehicleConfigurationEquipmentDto o) {
    return StringUtils.isEmpty(o.getSecondLevelCategoryName());
  }

  private static boolean isCategoryNameAndComponentTypeEmpty(VehicleConfigurationEquipmentDto o) {
    return StringUtils.isEmpty(o.getSecondLevelCategoryName())
        && StringUtils.isEmpty(o.getComponentType());
  }

  public static void updateOptionsWithVehicleComponents(
      List<VehicleConfigurationEquipmentDto> options,
      VehicleConfigDto configuration) {
    options.forEach(e -> updateOptionWithVehicleComponents(configuration, e));
  }

  private static void updateOptionWithVehicleComponents(VehicleConfigDto configuration,
      VehicleConfigurationEquipmentDto e) {
    configuration
        .getVehicleComponents()
        .stream()
        .filter(o -> StringUtils.equals(e.getCode(), o.getCode()))
        .findFirst()
        .ifPresent(option -> updateOption(e, option));
  }

  private static void updateOption(VehicleConfigurationEquipmentDto e,
      SelectableOptionCodeDto option) {
    e.setPriceInformation(option.getPriceInformation());
    e.setName(option.getName());
    e.setLegacyCodeType(option.getLegacyCodeType());
    e.setBodyMountingWeightType(getWeightType(option));
    e.setBodyMountingWeight(getWeight(option));
    e.setStandard(option.getStandard());
    e.setSelected(option.getSelected());
    e.setFixed(option.getFixed());
    e.setHidden(option.getHidden());
    e.setPseudoCode(option.getPseudoCode());
    e.setRebatable(option.getRebatable());
  }

  private static Double getWeight(SelectableOptionCodeDto option) {
    return Optional.ofNullable(option.getWeight())
                   .map(WeightDto::getAmount)
                   .orElse(OmConstants.ZERO);
  }

  private static String getWeightType(SelectableOptionCodeDto option) {
    return Optional.ofNullable(option.getWeight())
                   .map(WeightDto::getUnit)
                   .orElse(DEFAULT_WEIGHT);
  }

  void updateCategoriesFor(Order order) {
    setCategories(order);
    setDefaultCategory(order);
  }

  public void setDefaultCategory(Order order) {
    order.
        getOptions()
        .stream()
        .filter(
            VehicleConfigurationEquipmentsPropertiesUpdater::isCategoryNameAndComponentTypeEmpty)
        .forEach(o -> {
          o.setSecondLevelCategoryName(DEFAULT_CATEGORY_NAME);
          o.setComponentType(DEFAULT_CATEGORY_NAME);
        });
  }


  private void setCategories(Order order) {

    try {
      VehicleConfigDto configuration = vehicleConfigProvider.getConfiguration(order);
      List<VehicleConfigurationEquipmentDto> options = getOptionsForUpdate(order);
      updateOptionsWithVehicleComponents(options, configuration);
      updateOptionsWithSecondLevelComponents(options, configuration);
    } catch (Exception e) {
      log.error("Failed to get ccs configuration. Error: {}", e.getMessage(), e);
    }
  }

  public void updateOptionsWithSecondLevelComponents(List<VehicleConfigurationEquipmentDto> options,
      VehicleConfigDto configuration) {
    configuration.getComponentCategories()
                 .forEach(parentNode -> updateOptionsWithSecondLevelComponent(options, parentNode));
  }

  private void updateOptionsWithSecondLevelComponent(List<VehicleConfigurationEquipmentDto> options,
      ComponentCategoryDto parentNode) {
    parentNode
        .getSubcategories()
        .forEach(secondLevelNode -> findContainedOptionsAndSetSecondLevelAttr(options,
            parentNode.getCategoryName(), secondLevelNode));
  }

  private void findContainedOptionsAndSetSecondLevelAttr(
      List<VehicleConfigurationEquipmentDto> options,
      String componentType,
      ComponentCategoryDto secondComponent) {
    var categoryName = secondComponent.getCategoryName();
    var categorySortId = secondComponent.getCategorySortId();
    var allOptions = secondComponent.getAllOptions();
    allOptions.forEach(nodeOption -> options
        .stream()
        .filter(vc -> isEqual(nodeOption, vc))
        .findFirst()
        .ifPresent(vc -> {
          vc.setComponentType(componentType);
          vc.setSecondLevelCategoryName(categoryName);
          vc.setSecondLevelCategorySortId(categorySortId);
        }));
  }

  @Override
  Order execute(OptionUpdateTask task) {
    Order order = task.getOrder();
    updateCategoriesFor(order);
	if (OmConstants.TRUE.equals(task.getNewlyAddedCodesForFirstTime())
			&& !getAddedCodes(order.getAddedOptions()).isEmpty()) {
		log.info("The order with CommissionNumber {} is eligible for AOC trigger due to addedOptions", order.getNumber());
		order.setIsAOCTriggerEligible(true);
	}
    return order;
  }

private List<String> getAddedCodes(List<VehicleConfigurationEquipmentDto> addedOptions) {
	  return addedOptions.stream().filter(f->Boolean.FALSE.equals(f.getHidden())).map(VehicleConfigurationEquipmentDto::getCode).collect(Collectors.toList());

}
}
