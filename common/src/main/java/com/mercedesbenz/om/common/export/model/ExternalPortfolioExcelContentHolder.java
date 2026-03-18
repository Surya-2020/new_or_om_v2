package com.mercedesbenz.om.common.export.model;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.util.ExportUtils.*;
import static com.mercedesbenz.om.common.util.ExportUtils.getPrice;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.COMMA;
import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;
import static com.mercedesbenz.om.common.util.OmConstants.DEALER_FITTED_OPTIONS;
import static com.mercedesbenz.om.common.util.OmConstants.OPTION_CODE_TO_IGNORE;
import static com.mercedesbenz.om.common.util.OmConstants.PLUS;
import static com.mercedesbenz.om.common.util.OmConstants.SPACE;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static com.mercedesbenz.om.common.util.PriceUtils.formatToGerman;
import static com.mercedesbenz.om.common.util.PriceUtils.formatToUK;
import static com.mercedesbenz.om.common.util.PriceUtils.roundToUK;
import static java.lang.String.join;
import static java.util.Objects.nonNull;
import static java.util.Optional.ofNullable;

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
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class ExternalPortfolioExcelContentHolder extends BaseContentHolder {

  private String portfolioId;
  private String range;
  private String baumuster;
  private String nst;
  private String portfolioModelName;
  private String typeRestriction;
  private Double baseVehiclePriceNonDisc;
  private Double baseVehicleDiscount;
  private Double baseVehiclePriceDisc;
  private Double totalOptionPriceNonDisc;
  private Double optionDiscount;
  private Double totalOptionPriceDisc;
  private Double grossPrice;
  private Double netPrice;
  private Double totalExtrasPrice;
  private Double totalVehiclePriceDiscInclExtras;
  private String deltaWeight;
  private String selectedEquipment;
  private String selectedEquipmentCodeDescription;
  private String selectedEquipmentPrice;
  private String optionalEquipment;
  private String optionalEquipmentCodeDescription;
  private String optionalEquipmentPrice;
  private String validFrom;
  private String validTo;
  private String status;

  public static ExternalPortfolioExcelContentHolder fromMasterData(MasterData masterData,
      String fileType) {
    var brand = masterData.getBrand();
    var isUK = brand.isUK();

    var additionalOptionsPrice = Optional.ofNullable(isUK ? masterData.getLocalPrice().getTotalOptionsCost()
    														: MasterDataPortfolioUtils.calculateTotalOptionPrice(masterData.getConfiguration().getOptions()))
										.map(PriceUtils::roundToHundredths)
										.orElse(ZERO);
    
    var additionalOptionPriceDiscounted = Optional.ofNullable(MasterDataPortfolioUtils.calculateTotalOptionsPriceDiscount(
										    		masterData.getConfiguration().getOptions(),
										    		Optional.ofNullable(masterData.getDiscountEquipment()).orElse(ZERO)))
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
      var selectedCodes = masterData.getConfiguration().getOptions()
              .stream()
              .filter(SelectableOptionCodeDto::getSelected)
              .filter(e -> !OPTION_CODE_TO_IGNORE.equals(e.getCodeType()))
              .sorted(Comparator.comparing(SelectableOptionCodeDto::getCode))
              .toList();
      var optionalCodes = masterData.getConfiguration().getOptions()
              .stream()
              .filter(option ->
                      !option.getSelected() && option.getValid()
              )
              .filter(e -> !OPTION_CODE_TO_IGNORE.equals(e.getCodeType()))
              .sorted(Comparator.comparing(SelectableOptionCodeDto::getCode))
              .toList();

    return ExternalPortfolioExcelContentHolder.builder()
                                            .portfolioId(
                                                          isUK ? masterData.getDealNumber()
                                                              : String.valueOf(
                                                                  masterData.getPortfolioId()))
                                            .range(masterData.getRange())
                                            .baumuster(masterData.getBaumuster())
                                            .nst(masterData.getNst())
                                            .portfolioModelName(
                                                          masterData.getCustomerModelName())
                                            .typeRestriction(join(PLUS,
                                                          masterData.getTypeRestrictions()))
                                            .baseVehiclePriceNonDisc(baseVehiclePriceNonDisc)
                                            .baseVehicleDiscount(masterData.getDiscountBaseVehicle())
                                            .baseVehiclePriceDisc(baseVehiclePriceDisc)
                                            .totalOptionPriceNonDisc(additionalOptionsPrice)
                                            .optionDiscount(masterData.getDiscountEquipment())
                                            .totalOptionPriceDisc(additionalOptionPriceDiscounted)
                                            .grossPrice(grossPrice)
                                            .netPrice(ofNullable(
                                                          masterData.getConfiguration())
                                                          .map(Configuration::getContractPrice)
                                                          .map(PriceUtils::roundToHundredths)
                                                          .orElse(OmConstants.ZERO))
                                            .totalExtrasPrice(
                                                          ofNullable(totalExtrasPrice)
                                                          	  .map(PriceUtils::roundToHundredths)
                                                              .orElse(ZERO))
                                            .totalVehiclePriceDiscInclExtras(
                                                          ofNullable(
                                                              totalVehiclePriceDiscInclExtras)
                                                          .map(PriceUtils::roundToHundredths)
                                                          .orElse(ZERO))
                                            .deltaWeight(ofNullable(
                                                          masterData.getConfiguration())
                                                          .map(
                                                              Configuration::getDeltaWeight)
                                                          .map(dw -> dw.getAmount()
                                                                     + SPACE
                                                                     + dw.getUnit())
                                                          .orElse(BLANK)
                                                      )
                                            .selectedEquipment(getCodes(selectedCodes, regex))
                                            .selectedEquipmentCodeDescription(getCodeDescriptions(selectedCodes, regex))
                                            .selectedEquipmentPrice(getPrice(selectedCodes))
                                            .optionalEquipment(getCodes(optionalCodes, regex))
                                            .optionalEquipmentCodeDescription(getCodeDescriptions(optionalCodes, regex))
                                            .optionalEquipmentPrice(getPrice(optionalCodes))
                                            .validFrom(ofNullable(
                                                          masterData.getValidFrom())
                                                          .map(
                                                              DD_MM_YYYY_DTF::format)
                                                          .orElse(OmConstants.BLANK))
                                            .validTo(ofNullable(
                                                          masterData.getValidTo())
                                                          .map(DD_MM_YYYY_DTF::format)
                                                          .orElse(OmConstants.BLANK))
                                            .status(isUK ? masterData.getForceHidden() || !(masterData.isActive())
                                                              || masterData.isHidden()
		                                                          ? OmConstants.DEACTIVATED
		                                                          : OmConstants.ACTIVATED
                                                         : !(masterData.isActive()) || masterData.isHidden()
			                                                     ? OmConstants.DEACTIVATED
			                                                     : OmConstants.ACTIVATED)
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
        selectedEquipment,
        selectedEquipmentCodeDescription,
        selectedEquipmentPrice,
        optionalEquipment,
        optionalEquipmentCodeDescription,
        optionalEquipmentPrice,
        validFrom,
        validTo,
        status
    };
  }

}
