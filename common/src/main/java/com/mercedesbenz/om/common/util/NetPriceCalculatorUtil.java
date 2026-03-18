package com.mercedesbenz.om.common.util;

import static com.mercedesbenz.om.common.util.OmConstants.ZERO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static java.util.Objects.nonNull;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;

public class NetPriceCalculatorUtil {


    public static BigDecimal calculateWithFixedCheck(boolean isFixedPrice, Double baseVehiclePrice, Double baseVehicleDiscount, Double specialEquipmentDiscount, BigDecimal requestNetPrice, List<SelectableOptionCodeDto> options) {
        if (isFixedPrice) {
            return Optional.ofNullable(requestNetPrice).orElse(BigDecimal.ZERO);
        }
        var netPrice = calculateNetPrice(baseVehiclePrice, options, baseVehicleDiscount, specialEquipmentDiscount);        		
         return BigDecimal.valueOf(PriceUtils.roundToHundredths(netPrice));
    }
    
    
    public static Double calculateNetPrice(double baseVehiclePrice, List<SelectableOptionCodeDto> options,
			double baseVehicleDiscount, double specialEquipmentDiscount) {
    	 var baseVehiclePriceDiscount = MasterDataPortfolioUtils.calculateBaseVehiclePriceDiscount(options, baseVehiclePrice, baseVehicleDiscount);
         var totalOptionPriceDiscount = MasterDataPortfolioUtils.calculateTotalOptionsPriceDiscount(options, specialEquipmentDiscount);
         return MasterDataPortfolioUtils.calculateTotalVehiclePriceDiscount(baseVehiclePriceDiscount , totalOptionPriceDiscount);
	}

    /*** calculates: netPrice aka netVehiclePrice aka contractPrice */
    public static Double calculateNetPriceFromSelectables(Double basePrice,
                                                          List<SelectableOptionCodeDto> options,
                                                          Double discountBaseVehicle,
                                                          Double discountEquipment) {
        return Double.sum(basePrice * (1 - Optional.ofNullable(discountBaseVehicle).orElse(ZERO) / 100),
                options.stream()
                        .filter(SelectableOptionCodeDto::getSelected)
                        .mapToDouble(e -> {
                            if (e.getRebatable() != null && e.getRebatable()) {
                                return e.getPriceInformation().getNetPrice() * (1 - Optional.ofNullable(discountEquipment).orElse(ZERO) / 100);
                            } else {
                                return e.getPriceInformation().getNetPrice();
                            }
                        }).sum()
        );
    }

    public static Double calculateNetPriceFromSelectables(Double basePrice,
                                                          List<SelectableOptionCodeDto> options) {
        return Double.sum(basePrice,
                options.stream()
                        .filter(SelectableOptionCodeDto::getSelected)
                        .mapToDouble(e -> e.getPriceInformation().getNetPrice()).sum()
        );
    }


	public static Double calculateNetPriceFromOrder(Double basePrice,
			List<VehicleConfigurationEquipmentDto> options) {	
		  return Double.sum(basePrice,
	                options.stream()
	                        .filter(o-> nonNull(o.getPriceInformation()) && nonNull(o.getPriceInformation().getNetPrice()))
	                        .mapToDouble(e -> e.getPriceInformation().getNetPrice()).sum()
	        );
	}
}
