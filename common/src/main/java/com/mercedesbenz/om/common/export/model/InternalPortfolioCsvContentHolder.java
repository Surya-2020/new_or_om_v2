package com.mercedesbenz.om.common.export.model;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.util.ExportUtils.*;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVATED;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.COMMA;
import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;
import static com.mercedesbenz.om.common.util.OmConstants.DEACTIVATED;
import static com.mercedesbenz.om.common.util.OmConstants.DEALER_FITTED_OPTIONS;
import static com.mercedesbenz.om.common.util.OmConstants.NOT_TESTED;
import static com.mercedesbenz.om.common.util.OmConstants.OPTION_CODE_TO_IGNORE;
import static com.mercedesbenz.om.common.util.OmConstants.SPACE;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static com.mercedesbenz.om.common.util.PriceUtils.formatToGerman;
import static com.mercedesbenz.om.common.util.PriceUtils.formatToUK;
import static com.mercedesbenz.om.common.util.PriceUtils.roundToUK;
import static java.lang.String.valueOf;
import static java.util.Objects.nonNull;
import static java.util.Optional.ofNullable;
import static java.util.stream.Collectors.joining;

import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;
import com.mercedesbenz.om.common.util.MasterDataPortfolioUtils;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.util.PriceUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class InternalPortfolioCsvContentHolder extends BaseContentHolder {

  private String portfolioId;
  private String range;
  private String baumuster;
  private String nst;
  private String portfolioModelName;
  private String typeRestriction;
  private String baseVehiclePriceNonDisc;
  private String baseVehicleDiscount;
  private String baseVehiclePriceDisc;
  private String totalOptionPriceNonDisc;
  private String optionDiscount;
  private String totalOptionPriceDisc;
  private String grossPrice;
  private String netPrice;
  private String totalExtrasPrice;
  private String totalVehiclePriceDiscInclExtras;
  private String deltaWeight;
  private String standardEquipment;
  private String standardEquipmentCodeDescription;
  private String standardEquipmentPrice;
  private String optionalEquipment;
  private String optionalEquipmentCodeDescription;
  private String optionalEquipmentPrice;
  private String mandatoryCodes;
  private String mandatoryCodesCodeDescription;
  private String mandatoryCodesPrice;
  private String invalidCodes;
  private String invalidCodesCodeDescription;
  private String invalidCodesPrice;
  private String validFrom;
  private String validTo;
  private String testStatus;
  private String testStatusPerformedFor;
  private String status;

  public static InternalPortfolioCsvContentHolder fromMasterData(MasterData masterData,
      String fileType) {
    var brand = masterData.getBrand();
    var isUK = brand.isUK();

    var additionalOptionsPrice = Optional.ofNullable(isUK ? masterData.getLocalPrice().getTotalOptionsCost()
			  											  : MasterDataPortfolioUtils.calculateTotalOptionPrice(masterData.getConfiguration().getOptions()))
										.map(PriceUtils::roundToHundredths)
										.orElse(ZERO);
    var additionalOptionPriceDiscounted = Optional.ofNullable(MasterDataPortfolioUtils.calculateTotalOptionsPriceDiscount(
									    		masterData.getConfiguration().getOptions(),
									    		Optional.ofNullable(masterData.getDiscountEquipment()).orElse(ZERO) ))
												 .map(PriceUtils::roundToHundredths)
												 .orElse(ZERO);
    
    var baseVehiclePriceNonDisc = Optional.ofNullable(masterData.getConfiguration().getBasePrice())
								    		.map(PriceUtils::roundToHundredths)
								    	    .orElse(ZERO);
    
	var baseVehiclePriceDisc = Optional.ofNullable(MasterDataPortfolioUtils.calculateBaseVehiclePriceDiscount(
											masterData.getConfiguration().getOptions(),
											baseVehiclePriceNonDisc, masterData.getDiscountBaseVehicle()))
								        .map(PriceUtils::roundToHundredths)
								    	.orElse(ZERO);

    var totalExtrasPrice = isUK ?
        masterData.getConfiguration()
                  .getOptions()
                  .stream()
                  .filter(SelectableOptionCodeDto::getSelected)
                  .filter(e -> DEALER_FITTED_OPTIONS.equals(
                      e.getComponentType()))
                  .map(
                      SelectableOptionCodeDto::getPriceInformation)
                  .mapToDouble(PriceInformationDto::getNetPrice)
                  .sum()
        : ZERO;
    var totalVehiclePriceDiscInclExtras = isUK ?
        masterData.getLocalPrice()
                  .getTotalVehicleCostWithDiscountWithFittedOptions()
        : ZERO;
    var grossPrice = Optional.ofNullable(isUK ? masterData.getLocalPrice().getTotalVehicleCostWithoutDiscount() :
    				MasterDataPortfolioUtils.calculateGrossPrice(baseVehiclePriceNonDisc, additionalOptionsPrice))
							.map(PriceUtils::roundToHundredths)
							.orElse(ZERO);

    var regex = CSV.name().equalsIgnoreCase(fileType) ? SPACE : COMMA;
    var standardCodes = masterData.getConfiguration().getOptions()
            .stream()
            .filter(SelectableOptionCodeDto::getSelected)
            .filter(option -> !ofNullable(option.getHidden()).orElse(false))
            .filter(e -> !OPTION_CODE_TO_IGNORE.equals(e.getCodeType()))
            .sorted(Comparator.comparing(SelectableOptionCodeDto::getCode))
            .toList();
    var optionalCodes = masterData.getConfiguration().getOptions()
            .stream()
            .filter(option ->
                    !option.getSelected() && option.getValid()
            )
            .filter(option -> !ofNullable(option.getHidden()).orElse(false))
            .filter(e -> !OPTION_CODE_TO_IGNORE.equals(e.getCodeType()))
            .sorted(Comparator.comparing(SelectableOptionCodeDto::getCode))
            .toList();
    var mandatoryCodes = masterData.getConfiguration().getOptions()
            .stream()
            .filter(option -> option.getLocked().equals(true))
            .filter(option -> !ofNullable(option.getHidden()).orElse(false))
            .filter(e -> !OPTION_CODE_TO_IGNORE.equals(e.getCodeType()))
            .sorted(Comparator.comparing(SelectableOptionCodeDto::getCode))
            .toList();
    var invalidCodes = masterData.getConfiguration().getOptions()
            .stream()
            .filter(option -> option.getValid().equals(false))
            .filter(option -> !ofNullable(option.getHidden()).orElse(false))
            .filter(e -> !OPTION_CODE_TO_IGNORE.equals(e.getCodeType()))
            .sorted(Comparator.comparing(SelectableOptionCodeDto::getCode))
            .toList();

    return InternalPortfolioCsvContentHolder.builder()
                                            .portfolioId(
                                                          isUK ? masterData.getDealNumber()
                                                              : valueOf(
                                                                  masterData.getPortfolioId()))
                                            .range(masterData.getRange())
                                            .baumuster(masterData.getBaumuster())
                                            .nst(masterData.getNst())
                                            .portfolioModelName(
                                                          masterData.getCustomerModelName())
                                            .typeRestriction(String.join(OmConstants.PLUS,
                                                          masterData.getTypeRestrictions()))
                                            .baseVehiclePriceNonDisc(String.valueOf(baseVehiclePriceNonDisc))
                                            .baseVehicleDiscount(String.valueOf(Optional.ofNullable(masterData.getDiscountBaseVehicle()).orElse(ZERO)))
                                            .baseVehiclePriceDisc(String.valueOf(baseVehiclePriceDisc))
                                            .totalOptionPriceNonDisc(String.valueOf(additionalOptionsPrice))
                                            .optionDiscount(String.valueOf(Optional.ofNullable(masterData.getDiscountEquipment()).orElse(ZERO)))
                                            .totalOptionPriceDisc(String.valueOf(additionalOptionPriceDiscounted))
                                            .grossPrice(String.valueOf(grossPrice))
                                            .netPrice(String.valueOf(ofNullable(
                                                          masterData.getConfiguration())
                                                          .map(Configuration::getContractPrice)
                                                          .map(PriceUtils::roundToHundredths)
                                                          .orElse(ZERO)))
                                            .totalExtrasPrice(String.valueOf(
                                                          ofNullable(totalExtrasPrice)
                                                          	  .map(PriceUtils::roundToHundredths)	
                                                              .orElse(ZERO)))
                                            .totalVehiclePriceDiscInclExtras(String.valueOf(
                                                          ofNullable(
                                                              totalVehiclePriceDiscInclExtras)
                                                              .map(PriceUtils::roundToHundredths)	 
                                                              .orElse(ZERO)))
                                            .deltaWeight(ofNullable(
                                                          masterData.getConfiguration())
                                                          .map(
                                                              Configuration::getDeltaWeight)
                                                          .map(dw -> dw.getAmount()
                                                                     + SPACE
                                                                     + dw.getUnit())
                                                          .orElse(BLANK)
                                                      )
                                            .standardEquipment(getCodes(standardCodes, regex))
                                            .standardEquipmentCodeDescription(getCodeDescriptions(standardCodes, regex))
                                            .standardEquipmentPrice(getPrice(standardCodes))
                                            .optionalEquipment(getCodes(optionalCodes, regex))
                                            .optionalEquipmentCodeDescription(getCodeDescriptions(optionalCodes, regex))
                                            .optionalEquipmentPrice(getPrice(optionalCodes))
                                            .mandatoryCodes(getCodes(mandatoryCodes, regex))
                                            .mandatoryCodesCodeDescription(getCodeDescriptions(mandatoryCodes, regex))
                                            .mandatoryCodesPrice(getPrice(mandatoryCodes))
                                            .invalidCodes(getCodes(invalidCodes, regex))
                                            .invalidCodesCodeDescription(getCodeDescriptions(invalidCodes, regex))
                                            .invalidCodesPrice(getPrice(invalidCodes))
                                            .validFrom(ofNullable(
                                                          masterData.getValidFrom())
                                                          .map(
                                                              DD_MM_YYYY_DTF::format)
                                                          .orElse(BLANK))
                                            .validTo(ofNullable(
                                                          masterData.getValidTo())
                                                          .map(DD_MM_YYYY_DTF::format)
                                                          .orElse(BLANK))
                                            .testStatus(masterData.getIsValid() == null
                                                          ? NOT_TESTED
                                                          : (masterData.getIsValid()
                                                              ? OmConstants.SUCCESSFUL
                                                              : OmConstants.UNSUCCESSFUL))
                                            .testStatusPerformedFor(
                                                          masterData.getIsValid() == null
                                                              ? BLANK
                                                              : ofNullable(
                                                                  masterData.getBuildabilityCheckDate())
                                                                  .map(DD_MM_YYYY_DTF::format)
                                                                  .orElse(BLANK))
                                            .status(isUK ? masterData.getForceHidden() || masterData.isHidden() ?
		                                                          DEACTIVATED :
		                                                          ACTIVATED
                                                          : masterData.isHidden() ?
                                                                  DEACTIVATED :
                                                                  ACTIVATED)
                                            .build();
  }

  private static double calculateAdditionalOptionsPrice(List<SelectableOptionCodeDto> options) {
    return options.stream()
                  .filter(SelectableOptionCodeDto::getSelected)
                  .mapToDouble(e -> e.getPriceInformation()
                                     .getNetPrice())
                  .sum();
  }

  private static double calculateAdditionalOptionsPriceDiscounted(
      List<SelectableOptionCodeDto> options, double discountEquipment) {
    return options.stream()
                  .filter(SelectableOptionCodeDto::getSelected)
                  .filter(e -> !DEALER_FITTED_OPTIONS.equals(e.getComponentType()))
                  .mapToDouble(e -> {
                    if (e.getRebatable() != null && e.getRebatable()) {
                      return e.getPriceInformation()
                              .getNetPrice() * (1 - discountEquipment / 100);
                    } else {
                      return e.getPriceInformation()
                              .getNetPrice();
                    }
                  })
                  .sum();
  }

  private static Double calculateGrossPrice(Double basePrice, double additionalOptionsPrice) {
    return basePrice + additionalOptionsPrice;
  }

  @Override
  public Object[] getContent() {
    return new Object[]{
        portfolioId,
        range,
        baumuster,
        nst,
        portfolioModelName,
        typeRestriction,
        baseVehiclePriceNonDisc,
        baseVehicleDiscount,
        baseVehiclePriceDisc,
        totalOptionPriceNonDisc,
        optionDiscount,
        totalOptionPriceDisc,
        grossPrice,
        netPrice,
        totalExtrasPrice,
        totalVehiclePriceDiscInclExtras,
        deltaWeight,
        standardEquipment,
        standardEquipmentCodeDescription,
        standardEquipmentPrice,
        optionalEquipment,
        optionalEquipmentCodeDescription,
        optionalEquipmentPrice,
        mandatoryCodes,
        mandatoryCodesCodeDescription,
        mandatoryCodesPrice,
        invalidCodes,
        invalidCodesCodeDescription,
        invalidCodesPrice,
        validFrom,
        validTo,
        testStatus,
        testStatusPerformedFor,
        status
    };
  }

}