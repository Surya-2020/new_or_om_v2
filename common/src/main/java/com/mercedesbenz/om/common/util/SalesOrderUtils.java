package com.mercedesbenz.om.common.util;

import static com.mercedesbenz.om.common.entity.enumerated.StatusState.CONFIG_CHANGED;
import static com.mercedesbenz.om.common.entity.enumerated.StatusState.NEW_DEAL_REQUIRED;
import static com.mercedesbenz.om.common.export.util.ExportHeaderUtils.SalesOrder.CSV_HQ_EXTERNAL_HEADERS;
import static com.mercedesbenz.om.common.export.util.ExportHeaderUtils.SalesOrder.CSV_HQ_INTERNAL_HEADERS;
import static com.mercedesbenz.om.common.export.util.ExportHeaderUtils.SalesOrder.CSV_UK_EXTERNAL_HEADERS;
import static com.mercedesbenz.om.common.export.util.ExportHeaderUtils.SalesOrder.CSV_UK_INTERNAL_HEADERS;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.COMMA;
import static com.mercedesbenz.om.common.util.OmConstants.COMMA_SPACE;
import static com.mercedesbenz.om.common.util.OmConstants.DASH;
import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;
import static com.mercedesbenz.om.common.util.OmConstants.DEALER_FITTED_OPTIONS;
import static com.mercedesbenz.om.common.util.OmConstants.MINUS;
import static com.mercedesbenz.om.common.util.OmConstants.PLUS;
import static com.mercedesbenz.om.common.util.OmConstants.POINT;
import static com.mercedesbenz.om.common.util.OmConstants.PRICE_CHANGED_ERROR;
import static com.mercedesbenz.om.common.util.OmConstants.PRICE_PATTERN;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static com.mercedesbenz.om.common.util.OmConstants.RUCKRUSTUNG_LEGACY_CODE_TYPE;
import static java.util.Objects.nonNull;
import static java.util.Optional.of;
import static java.util.Optional.ofNullable;
import static java.util.function.Predicate.not;
import static org.apache.commons.lang3.StringUtils.SPACE;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

public class SalesOrderUtils {

  private SalesOrderUtils() {
  }

  public static String concatConfiguredCodes(List<VehicleConfigurationEquipmentDto> addedOptions,
      List<VehicleConfigurationEquipmentDto> removedOptions) {
    var addedCodes = concatCodes(addedOptions, PLUS);
    var removedCodes = concatCodes(removedOptions, MINUS);
    if (StringUtils.isEmpty(addedCodes)) {
      return removedCodes;
    }
    if (StringUtils.isEmpty(removedCodes)) {
      return addedCodes;
    }
    return addedCodes + COMMA_SPACE + removedCodes;
  }

  public static String concatCodes(List<VehicleConfigurationEquipmentDto> addedOptions,
      String action) {
    return Optional.ofNullable(addedOptions)
                   .map(options -> options.stream()
                                          .map(option -> action.concat(option.getCode()))
                                          .collect(Collectors.joining(COMMA_SPACE)))
                   .orElse(StringUtils.EMPTY);
  }

  public static boolean hasConfigChanged(OrderStatus status,
      List<VehicleConfigurationEquipmentDto> addedOptions,
      List<VehicleConfigurationEquipmentDto> removedOptions) {
    StatusState statusState = status.getState();
    return (isNewDealRequired(statusState) || CONFIG_CHANGED.equals(statusState)) &&
        (CollectionUtils.isNotEmpty(addedOptions) || CollectionUtils.isNotEmpty(removedOptions));
  }

  public static boolean hasPriceChanged(Order source, OrderStatus status) {
    return isNewDealRequired(status.getState())
        && StringUtils.contains(source.getErrorReason(), PRICE_CHANGED_ERROR);
  }


  private static boolean isNewDealRequired(StatusState statusState) {
    return NEW_DEAL_REQUIRED.equals(statusState);
  }

  public static List<String> getCsvHeaders(boolean isExternal, boolean isOrgUK) {
    return isExternal
        ? isOrgUK ? CSV_UK_EXTERNAL_HEADERS : CSV_HQ_EXTERNAL_HEADERS
        : isOrgUK ? CSV_UK_INTERNAL_HEADERS : CSV_HQ_INTERNAL_HEADERS;
  }

  public static String datesToPeriod(LocalDate dateFrom, LocalDate dateTo) {
    if (Objects.nonNull(dateFrom) && Objects.nonNull(dateTo)) {
      return DD_MM_YYYY_DTF.format(dateFrom) + SPACE + "-" + SPACE + DD_MM_YYYY_DTF.format(dateTo);
    }
    return BLANK;
  }

  public static String getFormattedPrice(Double price) {
    return String.format(PRICE_PATTERN, price)
                 .replace(POINT, DASH)
                 .replace(COMMA, POINT)
                 .replace(DASH, COMMA);
  }

  public static double calculateBaseVehiclePriceDiscount(List<VehicleConfigurationEquipmentDto> options,
			double baseVehiclePrice, Double discountBaseVehicle) {
		var result =  baseVehiclePrice - options.stream()
										  .filter(code -> nonNull(code.getSelected()))
										  .filter(VehicleConfigurationEquipmentDto::getSelected)
										  .filter(option -> option.getLegacyCodeType() == null || option.getLegacyCodeType().isBlank())
										  .mapToDouble(e -> e.getPriceInformation().getNetPrice())
										  .filter(price -> price < 0)
										  .map(Math::abs)
										  .sum();
			return result * (1 - discountBaseVehicle / 100);
	}


  public static double calculateTotalOptionPriceDiscount(List<VehicleConfigurationEquipmentDto> options,
			Double discountEquipment) {

		var sumOfDiscountableCodes = options.stream().filter(code -> nonNull(code.getSelected()))
													 .filter(VehicleConfigurationEquipmentDto::getSelected)
													 .filter(code -> nonNull(code.getRebatable()))
													.filter(VehicleConfigurationEquipmentDto::getRebatable)
													.filter(e -> !DEALER_FITTED_OPTIONS.equals(e.getComponentType()))
													.map(VehicleConfigurationEquipmentDto::getPriceInformation)
													.filter(Objects::nonNull)
													.filter(pi -> nonNull(pi.getNetPrice()))
													.mapToDouble(PriceInformationDto::getNetPrice)
													.filter(price -> price > 0)
													.sum();

		var sumOfNonDiscountableCodes = options.stream().filter(code -> nonNull(code.getSelected()))
														.filter(VehicleConfigurationEquipmentDto::getSelected)
														.filter(code -> nonNull(code.getRebatable()))
														.filter(not(VehicleConfigurationEquipmentDto::getRebatable))
														.filter(e -> !DEALER_FITTED_OPTIONS.equals(e.getComponentType()))
														.filter(e -> !((e.getLegacyCodeType() == null
																	|| e.getLegacyCodeType().isBlank()) && e.getPriceInformation().getNetPrice() < 0))
														.map(VehicleConfigurationEquipmentDto::getPriceInformation)
														.filter(Objects::nonNull)
														.filter(pi -> nonNull(pi.getNetPrice()))
														.mapToDouble(PriceInformationDto::getNetPrice)
														.sum();
		return (sumOfDiscountableCodes) * (1 - discountEquipment / 100) + (sumOfNonDiscountableCodes);

	}

  public static Double calculateTotalExtraCosts(List<VehicleConfigurationEquipmentDto> options) {
    var dealerFittedOptions = options
        .stream()
        .filter(e -> nonNull(e.getSelected()) && e.getSelected())
        .filter(e -> DEALER_FITTED_OPTIONS.equals(e.getComponentType()))
        .toList();

    return of(dealerFittedOptions.stream()
                                 .map(VehicleConfigurationEquipmentDto::getPriceInformation)
                                 .filter(Objects::nonNull)
                                 .filter(pi -> nonNull(pi.getNetPrice()))
                                 .mapToDouble(PriceInformationDto::getNetPrice)
                                 .sum())
        .filter(price -> price > 0)
        .orElse(ZERO);
  }

  public static double calculateTotalVehiclePriceDiscInclExtras(BigDecimal netVehiclePrice,
      Double totalExtraCosts) {
    return ofNullable(netVehiclePrice)
        .filter(nvp -> nonNull(totalExtraCosts))
        .map(BigDecimal::doubleValue)
        .map(price -> price + totalExtraCosts)
        .filter(price -> price > 0)
        .orElse(ZERO);
  }
  
	public static Double getExtraPrice(Double transportationCost, Double additionalCost) {
		if(nonNull(transportationCost) && nonNull(additionalCost)) {
			return transportationCost+additionalCost;
		}else if(nonNull(transportationCost)) {
			return transportationCost;
		}else if(nonNull(additionalCost)) {
			return additionalCost;
		}
		return null;
	}

  
  public static Double calculateTotalVehiclePriceDiscount(Double baseVehiclePriceDiscount, Double totalOptionPriceDiscount) {
		return baseVehiclePriceDiscount + totalOptionPriceDiscount;
	}
  
  public static Double calculateInclRetrofitting(List<VehicleConfigurationEquipmentDto> options) {
	 return  options.stream()
				.filter(code -> nonNull(code.getSelected()))
				.filter(VehicleConfigurationEquipmentDto::getSelected)
				.filter(code -> nonNull(code.getLegacyCodeType()))
				.filter(e -> RUCKRUSTUNG_LEGACY_CODE_TYPE.equals(e.getLegacyCodeType()))
				.map(VehicleConfigurationEquipmentDto::getPriceInformation)
				.filter(Objects::nonNull)
				.filter(pi -> nonNull(pi.getNetPrice()))
				.mapToDouble(PriceInformationDto::getNetPrice)
				.sum();
	}

	public static LocalDate getTypeChangeFreezingDate(OrderAmendmentSettings orderAmendmentSettings, LocalDate changeabilityDate) {
		if(Objects.nonNull(orderAmendmentSettings) && Objects.nonNull(orderAmendmentSettings.getTypeFreezePoint()) && Objects.nonNull(changeabilityDate))
			return changeabilityDate.plusDays(orderAmendmentSettings.getTypeFreezePoint());
		return null;
	}

	public static LocalDate getConfigChangeFreezingDate(OrderAmendmentSettings orderAmendmentSettings, LocalDate changeabilityDate) {
		if(Objects.nonNull(orderAmendmentSettings) && Objects.nonNull(orderAmendmentSettings.getConfigurationFreezePoint()) && Objects.nonNull(changeabilityDate))
			return changeabilityDate.plusDays(orderAmendmentSettings.getConfigurationFreezePoint());
		return null;
	}

	public static LocalDate getCustomerChangeFreezingDate(OrderAmendmentSettings orderAmendmentSettings, LocalDate changeabilityDate) {
		if(Objects.nonNull(orderAmendmentSettings) && Objects.nonNull(orderAmendmentSettings.getCustomerInfoFreezePoint()) && Objects.nonNull(changeabilityDate))
			return changeabilityDate.plusDays(orderAmendmentSettings.getCustomerInfoFreezePoint());
		return null;
	}

	public static List<Integer> getActiveFreezePoints(OrderAmendmentSettings orderAmendmentSettings){
	  List<Integer> freezePoints = new ArrayList<>();
	  if(Objects.isNull(orderAmendmentSettings))
		  return freezePoints;
	  if(getCustomerInfoFlag(orderAmendmentSettings))
		  freezePoints.add(Math.abs(orderAmendmentSettings.getCustomerInfoFreezePoint()));
	  if(getConfigChangeFlag(orderAmendmentSettings))
		  freezePoints.add(Math.abs(orderAmendmentSettings.getConfigurationFreezePoint()));
	  if(getTypeChangeFlag(orderAmendmentSettings))
		  freezePoints.add(Math.abs(orderAmendmentSettings.getTypeFreezePoint()));
	  return freezePoints;
	}

	public static Boolean getCustomerInfoFlag(OrderAmendmentSettings orderAmendmentSettings) {
		return nonNull(orderAmendmentSettings)
				&& Boolean.TRUE.equals(orderAmendmentSettings.getExternalOrderIdChange());
	}


	public static Boolean getConfigChangeFlag(OrderAmendmentSettings orderAmendmentSettings) {
		return nonNull(orderAmendmentSettings) && (Boolean.TRUE.equals(orderAmendmentSettings.getDeltaWeightChange())
				|| Boolean.TRUE.equals(orderAmendmentSettings.getColorCodeChange())
				|| Boolean.TRUE.equals(orderAmendmentSettings.getOptionsCodeChange()));

	}

	public static Boolean getTargetCountryChangeFlag(OrderAmendmentSettings orderAmendmentSettings) {
		return nonNull(orderAmendmentSettings) && (Boolean.TRUE.equals(orderAmendmentSettings.getOptionsCodeChange()));
	}

	public static Boolean getTypeChangeFlag(OrderAmendmentSettings orderAmendmentSettings) {
		return nonNull(orderAmendmentSettings) && (Boolean.TRUE.equals(orderAmendmentSettings.getNstChange())
				|| Boolean.TRUE.equals(orderAmendmentSettings.getSteeringChange())
				|| Boolean.TRUE.equals(orderAmendmentSettings.getWheelbaseChange())
				|| Boolean.TRUE.equals(orderAmendmentSettings.getGrossVehicleWeightChange()));
	}

	public static Boolean isAmendmentEnabled(OrderAmendmentSettings orderAmendmentSettings){
	  return getTypeChangeFlag(orderAmendmentSettings) ||
			  getConfigChangeFlag(orderAmendmentSettings) ||
			  getCustomerInfoFlag(orderAmendmentSettings);
	}

	public static Boolean isWithinFreezingDate(LocalDate changeabilityDate, Integer freezePoint) {
	  if(Objects.nonNull(changeabilityDate))
		  return !changeabilityDate.isBefore(LocalDate.now().plusDays(Math.abs(freezePoint)));
	  return false;
	}

	public static Boolean isTypeChangeApplicable(Order order, OrderAmendmentSettings orderAmendmentSettings) {
	  LocalDate typeChangeFreezingDate = getTypeChangeFreezingDate(orderAmendmentSettings, order.getChangeabilityDate());
	  if(Objects.nonNull(typeChangeFreezingDate))
	  	return getTypeChangeFlag(orderAmendmentSettings) && !LocalDate.now().isAfter(typeChangeFreezingDate) && isValidStatusForAmendment(order);
	  return false;
	}

	public static Boolean isConfigChangeApplicable(Order order, OrderAmendmentSettings orderAmendmentSettings) {
	  LocalDate configChangeFreezingDate = getConfigChangeFreezingDate(orderAmendmentSettings, order.getChangeabilityDate());
		if(Objects.nonNull(configChangeFreezingDate))
			return getConfigChangeFlag(orderAmendmentSettings) && !LocalDate.now().isAfter(configChangeFreezingDate) && isValidStatusForAmendment(order);
		return false;
	}

	public static Boolean isTargetCountryChangeApplicable(Order order, OrderAmendmentSettings orderAmendmentSettings) {
		LocalDate targetCountryChangeFreezingDate = getConfigChangeFreezingDate(orderAmendmentSettings, order.getChangeabilityDate());
		if(Objects.nonNull(targetCountryChangeFreezingDate))
			return getTargetCountryChangeFlag(orderAmendmentSettings) && !LocalDate.now().isAfter(targetCountryChangeFreezingDate) && isValidStatusForAmendment(order);
		return false;
	}

	public static Boolean isCustomerInfoChangeApplicable(Order order, OrderAmendmentSettings orderAmendmentSettings) {
		LocalDate customerInfoFreezingDate = getCustomerChangeFreezingDate(orderAmendmentSettings, order.getChangeabilityDate());
		if(Objects.nonNull(customerInfoFreezingDate))
			return getCustomerInfoFlag(orderAmendmentSettings) && !LocalDate.now().isAfter(customerInfoFreezingDate) && isValidStatusForAmendment(order);
		return false;
	}

	public static Boolean canRestoreOrder(Order source) {
	  return Objects.nonNull(source.getStatus()) && StatusState.AMENDMENT_DECLINED.equals(source.getStatus().getState());
	}

	public static Boolean isValidStatusForAmendment(Order source) {
		return Objects.nonNull(source.getStatus()) &&
				(StatusState.FACTORY_ORDER_CONFIRMED.equals(source.getStatus().getState()) ||
						StatusState.AMENDMENT_CONFIRMED.equals(source.getStatus().getState()));
	}


	public static Double calculateTotalVehiclePriceDiscInclAdditionalCost(Double additionalCost, BigDecimal totalVehiclePriceDisc) {
		if (nonNull(additionalCost) && additionalCost>0) {
			return Optional.ofNullable(totalVehiclePriceDisc).orElse(BigDecimal.ZERO).doubleValue() + additionalCost;
		}
		return null;
	}

	public static Double calculateTotalVehiclePriceDiscInclTransportationCost(Double transportationCost,double totalVehiclePriceDisc) {
		if (nonNull(transportationCost) ) {
			return totalVehiclePriceDisc + transportationCost;
		}
		return null;
	}



}
