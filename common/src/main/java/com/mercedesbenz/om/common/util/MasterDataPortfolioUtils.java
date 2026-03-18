package com.mercedesbenz.om.common.util;

import static com.mercedesbenz.om.common.util.OmConstants.DEALER_FITTED_OPTIONS;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static java.util.Objects.nonNull;
import static java.util.function.Predicate.not;
import static org.apache.poi.util.StringUtil.isBlank;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.request.LineItems;
import com.mercedesbenz.om.common.entity.MasterData;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MasterDataPortfolioUtils {

	public static double calculateTotalOptionPrice(List<SelectableOptionCodeDto> options) {
		return options.stream()
                .filter(code -> nonNull(code.getSelected()))
                .filter(SelectableOptionCodeDto::getSelected)
                .map(SelectableOptionCodeDto::getPriceInformation)
                .filter(Objects::nonNull)
                .filter(pi -> nonNull(pi.getNetPrice()))
                .mapToDouble(PriceInformationDto::getNetPrice)
                .sum();
	}

	public static double calculateBaseVehiclePriceDiscount(List<SelectableOptionCodeDto> options, Double basePrice,
			Double disCountBaseVehicle) {
		var result = basePrice - options.stream()
								  .filter(code -> nonNull(code.getSelected()))
								  .filter(SelectableOptionCodeDto::getSelected)
								  .filter(option -> option.getLegacyCodeType() == null || option.getLegacyCodeType().isBlank())
								  .mapToDouble(e -> e.getPriceInformation().getNetPrice())
								  .filter(price -> price < 0)
								  .map(Math::abs)
								  .sum();
				
		return result * (1 - Optional.ofNullable(disCountBaseVehicle).orElse(ZERO) / 100);
	}

	public static double calculateTotalOptionsPriceDiscount(List<SelectableOptionCodeDto> options, Double discountEquipment) {
		var sumofRebatableCodes = options.stream()
										.filter(code -> nonNull(code.getSelected()))
										.filter(SelectableOptionCodeDto::getSelected)
										.filter(e -> !DEALER_FITTED_OPTIONS.equals(e.getComponentType()))
										.filter(code -> nonNull(code.getRebatable()))
										.filter(SelectableOptionCodeDto::getRebatable)
										.mapToDouble(e -> e.getPriceInformation().getNetPrice())
										.filter(price -> price > 0)
										.sum();

		var sumofNonRebatableCodes = options.stream()
											.filter(code -> nonNull(code.getSelected()))
											.filter(SelectableOptionCodeDto::getSelected)
											.filter(e -> !DEALER_FITTED_OPTIONS.equals(e.getComponentType()))
											.filter(code -> nonNull(code.getRebatable()))
											.filter(not(SelectableOptionCodeDto::getRebatable))
											.filter(e -> !((e.getLegacyCodeType() == null
													|| e.getLegacyCodeType().isBlank()) && e.getPriceInformation().getNetPrice() < 0))
											.mapToDouble(e -> e.getPriceInformation().getNetPrice())
											.sum();

		return sumofRebatableCodes * (1 - Optional.ofNullable(discountEquipment).orElse(ZERO) / 100 ) + sumofNonRebatableCodes;
	}

	/*** calculates: grossPrice aka totalVehiclePrice */
	public static Double calculateGrossPrice(Double basePrice, double additionalOptionsPrice) {
		return basePrice + additionalOptionsPrice;
	}
	
	public static Double calculateTotalVehiclePriceDiscount(Double baseVehiclePriceDiscount, Double totalOptionPriceDiscount) {
		return baseVehiclePriceDiscount + totalOptionPriceDiscount;
	}

	public static void updateAuditFieldsForOptionalCodeJob(boolean oldOptionalCodeUpdateFlag, MasterData portfolio){
		if(oldOptionalCodeUpdateFlag != portfolio.isOptionalCodeUpdate())
		{
			portfolio.setLastModifiedBy("SYSTEM");
			portfolio.setLastModifiedDate(ZonedDateTime.now());
		}
	}
	
	public static Double getAdditionalCost(LineItems lineItems) {
		Double additionalCost = 0D;
		if (!isBlank(lineItems.getLineItem1())) {
			additionalCost += PriceUtils.parseGerman(lineItems.getLineItem1NonDiscPrice());
		}
		if (!isBlank(lineItems.getLineItem2())) {
			additionalCost += PriceUtils.parseGerman(lineItems.getLineItem2NonDiscPrice());
		}
		return additionalCost;
	}
	
	public static Double getTotalVehiclePriceDiscInclAdditionalCost(double additionalCost, double totalvehiclePriceDiscount) {
		return additionalCost + totalvehiclePriceDiscount  ;
	}
}
