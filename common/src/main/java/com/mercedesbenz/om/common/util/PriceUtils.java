package com.mercedesbenz.om.common.util;

import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_CURRENCY;
import static com.mercedesbenz.om.common.util.OmConstants.DELIVERY_COSTS;
import static com.mercedesbenz.om.common.util.OmConstants.PRICE_UTILS_PATTERN;
import static com.mercedesbenz.om.common.util.OmConstants.THOUSAND_SEPERATOR_FORMAT;
import static java.util.Objects.nonNull;
import static java.util.Optional.ofNullable;
import static org.apache.commons.lang3.StringUtils.SPACE;
import static org.apache.commons.lang3.StringUtils.isEmpty;
import static org.apache.poi.util.StringUtil.isBlank;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;
import java.util.Optional;

import com.mercedesbenz.om.common.dto.CostsDiscounts;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;

public class PriceUtils {

  private static final String DOT = ".";
  private static final String COMMA = ",";

  public static String formatToGerman(Double price, String currency) {
    return String.format(PRICE_UTILS_PATTERN, price)
                 .replace(DOT, COMMA) +
           SPACE + ofNullable(currency)
               .orElse(DEFAULT_CURRENCY);
  }

  public static String formatToGermanWithThousandsSeparator(final Double price,
      final String currency) {
    return formatToGerman(price) + SPACE + currency;
  }

  public static double roundToHundredths(double value) {
    return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP)
                                .doubleValue();
  }

  public static String formatToGerman(final BigDecimal price) {
    var symbols = new DecimalFormatSymbols(Locale.GERMANY);
    var format = new DecimalFormat(THOUSAND_SEPERATOR_FORMAT, symbols);
    return format.format(ofNullable(price).orElse(BigDecimal.ZERO));
  }

  public static String formatToGerman(final Double price) {
    var symbols = new DecimalFormatSymbols(Locale.GERMANY);
    var format = new DecimalFormat(THOUSAND_SEPERATOR_FORMAT, symbols);
    return format.format(ofNullable(price).orElse(OmConstants.ZERO));
  }

  public static String formatToGerman(final String price) {
    var symbols = new DecimalFormatSymbols(Locale.GERMANY);
    var format = new DecimalFormat(THOUSAND_SEPERATOR_FORMAT, symbols);
    return format.format(!isEmpty(price) ? Double.parseDouble(price) : 0.0D);
  }

  public static String formatToUKWithThousandsSeparator(final Double price, final String currency) {
    return formatToUK(price) + SPACE + currency;
  }

  public static String formatToUK(final Double price) {
    var symbols = new DecimalFormatSymbols(Locale.UK);
    var format = new DecimalFormat(THOUSAND_SEPERATOR_FORMAT, symbols);
    return format.format(ofNullable(price).orElse(OmConstants.ZERO));
  }

  public static String formatToUK(final BigDecimal price) {
    var symbols = new DecimalFormatSymbols(Locale.UK);
    var format = new DecimalFormat(THOUSAND_SEPERATOR_FORMAT, symbols);
    return format.format(ofNullable(price).orElse(BigDecimal.ZERO));
  }

  public static double roundToUK(double price) {
    long integralPart = (long) price;
    double decimalPart = price - integralPart;

    if (decimalPart >= 0.50) {
      integralPart++;
    }

    return integralPart + 0.00;
  }
  
	public static void setNetVehiclePriceAndTransportationCost(Order order,CostsDiscounts costsDiscount) {
		Brand brand = order.getBrand();
		var isSpain = brand.isOrganizationLevelEs();
		if (isSpain) {
			var options = order.getVehicleConfiguration().getVehicleConfigurationEquipments().stream()
					.filter(option -> Optional.ofNullable(option.getSelected()).orElse(false)).toList();
			BigDecimal baseVehiclePrice = order.getBaseVehiclePrice();
			var baseVehiclePriceDiscount = SalesOrderUtils.calculateBaseVehiclePriceDiscount(options,
					baseVehiclePrice.doubleValue(), order.getDiscountBaseVehicle());

			var totalOptionsPriceDiscount = SalesOrderUtils.calculateTotalOptionPriceDiscount(options,
					order.getDiscountEquipment());

			order.setNetVehiclePrice(calculateNetVehiclePrice(baseVehiclePriceDiscount, totalOptionsPriceDiscount));
            order.setTransportationCost(calculateTransportationCost(costsDiscount));
		}
	}

    public static double parseGerman(String value) {
        if (isBlank(value)) return 0.0;
        try {
            NumberFormat germanFormat = NumberFormat.getInstance(Locale.GERMANY);
            return germanFormat.parse(value).doubleValue();
        } catch (ParseException e) {
            return 0.0;
        }
    }
    
	private static Double calculateTransportationCost(CostsDiscounts costsDiscount) {
		if (nonNull(costsDiscount) && nonNull(costsDiscount.getCostbucket()) && !costsDiscount.getCostbucket().isEmpty()) {
			return costsDiscount.getCostbucket().stream().filter(e -> nonNull(e.getStandardAmount()) && DELIVERY_COSTS.equals(e.getStandardTitle())) 
					.mapToDouble(c -> c.getStandardAmount()).sum();
		}
		return null;
	}
	
	private static BigDecimal calculateNetVehiclePrice(double baseVehiclePriceDiscount,double totalOptionsPriceDiscount) {
		Double totalVehiclePriceDiscount = SalesOrderUtils.calculateTotalVehiclePriceDiscount(baseVehiclePriceDiscount,
				totalOptionsPriceDiscount);
		return BigDecimal.valueOf(PriceUtils.roundToHundredths(totalVehiclePriceDiscount));

	}

}
