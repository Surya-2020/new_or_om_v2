package com.mercedesbenz.om.common.dto.session;

import static com.mercedesbenz.om.common.dto.session.SessionView.Option.fromSelectable;
import static com.mercedesbenz.om.common.util.OmConstants.DEALER_FITTED_OPTIONS;
import static com.mercedesbenz.om.common.util.OmConstants.OPTION_CODE_TO_IGNORE;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static com.mercedesbenz.om.common.util.OmConstants.EXTRA_COSTS;
import static com.mercedesbenz.om.common.util.OmConstants.TRANSPORTATION_COSTS;
import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_CURRENCY;
import static com.mercedesbenz.om.common.util.PriceUtils.formatToGerman;
import static com.mercedesbenz.om.common.util.PriceUtils.formatToUK;
import static com.mercedesbenz.om.common.util.PriceUtils.roundToHundredths;
import static com.mercedesbenz.om.common.util.PriceUtils.roundToUK;
import static java.util.Locale.GERMANY;
import static java.util.Locale.UK;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.Optional.of;
import static java.util.Optional.ofNullable;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;
import static org.apache.commons.lang3.StringUtils.EMPTY;
import static org.apache.poi.util.StringUtil.isBlank;


import java.util.Currency;
import java.util.List;

import java.util.Objects;

import com.mercedesbenz.om.common.dto.SessionPriceProtectionDto;
import com.mercedesbenz.om.common.dto.request.LineItems;
import com.mercedesbenz.om.common.enumeration.AmendmentSessionOrigin;
import com.mercedesbenz.om.common.util.PriceUtils;
import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.contingency.LocalPriceDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Session;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import com.mercedesbenz.om.common.enumeration.SessionOrigin;
import com.mercedesbenz.om.common.exception.MissingRequiredArgumentException;
import java.time.LocalDate;
import com.mercedesbenz.om.common.util.MasterDataPortfolioUtils;

import java.util.stream.Collectors;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SessionView {

  private String baumuster;
  private String grossPrice;
  private String salesReferenceName;
  @JsonIgnore
  private Double grossPriceValue;

  private String netPrice;
  private Double netPriceValue;

  private String baseVehiclePrice;
  private String baseVehiclePriceDiscounted;
  private String additionalOptionsPrice;
  @JsonIgnore
  private Double additionalOptionsPriceValue;

  private String additionalOptionsPriceDiscounted;
  private String totalExtrasPrice;
  private String totalVehiclePriceDiscInclExtras;
  private String additionalCost;
  private String totalVehiclePriceDiscInclAdditionalCost;
  private String transportationCost;
  private String totalVehiclePriceDiscInclTransportationCost;
  private Double discountBaseVehicle;
  private Double discountEquipment;
  private String currency;
  private List<Option> options;
  private String requestedDeliveryDate;
  private String pricingDate;
  private WeightDto deltaWeight;
  private String origin;
  private String masterDataName;
  private Long portfolioId;
  private String portfolioName;
  private String name;
  private String configurationDate;
  private List<TargetCountry> targetCountry;
  private Boolean isValid;
  private SessionAlternatives alternatives;
  private Long plannedVolume;
  private Boolean forceHidden;
  private Long consumedVolume;
  private String validFrom;
  private String validTo;
  private String priceProtectionStart;
  private String priceProtectionEnd;
  private boolean deltaWeightAmmendable;
  private String externalOrderId;
  private LineItems lineItems;

  public static SessionView from(Session session,
      MasterData portfolio,
      SessionAlternatives alternatives,
      PriceInformationDto basePrice,
      List<SelectableOptionCodeDto> configOptions,
      SessionPriceProtectionDto sessionPriceProtectionDto,
      String salesReferenceName, 
      boolean isExternalApp, boolean isAmendOrder, Double transportCost) {

    validate(session, basePrice, configOptions);

    var brand = session.getBrand();
    var additionalOptionsPrice = MasterDataPortfolioUtils.calculateTotalOptionPrice(configOptions);
    var options = getOptions(configOptions, brand, isExternalApp,transportCost);

    var view = init(session, options, sessionPriceProtectionDto, salesReferenceName, isAmendOrder);

    return nonNull(portfolio) ?
        populateWithPortfolio(view, portfolio, basePrice, configOptions,
            alternatives, brand, additionalOptionsPrice, sessionPriceProtectionDto,options, session) :
        view;
  }

  private static void validate(Session session,
      PriceInformationDto basePrice,
      List<SelectableOptionCodeDto> configOptions) {
    if (isNull(session) ||
        isNull(session.getBrand()) ||
        isNull(basePrice) ||
        isNull(configOptions)) {
      throw new MissingRequiredArgumentException();
    }
  }

  private static SessionView init(Session session,
      List<Option> options, SessionPriceProtectionDto sessionPriceProtectionDto,
      String salesReferenceName, boolean isAmendOrder) {
    return builder()
        .baumuster(session.getBaumuster())
        .salesReferenceName(salesReferenceName)
        .options(options)
        .requestedDeliveryDate(session.getRequestDeliveryDate()
                                      .toString())
        .pricingDate(sessionPriceProtectionDto.getPricingDate())
        .priceProtectionStart(sessionPriceProtectionDto.getPriceProtectionStart())
        .priceProtectionEnd(sessionPriceProtectionDto.getPriceProtectionEnd())
        .deltaWeight(session.getDeltaWeight())
        .origin(isAmendOrder ? AmendmentSessionOrigin.valueOf(session.getOrigin()).name()
                : SessionOrigin.valueOf(session.getOrigin()).name())
        .targetCountry(session.getTargetCountry())
        .configurationDate(session.getConfigurationDate()
                                  .toString())
        .build();
  }

  private static SessionView populateWithPortfolio(SessionView view,
                                                   MasterData portfolio,
                                                   PriceInformationDto basePrice,
                                                   List<SelectableOptionCodeDto> options,
                                                   SessionAlternatives alternatives,
                                                   Brand brand,
                                                   double additionalOptionsPrice, SessionPriceProtectionDto sessionPriceProtectionDto, List<Option> viewOptions, Session session) {

	var isUk=brand.isUK();  
	var isSpain=brand.isOrganizationLevelEs();
    var localPrice = portfolio.getLocalPrice();
    var configuration = portfolio.getConfiguration();
    var fixedPrice=portfolio.getFixedPrice();
    var baseVehiclePriceDiscount = MasterDataPortfolioUtils.calculateBaseVehiclePriceDiscount(options,
												    		basePrice.getNetPrice(),
												    		portfolio.getDiscountBaseVehicle());
    var totalOptionPriceDiscount = isUk ? MasterDataPortfolioUtils.calculateTotalOptionsPriceDiscount(
												            configuration.getOptions(),
												            localPrice.getDiscount()) :
												            	MasterDataPortfolioUtils.calculateTotalOptionsPriceDiscount(options,
												                portfolio.getDiscountEquipment());
    var totalvehiclePriceDiscount = MasterDataPortfolioUtils.calculateTotalVehiclePriceDiscount(baseVehiclePriceDiscount , totalOptionPriceDiscount);
    var additionalCost = nonNull(session.getLineItems()) ? MasterDataPortfolioUtils.getAdditionalCost(session.getLineItems()) : null;
	var transportationCost = isSpain ? getTransportationCost(viewOptions) : null;
    var totalExtrasPrice =   !isSpain? of(configuration.getOptions()
                                           .stream()
                                           .filter(SelectableOptionCodeDto::getSelected)
                                           .filter(e -> DEALER_FITTED_OPTIONS.equals(
                                               e.getComponentType()))
                                           .map(SelectableOptionCodeDto::getPriceInformation)
                                           .filter(Objects::nonNull)
                                           .filter(pi -> nonNull(pi.getNetPrice()))
                                           .mapToDouble(PriceInformationDto::getNetPrice)
                                           .sum())
        .filter(price -> price > 0)
        .orElse(null):null;

    var totalExtrasPriceInclDiscount = !isSpain ? ofNullable(localPrice)
        .map(LocalPriceDto::getTotalVehicleCostWithDiscountWithFittedOptions)
        .filter(price -> price > 0)
        .orElse(null):null;
    var vehiclePriceDiscInclAdditionalCost =nonNull(additionalCost) && additionalCost > 0 ? 
			MasterDataPortfolioUtils.getTotalVehiclePriceDiscInclAdditionalCost(additionalCost, 
					isUk? localPrice.getTotalVehicleCostWithDiscount() : totalvehiclePriceDiscount) : null;

    var vehiclePriceDiscInclTransportationCost=isSpain? getTransportationCostIncDiscount(totalvehiclePriceDiscount,transportationCost):null;
    return view.toBuilder()
               .currency(basePrice.getCurrency())
               .portfolioId(portfolio.getPortfolioId())
               .portfolioName(portfolio.getCustomerModelName())
               .validFrom(ofNullable(portfolio.getValidFrom()).map(LocalDate::toString).orElse(null))
               .validTo(ofNullable(portfolio.getValidTo()).map(LocalDate::toString).orElse(null))
               .pricingDate(sessionPriceProtectionDto.getPricingDate())
               .priceProtectionStart(sessionPriceProtectionDto.getPriceProtectionStart())
               .priceProtectionEnd(sessionPriceProtectionDto.getPriceProtectionEnd())
               .grossPriceValue(isUk ?
                   localPrice.getTotalVehicleCostWithoutDiscount() : 
                	   MasterDataPortfolioUtils.calculateGrossPrice(basePrice.getNetPrice(), additionalOptionsPrice)
               )
               .grossPrice(isUk ?
                   formatToUK(localPrice.getTotalVehicleCostWithoutDiscount()) :
                   formatToGerman(MasterDataPortfolioUtils.calculateGrossPrice(basePrice.getNetPrice(), additionalOptionsPrice))
               )
               .netPriceValue(isUk ?
                   localPrice.getTotalVehicleCostWithDiscount() : (Objects.nonNull(fixedPrice) ? fixedPrice.doubleValue() :
                	   totalvehiclePriceDiscount))
               .netPrice(isUk ?
                   formatToUK(localPrice.getTotalVehicleCostWithDiscount()) :
                	   formatToGerman( Objects.nonNull(fixedPrice) ? fixedPrice.doubleValue() :totalvehiclePriceDiscount))
               .baseVehiclePrice(isUk ?
                   formatToUK(roundToUK(basePrice.getNetPrice())) :
                   formatToGerman(basePrice.getNetPrice())
               )
               .baseVehiclePriceDiscounted(isUk ?
                   formatToUK(roundToUK(baseVehiclePriceDiscount)) :
                   formatToGerman(baseVehiclePriceDiscount)
               )
               .additionalOptionsPriceValue(
            		   isUk ? localPrice.getTotalOptionsCost() : additionalOptionsPrice)
               .additionalOptionsPrice(isUk ?
                   formatToUK(localPrice.getTotalOptionsCost()) :
                   formatToGerman(additionalOptionsPrice))
               .additionalOptionsPriceDiscounted(
            		   isUk ?
                       formatToUK(
                           roundToUK(totalOptionPriceDiscount)) :
                       formatToGerman(
                    		   totalOptionPriceDiscount))
               .totalExtrasPrice(formatPrice(totalExtrasPrice, brand))          		  
               .totalVehiclePriceDiscInclExtras(formatPrice(totalExtrasPriceInclDiscount,brand))
               .additionalCost(formatPrice(additionalCost, brand))         		  
               .totalVehiclePriceDiscInclAdditionalCost(formatPrice(vehiclePriceDiscInclAdditionalCost, brand))
               .transportationCost(formatPrice(transportationCost, brand))
               .totalVehiclePriceDiscInclTransportationCost(formatPrice(vehiclePriceDiscInclTransportationCost, brand))
               .discountBaseVehicle(isUk ?
            		   Double.valueOf(roundToHundredths(localPrice.getDiscount())) :portfolio.getDiscountBaseVehicle())
               .discountEquipment(isUk ?
            		   Double.valueOf(roundToHundredths(localPrice.getDiscount())) :portfolio.getDiscountEquipment())
               .name(portfolio.getName())
               .isValid(isEmpty(alternatives.getAlternatives()))
               .alternatives(alternatives)
               .forceHidden(isUk && isNotEmpty(alternatives.getAlternatives()))
               .consumedVolume(portfolio.getConsumedVolume())
               .plannedVolume(portfolio.getPlannedVolume())
               .lineItems(session.getLineItems())
               .build();
  }


	private static Double getTransportationCost(List<Option> viewOptions) {
		var transportCost = viewOptions.stream()
				.filter(c -> nonNull(c.getComponentType()) && TRANSPORTATION_COSTS.equals(c.getComponentType()))
				.map(p -> p.getPrice()).filter(pi -> nonNull(pi.getAmount())).mapToDouble(price -> price.getAmount())
				.sum();
		return transportCost;
	}


private static String formatPrice(Double price, Brand brand) {
	if (nonNull(price)) {
		if (brand.isUK()) {
			return formatToUK(price);
		} else {
			return formatToGerman(price);
		}
	}
	return null;
}

private static Double getTransportationCostIncDiscount(Double totalvehiclePriceDiscount, Double transportationCost) {
	if (nonNull(transportationCost))
		return totalvehiclePriceDiscount + transportationCost;
	else
		return null;
}


  private static List<Option> getOptions(List<SelectableOptionCodeDto> configOptions,
      Brand brand, boolean isExternalApp, Double transportCost) {
    var options= configOptions.stream()
                        .filter(e -> !ofNullable(e.getHidden())
                            .orElse(false))
                        .filter(e -> !OPTION_CODE_TO_IGNORE.equals(
                            e.getCodeType()))
                        .filter(e -> isExternalApp ? e.getValid() : true)
                        .map(option -> fromSelectable(option, brand.isUK()))
                        .collect(Collectors.toList());
	if (brand.isOrganizationLevelEs() && options.stream()
			.noneMatch(c -> nonNull(c.getShortDescription()) && TRANSPORTATION_COSTS.equals(c.getShortDescription()))) {

		var optionWithTransportCost = Option.builder().code(EMPTY).codeType(EMPTY).componentType(TRANSPORTATION_COSTS)
				.shortDescription(TRANSPORTATION_COSTS).detailedDescription(EMPTY).weight(null)
				.price(Price.builder().amountFormatted(formatToGerman(transportCost))
						.amount(ofNullable(transportCost).orElse(ZERO)).unit(DEFAULT_CURRENCY).build())
				.selected(true).fixed(true).secondLevelCategoryName(TRANSPORTATION_COSTS).ralCode(EMPTY).weight(WeightDto.builder()
                               .build()).secondLevelCategorySortId(0).standard(true).ralCode(EMPTY)
				.salesReference(EMPTY).locked(true).valid(true).hidden(false).build();

		options.add(0,optionWithTransportCost);
	}

    return options;
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class Option {

    private String code;
    private String codeType;
    private String componentType;
    private String shortDescription;
    private String detailedDescription;
    private WeightDto weight;
    private Price price;
    private Boolean selected;
    private Boolean fixed;
    private String secondLevelCategoryName;
    private Integer secondLevelCategorySortId;
    private Boolean standard;
    private String ralCode;
    private String salesReference;
    private boolean locked;
    private boolean valid;
    private boolean hidden;
    private boolean amendable;

    public static Option fromSelectable(SelectableOptionCodeDto e, boolean isUk) {
      return builder()
          .code(ofNullable(e.getCode())
              .orElse(EMPTY))
          .codeType(ofNullable(e.getCodeType())
              .orElse(EMPTY))
          .componentType(ofNullable(e.getComponentType())
              .orElse(EMPTY))
          .shortDescription(ofNullable(e.getName())
              .orElse(EMPTY))
          .detailedDescription(ofNullable(e.getDescription())
              .orElse(EMPTY))
          .weight(ofNullable(e.getWeight())
              .orElse(WeightDto.builder()
                               .build()))
          .price(Price.builder()
                      .amountFormatted(ofNullable(e.getPriceInformation())
                          .filter(pi -> nonNull(pi.getNetPrice()))
                          .map(PriceInformationDto::getNetPrice)
                          .map(price -> isUk ? formatToUK(price) : formatToGerman(price))
                          .orElse(null))
                      .amount(ofNullable(e.getPriceInformation())
                          .filter(pi -> nonNull(pi.getNetPrice()))
                          .map(PriceInformationDto::getNetPrice)
                          .orElse(null))
                      .unit(ofNullable(e.getPriceInformation())
                          .map(PriceInformationDto::getCurrency)
                          .filter(StringUtils::isNotBlank)
                          .orElse(Currency.getInstance(isUk ? UK : GERMANY)
                                          .toString()))
                      .build())
          .selected(ofNullable(e.getSelected())
              .orElse(false))
          .fixed(ofNullable(e.getFixed())
              .orElse(false))
          .secondLevelCategoryName(e.getSecondLevelCategoryName())
          .secondLevelCategorySortId(e.getSecondLevelCategorySortId())
          .standard(e.getStandard())
          .ralCode(e.getRalColorCode())
          .salesReference(e.getSalesReference())
          .locked(e.getLocked())
          .valid(e.getValid())
          .hidden(e.getHidden())
          .build();
    }
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class Price {

    private String amountFormatted;
    private Double amount;
    private String unit;
  }
}
