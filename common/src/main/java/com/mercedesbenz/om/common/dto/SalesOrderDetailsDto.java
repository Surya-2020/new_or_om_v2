package com.mercedesbenz.om.common.dto;


import static com.mercedesbenz.om.common.entity.enumerated.StatusState.TRANSMISSION_FAILED;
import static com.mercedesbenz.om.common.entity.enumerated.StatusState.VERSION_MISMATCH;
import static com.mercedesbenz.om.common.order.option.OptionPicker.filterVisibleCodes;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.DATE_FORMATTER;
import static com.mercedesbenz.om.common.util.OmConstants.DATE_TIME_FORMATTER;
import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_CATEGORY_NAME;
import static com.mercedesbenz.om.common.util.OmConstants.DUPLIKATS_CODE_GRUPPE_LEVEL1;
import static com.mercedesbenz.om.common.util.OmConstants.KG;
import static com.mercedesbenz.om.common.util.OmConstants.LEGACY_CODE_TYPE_NINE;
import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_CURRENCY;
import static com.mercedesbenz.om.common.util.OmConstants.MONTH_FORMATTER;
import static com.mercedesbenz.om.common.util.OmConstants.OPTION_CODE_TO_IGNORE;
import static com.mercedesbenz.om.common.util.OmConstants.PERCENT;
import static com.mercedesbenz.om.common.util.OmConstants.RETURN_COSTS_OPTION_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.RUCKRUSTUNG_LEGACY_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static com.mercedesbenz.om.common.util.OmConstants.PRICE_CHANGED_ERROR;
import static com.mercedesbenz.om.common.util.OmConstants.AMENDMENT_REQUEST_SENT;
import static com.mercedesbenz.om.common.util.OmConstants.EXTRA_COSTS;
import static com.mercedesbenz.om.common.util.OmConstants.TRANSPORTATION_COSTS;
import static com.mercedesbenz.om.common.util.PriceUtils.formatToGermanWithThousandsSeparator;
import static com.mercedesbenz.om.common.util.PriceUtils.formatToUKWithThousandsSeparator;
import static com.mercedesbenz.om.common.util.PriceUtils.roundToUK;
import static com.mercedesbenz.om.common.util.SalesOrderUtils.concatConfiguredCodes;
import static com.mercedesbenz.om.common.util.SalesOrderUtils.hasConfigChanged;
import static java.util.Comparator.comparing;
import static java.util.Locale.GERMANY;
import static java.util.Locale.UK;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.Optional.of;
import static java.util.Optional.ofNullable;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;
import static org.apache.commons.lang3.StringUtils.EMPTY;
import static org.apache.commons.lang3.StringUtils.SPACE;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.entity.AbhScope;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.Color;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.util.PriceUtils;
import com.mercedesbenz.om.common.util.SalesOrderUtils;
import com.mercedesbenz.om.common.util.ValidationUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Currency;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class SalesOrderDetailsDto {

  private String orderDate;
  private String commissionNumber;
  private String externalOrderId;
  private String baumuster;
  private String nstOr;
  private String customerModelName;
  private String salesReferenceName;
  private String lastModifiedDate;
  private String requestedDeliveryFrom;
  private String requestedDeliveryTo;
  private String customerComment;
  private String internalComment;
  private String errorMessage;
  private Color statusColor;
  private Long afabProcessCount;
  private String statusDescription;
  private Details details;
  private BasicVehicleConfiguration configuration;
  private Prices prices;
  private FactoryData factoryData;
  private Boolean isLeasing;
  private String internalCommentLastModifiedDate;
  private String numberLastModifiedDate;
  private Boolean visible;
  private String templateName;
  private Long portfolioId;
  private String dealNumber;
  private String ibisNumber;
  private Boolean pkw;
  private Boolean abhRelevant;
  private List<AbhScopeDto> abhDetails;
  private Boolean isCommissionNumberEditable;

  public static SalesOrderDetailsDto fromOrder(Order source, boolean isExternalApp) {
    var brand = source.getBrand();
    var isUK = brand.isUK();
    var isDE=brand.isOrganizationLevelDE();
    var isSpain=brand.isOrganizationLevelEs();

    var df = DATE_FORMATTER;
    var moyf = MONTH_FORMATTER;
    var dtf = DATE_TIME_FORMATTER;
    var status = source.getStatus();
   
	var description = isExternalApp ?
			(StatusState.WORKBOX.equals(status.getState()) && nonNull(source.getAmendmentTimestamp())
					? AMENDMENT_REQUEST_SENT: status.getExternalDescription()) : status.getDescription();
    if (hasConfigChanged(status, source.getAddedOptions(), source.getRemovedOptions())) {
      description =
          String.format(
              "%s: %s",
              status.getDescription(),
              concatConfiguredCodes(filterVisibleCodes(source.getAddedOptions()),filterVisibleCodes(source.getRemovedOptions())));
    }

    var colorOption =
        ofNullable(source.getVehicleConfiguration())
            .flatMap(o -> o.getVehicleConfigurationEquipments()
                           .stream()
                           .filter(
                               e -> COLOUR_CODE_TYPE.equals(e.getCodeType()))
                           .findFirst());

    var isBwfpsOrder = brand
        .isBwfps();

    var requestOptions = source.getVehicleConfiguration()
                               .getVehicleConfigurationEquipments();

    var currency = of(requestOptions)
        .stream()
        .flatMap(Collection::stream)
        .map(VehicleConfigurationEquipmentDto::getPriceInformation)
        .filter(Objects::nonNull)
        .map(PriceInformationDto::getCurrency)
        .filter(StringUtils::isNotEmpty)
        .findFirst()
        .orElse(Currency.getInstance(isUK ? UK : GERMANY)
                        .toString());

    var baseVechiclePriceDiscount = SalesOrderUtils.calculateBaseVehiclePriceDiscount(
        source.getVehicleConfiguration()
              .getVehicleConfigurationEquipments(),
        source.getBaseVehiclePrice()
              .doubleValue(),
        Optional.ofNullable(source.getDiscountBaseVehicle()).orElse(ZERO));

    var totalExtrasPrice = isSpain? SalesOrderUtils.getExtraPrice(source.getTransportationCost(), source.getAdditionalCost()) : SalesOrderUtils.calculateTotalExtraCosts(source.getVehicleConfiguration()
                                                                          .getVehicleConfigurationEquipments());

    var totalVehiclePriceDiscInclExtras = SalesOrderUtils.calculateTotalVehiclePriceDiscInclExtras(
        source.getNetVehiclePrice(), totalExtrasPrice);
  
    var totalOptionsPriceDiscount = SalesOrderUtils.calculateTotalOptionPriceDiscount(source.getVehicleConfiguration().getVehicleConfigurationEquipments(),
    	Optional.ofNullable(source.getDiscountEquipment()).orElse(ZERO));

    var inclRetrofitting = SalesOrderUtils.calculateInclRetrofitting(source.getVehicleConfiguration().getVehicleConfigurationEquipments());

	var totalVehiclePriceDiscInclAddCost = SalesOrderUtils.calculateTotalVehiclePriceDiscInclAdditionalCost(
			source.getAdditionalCost(), source.getNetVehiclePrice());
    
	 var totalVehiclePriceDiscInclTransportationCost=isSpain? SalesOrderUtils.calculateTotalVehiclePriceDiscInclTransportationCost(source.getTransportationCost(),source.getNetVehiclePrice().doubleValue()):null;
	
    SalesOrderDetailsDto dto= SalesOrderDetailsDto.builder()
                               .templateName(source.getTemplateName())
                               .portfolioId(source.getPortfolioId())
                               .dealNumber(source.getDealNumber())
                               .customerModelName(source.getCustomerModelName())
                               .salesReferenceName(source.getSalesReferenceName())
                               .orderDate(
                                   ofNullable(source.getCreatedDate())
                                       .map(df::format)
                                       .orElse(BLANK))
                               .commissionNumber(source.getNumber())
                               .isCommissionNumberEditable(isSpain && !isExternalApp ? isCommissionNumberEditable(source):null)
                               .numberLastModifiedDate(
                                   ofNullable(source.getNumberLastModifiedDate())
                                       .map(dtf::format)
                                       .orElse(BLANK))
                               .externalOrderId(source.getExternalOrderId())
                               .baumuster(source.getBaumuster())
                               .nstOr(source.getNst())
                               .lastModifiedDate(
                                   ofNullable(source.getLastModifiedDate())
                                       .map(df::format)
                                       .orElse(BLANK))
                               .requestedDeliveryFrom(
                                   ofNullable(source.getRequestedDeliveryDateFrom())
                                       .map(df::format)
                                       .orElse(BLANK))
                               .requestedDeliveryTo(
                                   ofNullable(source.getRequestedDeliveryDateTo())
                                       .map(df::format)
                                       .orElse(BLANK))
                               .internalComment(source.getInternalComment())
                               .internalCommentLastModifiedDate(
                                   ofNullable(source.getInternalCommentLastModifiedDate())
                                       .map(dtf::format)
                                       .orElse(BLANK))
                               .customerComment(source.getComment())
                               .errorMessage(getErrorReason(isUK,isExternalApp,source))
                               .statusColor(isExternalApp ?
                                   status.getExternalColor() :
                                   status.getColor())
                               .afabProcessCount(getAfabProcessCount(source))
                               .statusDescription(description)
                               .isLeasing(source.getIsLeasing())
                               .details(
                                   Details.builder()
                                          .colorCode(
                                              colorOption
                                                  .map(VehicleConfigurationEquipmentDto::getCode)
                                                  .orElse(BLANK))
                                          .colorDescription(
                                              colorOption
                                                  .map(VehicleConfigurationEquipmentDto::getName)
                                                  .orElse(BLANK))
                                          .deltaWeight(
                                              WeightDto.builder()
                                                       .amount(
                                                           ofNullable(source.getDeltaWeight())
                                                               .orElse(ZERO))
                                                       .unit(KG)
                                                       .build())
                                          .targetCountryCode(source.getConsumingMarket())
                                          .build())
                               .configuration(
                                   BasicVehicleConfiguration.builder()
                                                            .options(
                                                                convertToDetailsOptionList(
                                                                    source.getVehicleConfiguration()
                                                                          .getVehicleConfigurationEquipments(),
                                                                    currency, isUK))
                                                            .build())
                               
                               .factoryData(
                                   FactoryData.builder()
                                              .tosKey(source.getTosKey())
							.deliveryLocation(nonNull(source.getDeliveryLocationName())
									? source.getDeliveryLocationName()
									: ofNullable(source.getDeliveryLocation()).map(DeliveryLocation::getName).orElse(
											SPACE))
                                              .vin(source.getVin())
                                              .changeabilityDate(
                                                  formatAndConvertDateIfExists(
                                                      source.getChangeabilityDate(), df))
                                              .cancellationDate(
                                                  formatAndConvertDateIfExists(
                                                      source.getCancellationDate(), df))
                                              .calculatedCompletion(
                                                  formatAndConvertDateIfExists(
                                                      source.getCalculatedProductionDateTo(), df))
                                              .calculatedCompletionMonth(
                                                  formatAndConvertDateIfExists(
                                                      source.getCalculatedProductionDateTo(), moyf))
                                              .plannedDeliveryDate(
                                                  formatAndConvertDateIfExists(
                                                      source.getPlannedDeliveryDate(), df))
                                              .plannedDeliveryDateInclLeadtime(
                                                  formatAndConvertDateIfExists(
                                                      source.getPlannedDeliveryDateInclLeadtime(),
                                                      df))
                                              .deliveryDateQuota(
                                                  formatAndConvertDateIfExists(
                                                      source.getDeliveryDateQuota(), df))
                                              .plantId(source.getPlantId())
                                              .plantDescription(source.getPlantName())
                                              .productionNumber(source.getProductionNumber())
                                              .productionStart(
                                                  formatAndConvertDateIfExists(
                                                      source.getVehicleProductionStartDate(), df))
                                              .productionCompleted(
                                                  formatAndConvertDateIfExists(
                                                      source.getVehicleProductionEndDate(), df))
                                              .vehicleDispatched(
                                                  formatAndConvertDateIfExists(
                                                      source.getVehicleDispatchDate(), df))
                                              .bankStatusFinal(source.getBankStatusFinal())
                                              .invoiceDate(
                                                  formatAndConvertDateIfExists(
                                                      source.getInvoiceDate(), df))
                                              .invoiceNo(source.getInvoiceNo())
                                              .targetCountry(source.getConsumingMarket())
                                              .registrationCertificateNo(
                                                  source.getRegistrationCertificateNumber())
                                              .registrationCertificateDispatchDate(
                                                  formatAndConvertDateIfExists(
                                                      source.getRegistrationCertificateDispatchDate(),
                                                      df))
                                              .deltaWeight(
                                                  WeightDto.builder()
                                                           .amount(source.getDeltaWeight())
                                                           .unit(KG)
                                                           .build())
                                              .pdi(
                                                  formatAndConvertDateIfExists(source.getPdi(), df))
                                              .bodyBuilderName(source.getBodyBuilderName())
                                              .bodyBuilderNumber(source.getBodyBuilderNumber())
                                              .build())
                               .visible(source.isVisible())
                               .ibisNumber(source.getIbisNumber())
                               .pkw(source.getPkw())
                               .abhRelevant(source.getAbhRelevant())
                               .build();
    
	if (isPriceSectionEnabled(source)) {
		var prices = Prices.builder().targetCountry(source.getConsumingMarket())
				.baseVehiclePrice(isUK
						? formatToUKWithThousandsSeparator(roundToUK(source.getBaseVehiclePrice().doubleValue()),
								currency)
						: formatToGermanWithThousandsSeparator(source.getBaseVehiclePrice().doubleValue(), currency))
				.totalOptionListPrice(
						isUK ? formatToUKWithThousandsSeparator(source.getAdditionalOptionsPrice(), currency)
								: formatToGermanWithThousandsSeparator(source.getAdditionalOptionsPrice(), currency))
				.listPricePerColor(colorOption.map(VehicleConfigurationEquipmentDto::getPriceInformation)
						.map(PriceInformationDto::getNetPrice).map(netPrice -> {
							if (isUK) {
								return formatToUKWithThousandsSeparator(netPrice, currency);
							}

							return formatToGermanWithThousandsSeparator(netPrice, currency);
						}).orElse(EMPTY))
				.totalVehicleListPrice(isUK ? formatToUKWithThousandsSeparator(source.getTotalVehiclePrice(), currency)
						: formatToGermanWithThousandsSeparator(source.getTotalVehiclePrice(), currency))
				.orderRequestNetPrice(
						ofNullable(source.getNetVehiclePrice())
								.map(price -> isUK ? formatToUKWithThousandsSeparator(price.doubleValue(), currency)
										: formatToGermanWithThousandsSeparator(price.doubleValue(), currency))
								.orElse(BLANK))
				.factoryConfirmedNetPrice(ofNullable(source.getNetOrderValue())
						.map(price -> isUK ? formatToUKWithThousandsSeparator(price, currency)
								: formatToGermanWithThousandsSeparator(price, currency))
						.orElse(BLANK))
				.includedTransportationCostForOrderPrice(isDE ? formatToGermanWithThousandsSeparator(requestOptions
						.stream()
						.filter(e -> ofNullable(e.getLegacyCodeType()).orElse(BLANK).equals(LEGACY_CODE_TYPE_NINE))
						.mapToDouble(e -> e.getPriceInformation().getNetPrice()).sum(), currency) :isSpain && nonNull(source.getTransportationCost()) ? formatToGermanWithThousandsSeparator(source.getTransportationCost(), currency) : BLANK)
				.totalVehiclePriceDiscInclTransportationCost(nonNull(totalVehiclePriceDiscInclTransportationCost)
						? formatToGermanWithThousandsSeparator(totalVehiclePriceDiscInclTransportationCost, currency): null)
				.includedTransportationCostForFactoryPrice(isDE ? ofNullable(source.getTransportationCost())
						.map(price -> isUK ? formatToUKWithThousandsSeparator(price, currency)
								: formatToGermanWithThousandsSeparator(price, currency))
						.orElse(BLANK) : BLANK)
				.returnCostLfa(isDE ? (isBwfpsOrder ? ofNullable(source.getVehicleConfiguration())
						.flatMap(o -> o.getVehicleConfigurationEquipments().stream()
								.filter(e -> RUCKRUSTUNG_LEGACY_CODE_TYPE.equals(e.getLegacyCodeType())
										&& RETURN_COSTS_OPTION_CODE.equals(e.getCode()))
								.findFirst().map(VehicleConfigurationEquipmentDto::getPriceInformation)
								.map(PriceInformationDto::getNetPrice)
								.map(returnCostOption -> formatToGermanWithThousandsSeparator(returnCostOption,
										currency)))
						.orElse(EMPTY) : EMPTY) : EMPTY)
				.bodybuilderWorkCost(isDE ? ofNullable(source.getBodybuilderWorkCost())
						.map(bwc -> isUK ? formatToUKWithThousandsSeparator(bwc, currency)
								: formatToGermanWithThousandsSeparator(bwc, currency))
						.orElse(EMPTY) : EMPTY)
				.baseVechiclePriceDiscount(
						isUK ? formatToUKWithThousandsSeparator(roundToUK(baseVechiclePriceDiscount), currency)
								: formatToGermanWithThousandsSeparator(baseVechiclePriceDiscount, currency))
				.totalOptionsPriceDiscount(isUK ? formatToUKWithThousandsSeparator(totalOptionsPriceDiscount, currency)
						: formatToGermanWithThousandsSeparator(totalOptionsPriceDiscount, currency))
				.totalExtrasPrice(
						nonNull(totalExtrasPrice) && totalExtrasPrice > 0 
								? isUK ? formatToUKWithThousandsSeparator(totalExtrasPrice, currency)
										: formatToGermanWithThousandsSeparator(totalExtrasPrice, currency)
								: null)
				.totalVehiclePriceDiscInclExtras(
						nonNull(totalVehiclePriceDiscInclExtras) && totalVehiclePriceDiscInclExtras > 0 
								? isUK ? formatToUKWithThousandsSeparator(totalVehiclePriceDiscInclExtras, currency)
										: formatToGermanWithThousandsSeparator(totalVehiclePriceDiscInclExtras,
												currency)
								: null)
				.totalAdditionalCost(nonNull(source.getAdditionalCost()) && source.getAdditionalCost()>0
						? formatToGermanWithThousandsSeparator(source.getAdditionalCost(), currency)
						: null)
				.totalVehiclePriceDiscInclAdditionalCost(nonNull(totalVehiclePriceDiscInclAddCost) 
						? formatToGermanWithThousandsSeparator(totalVehiclePriceDiscInclAddCost, currency)
						: null)
				.baseVehicleDiscount(ofNullable(source.getDiscountBaseVehicle())
						.map(discount -> PriceUtils.roundToHundredths(discount) + SPACE + PERCENT).orElse(null))
				.specialEquipmentDiscount(ofNullable(source.getDiscountEquipment())
						.map(discount -> PriceUtils.roundToHundredths(discount) + SPACE + PERCENT).orElse(null))
				.inclRetrofitting(isUK ? formatToUKWithThousandsSeparator(roundToUK(inclRetrofitting), currency)
						: formatToGermanWithThousandsSeparator(inclRetrofitting, currency))
				.enablePriceSection(true)
				.build();
		dto.setPrices(prices);
	} else {
		var prices = Prices.builder().enablePriceSection(false).build();
		dto.setPrices(prices);
	}
   
    return dto;
  }


	private static boolean isCommissionNumberEditable(Order source) {
		if (isNull(source.getTransferRequestTimestamp()) || ValidationUtils.checkCommissionNumNotStockVehicle(source)) {
			return true;
		}
		return false;

	}
  
	private static boolean isPriceSectionEnabled(Order source) {
		if (nonNull(source.getAmendmentTimestamp()))
			return isNull(source.getEnablePriceInfo()) ? true: Boolean.TRUE.equals(source.getEnablePriceInfo());
		else
			return true;
}


	private static String getErrorReason(boolean isUK, boolean isExternalApp, Order source) {
		String errorMessage = null;
		if (isUK) {
			if (!isExternalApp) {
				errorMessage = source.getErrorReason();
			} else if (PRICE_CHANGED_ERROR.equalsIgnoreCase(source.getErrorReason())) {
				errorMessage = source.getErrorReason();
			}
		} else {
			errorMessage = source.getErrorReason();
		}
		return errorMessage;
	}

private static Long getAfabProcessCount(Order source) {
    StatusState state = source.getStatus()
                              .getState();
    return nonNull(state) && List.of(TRANSMISSION_FAILED, VERSION_MISMATCH)
                                 .contains(state) && isForAmendment(source)
        ? source.getAfabProcessCount()
        : null;
  }

  private static boolean isForAmendment(Order source) {
    return source.getBrand()
                 .isPrebooking();
  }

  public void populateAbhDetails(List<AbhScope> scopes) {
    this.abhDetails = scopes.stream()
                            .map(s -> AbhScopeDto
                                .builder()
                                .id(s.getId())
                                .orderId(s.getOrderId())
                                .bodyBuilderId(s.getAbhId())
                                .abhPartnerName(s.getAbhName())
                                .gcApprovalNumber(s.getGcApprovalNumber())
                                .abhType(s.getAbhType())
                                .build())
                            .map(AbhScopeDto.class::cast)
                            .toList();
  }

  private static String formatAndConvertDateIfExists(LocalDate input, DateTimeFormatter df) {
    return ofNullable(input)
        .map(df::format)
        .orElse(null);
  }

  public void populateCountry(Country country) {
    this.details.targetCountryDescription = country.getCountryName();
    this.details.enTargetCountryDescription = country.getEnCountryName();
  }
  
	public static void setTransportCostOptionForSpain(Map<String, List<BasicVehicleConfigurationOption>> options,Double transportationCost) {
		options.put(TRANSPORTATION_COSTS,
				List.of(BasicVehicleConfigurationOption.builder().componentType(TRANSPORTATION_COSTS)
						.secondLevelCategoryName(TRANSPORTATION_COSTS)
						.optionPrice(formatToGermanWithThousandsSeparator(transportationCost, DEFAULT_CURRENCY))
						.vehicleCodeDescription(TRANSPORTATION_COSTS).discountable(false).selected(true)
						.secondLevelCategorySortId(0).vehicleCode(EMPTY).build()));
	}

  private static Map<String, List<BasicVehicleConfigurationOption>> convertToDetailsOptionList(
      List<VehicleConfigurationEquipmentDto> options, String currency, boolean isUK) {
    var resultMap =
        options.stream()
               .filter(
                   ccsOption ->
                       nonNull(ccsOption.getSecondLevelCategorySortId()) &&
                           nonNull(ccsOption.getSecondLevelCategoryName()) &&
                           !DUPLIKATS_CODE_GRUPPE_LEVEL1
                               .equals(ccsOption.getSecondLevelCategoryName()) &&
                           !OPTION_CODE_TO_IGNORE
                               .equals(ccsOption.getCodeType()) &&
                           !ofNullable(ccsOption.getHidden())
                               .orElse(false))
               .map(equipment -> toDetailsOption(equipment, currency, isUK))
               .collect(
                   groupingBy(BasicVehicleConfigurationOption::getSecondLevelCategorySortId,
                       Collectors.collectingAndThen(
                           Collectors.toList(),
                           list -> {
                             list.sort(
                                 comparing(
                                     BasicVehicleConfigurationOption::getVehicleCode));
                             return list;
                           })))
               .entrySet()
               .stream()
               .sorted(Map.Entry.comparingByKey())
               .collect(toMap(
                   entry ->
                       entry.getValue()
                            .get(0)
                            .getSecondLevelCategoryName(),
                   Map.Entry::getValue,
                   (existing, replacement) -> {
                     existing.addAll(replacement);
                     return existing;
                   },
                   LinkedHashMap::new));
    
    var undefinedOptions =
        options.stream()
               .filter(option -> isNull(option.getSecondLevelCategorySortId()))
               .map(option -> toDetailsOption(option, currency, isUK))
               .sorted(comparing(BasicVehicleConfigurationOption::getVehicleCode))
               .toList();

    if (isNotEmpty(undefinedOptions)) {
      resultMap
          .computeIfAbsent(DEFAULT_CATEGORY_NAME, k -> new ArrayList<>())
          .addAll(undefinedOptions);
    }

    return resultMap;
  }

  private static BasicVehicleConfigurationOption toDetailsOption(
      VehicleConfigurationEquipmentDto ccsOption, String currency, boolean isUK) {
    return BasicVehicleConfigurationOption.builder()
                                          .secondLevelCategoryName(
                                              ccsOption.getSecondLevelCategoryName())
                                          .secondLevelCategorySortId(
                                              ccsOption.getSecondLevelCategorySortId())
                                          .componentType(ccsOption.getComponentType())
                                          .vehicleCode(ccsOption.getCode())
                                          .vehicleCodeDescription(ccsOption.getName())
                                          .optionPrice(isUK ?
                                              formatToUKWithThousandsSeparator(
                                                  ccsOption.getPriceInformation()
                                                           .getNetPrice(), currency) :
                                              formatToGermanWithThousandsSeparator(
                                                  ccsOption.getPriceInformation()
                                                           .getNetPrice(), currency))
                                          .discountable(ofNullable(ccsOption.getRebatable())
                                              .orElse(false))
                                          .selected(ofNullable(ccsOption.getSelected())
                                              .orElse(false))
                                          .build();
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Details {

    private String colorCode;
    private String colorDescription;
    private WeightDto deltaWeight;
    private String targetCountryCode;
    private String targetCountryDescription;
    private String enTargetCountryDescription;
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Prices {

    private String targetCountry;
    private String baseVehiclePrice;
    private String totalOptionListPrice;
    private String listPricePerColor;
    private String totalVehicleListPrice;
    private String orderRequestNetPrice;
    private String factoryConfirmedNetPrice;
    private String baseVehicleDiscount;
    private String specialEquipmentDiscount;
    private String includedTransportationCostForOrderPrice;
    private String includedTransportationCostForFactoryPrice;
    private String returnCostLfa;
    private String bodybuilderWorkCost;
    private String baseVechiclePriceDiscount;
    private String totalOptionsPriceDiscount;
    private String totalExtrasPrice;
    private String totalVehiclePriceDiscInclExtras;
    private String inclRetrofitting;
    private Boolean enablePriceSection;
    private String totalAdditionalCost;
    private String totalVehiclePriceDiscInclAdditionalCost; 
    private String totalVehiclePriceDiscInclTransportationCost; 
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class FactoryData {

    private String tosKey;
    private String deliveryLocation;
    private String vin;
    private String changeabilityDate;
    private String cancellationDate;
    private String calculatedCompletion;
    private String calculatedCompletionMonth;
    private String plannedDeliveryDate;
    private String plannedDeliveryDateInclLeadtime;
    private String deliveryDateQuota;
    private String plantId;
    private String plantDescription;
    private String productionNumber;
    private String productionStart;
    private String productionCompleted;
    private String vehicleDispatched;
    private String bankStatusFinal;
    private String invoiceDate;
    private String targetCountry;
    private String registrationCertificateNo;
    private String registrationCertificateDispatchDate;
    private WeightDto deltaWeight;
    private String pdi;
    private String invoiceNo;
    private String bodyBuilderName;
    private String bodyBuilderNumber;
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Configuration {

    private BasicVehicleConfiguration equipments;
    private Map<String, BasicVehicleConfiguration> specialEquipments;
  }

}
