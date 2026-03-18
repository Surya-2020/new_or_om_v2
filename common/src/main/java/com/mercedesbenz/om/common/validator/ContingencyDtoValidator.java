package com.mercedesbenz.om.common.validator;

import static com.mercedesbenz.om.common.util.OmConstants.YYYY_MM_DD_DTF;
import static java.time.LocalDate.parse;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;
import static org.apache.commons.lang3.StringUtils.isEmpty;
import static org.springframework.util.CollectionUtils.isEmpty;

import com.mercedesbenz.om.common.dto.contingency.ContingencyDto;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.stream.IntStream;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Component
public class ContingencyDtoValidator implements Validator {
  public static final String REQUIRED = "field.required";
  public static final String INVALID = "field.invalid";
  public static final String OPTIONS = "options[";

  @Override
  public boolean supports(Class<?> clazz) {
    return ContingencyDto.class.isAssignableFrom(clazz);
  }

  @Override
  public void validate(Object target, Errors errors) {
    ContingencyDto contingencyDto = (ContingencyDto) target;

    if (isEmpty(contingencyDto.getDealNumber())) {
      errors.rejectValue("dealNumber", REQUIRED,
          "Mandatory field 'deal_number' is missing.");
    }

    if (isEmpty(contingencyDto.getOptions())) {
      errors.rejectValue("options", REQUIRED,
          "Mandatory field 'options' is missing.");
    }

    if (isNull(contingencyDto.getLocalPrice()) || isNull(contingencyDto.getLocalPrice()
                                                                       .getTotalVehicleCostWithoutDiscount())) {
      errors.rejectValue("localPrice.totalVehicleCostWithoutDiscount", REQUIRED,
          "Mandatory field 'total_vehicle_cost_without_discount' is missing.");
    }

    if (isNull(contingencyDto.getLocalPrice()) || isNull(contingencyDto.getLocalPrice()
                                                                       .getTotalOptionsCost())) {
      errors.rejectValue("localPrice.totalOptionsCost", REQUIRED,
          "Mandatory field 'total_options_cost' is missing.");
    }

    if (isNull(contingencyDto.getLocalPrice()) || isNull(contingencyDto.getLocalPrice()
                                                                       .getTotalVehicleCostWithDiscount())) {
      errors.rejectValue("localPrice.totalVehicleCostWithDiscount", REQUIRED,
          "Mandatory field 'total_vehicle_cost_with_discount' is missing.");
    }

    if (isNotEmpty(contingencyDto.getOptions())) {
      IntStream.range(0, contingencyDto.getOptions()
                                       .size())
               .forEach(i -> {
                 var option = contingencyDto.getOptions()
                                            .get(i);
                 if (isNull(option.getPriceInformation())) {
                   errors.rejectValue(OPTIONS + i + "].priceInformation",
                       REQUIRED,
                       "Mandatory field 'options - priceInformation' is missing.");
                 }
                 if (isNull(option.getPriceInformation()) ||
                     isNull(option.getPriceInformation()
                                  .getNetPrice())
                 ) {
                   errors.rejectValue(OPTIONS + i + "].priceInformation.netPrice",
                       REQUIRED,
                       "Mandatory field 'options - priceInformation - netPrice' is missing.");
                 }
                 if (isNull(option.getPriceInformation()) ||
                     isNull(option.getPriceInformation()
                                  .getPrice())) {
                   errors.rejectValue(OPTIONS + i + "].priceInformation.price",
                       REQUIRED,
                       "Mandatory field 'options - priceInformation - price' is missing.");
                 }

                 if (isNull(option.getDiscount())) {
                   errors.rejectValue(OPTIONS + i + "].discount", REQUIRED,
                       "Mandatory field 'options - priceInformation - discount' is missing.");
                 }

               });
    }

    if (nonNull(contingencyDto.getBasePrice())) {
      if (nonNull(contingencyDto.getBasePrice()
                                .getNetPrice()) && contingencyDto.getBasePrice()
                                                                 .getNetPrice() < 0) {
        errors.rejectValue("basePrice.netPrice", INVALID,
            "Invalid value for 'basePrice - netPrice'.");
      }

      if (nonNull(contingencyDto.getBasePrice()
                                .getPrice()) && contingencyDto.getBasePrice()
                                                              .getPrice() < 0) {
        errors.rejectValue("basePrice.price", INVALID,
            "Invalid value for 'basePrice - price'.");
      }

      if (isEmpty(contingencyDto.getBasePrice()
                                .getCurrency())) {
        errors.rejectValue("basePrice.currency", INVALID,
            "Invalid value for 'basePrice - currency'.");
      }
    }

    if (nonNull(contingencyDto.getLocalPrice())) {
      if (isNull(contingencyDto.getLocalPrice()
                               .getTotalVehicleCostWithoutDiscount()) ||
          contingencyDto.getLocalPrice()
                        .getTotalVehicleCostWithoutDiscount() < 0) {
        errors.rejectValue("localPrice.totalVehicleCostWithoutDiscount", INVALID,
            "Invalid value for 'total_vehicle_cost_without_discount'.");
      }

      if (isNull(contingencyDto.getLocalPrice()
                               .getTotalOptionsCost())) {
        errors.rejectValue("localPrice.totalOptionsCost", INVALID,
            "Invalid value for 'total_options_cost'.");
      }

      if (isNull(contingencyDto.getLocalPrice()
                               .getTotalDealerFittedOptionsCost()) ||
          contingencyDto.getLocalPrice()
                        .getTotalDealerFittedOptionsCost() < 0) {
        errors.rejectValue("localPrice.totalDealerFittedOptionsCost", INVALID,
            "Invalid value for 'total_dealer_fitted_options_cost'.");
      }

      if (isNull(contingencyDto.getLocalPrice()
                               .getTotalGcApprovalNumbersCost()) ||
          contingencyDto.getLocalPrice()
                        .getTotalGcApprovalNumbersCost() < 0) {
        errors.rejectValue("localPrice.totalGcApprovalNumbersCost", INVALID,
            "Invalid value for 'total_gcApprovalNumbers_cost'.");
      }

      if (isNull(contingencyDto.getLocalPrice()
                               .getTotalVehicleCostWithDiscount()) ||
          contingencyDto.getLocalPrice()
                        .getTotalVehicleCostWithDiscount() < 0) {
        errors.rejectValue("localPrice.totalVehicleCostWithDiscount", INVALID,
            "Invalid value for 'total_vehicle_cost_with_discount'.");
      }

      if (isNull(contingencyDto.getLocalPrice()
                               .getTotalVehicleCostWithDiscountWithFittedOptions()) ||
          contingencyDto.getLocalPrice()
                        .getTotalVehicleCostWithDiscountWithFittedOptions() < 0) {
        errors.rejectValue("localPrice.totalVehicleCostWithDiscountWithFittedOptions",
            INVALID,
            "Invalid value for 'total_vehicle_cost_with_discount_with_fitted_options'.");
      }

      if (isNull(contingencyDto.getLocalPrice()
                               .getDiscount()) ||
          contingencyDto.getLocalPrice()
                        .getDiscount() < 0 ||
          contingencyDto.getLocalPrice()
                        .getDiscount() > 100) {
        errors.rejectValue("localPrice.discount",
            INVALID,
            "Invalid value for 'discount'.");
      }

      if (isEmpty(contingencyDto.getLocalPrice()
                                .getCurrency())) {
        errors.rejectValue("localPrice.currency", INVALID,
            "Invalid value for 'currency'.");
      }
    }

    if (!isValidDate(contingencyDto.getValidFromDateStr())) {
      errors.rejectValue("validFrom", INVALID,
          "Invalid value for 'validFrom'. It must be in the format 'yyyy-MM-dd'.");
    }

    if (!isValidDate(contingencyDto.getValidToDateStr())) {
      errors.rejectValue("validTo", INVALID,
          "Invalid value for 'validTo'. It must be in the format 'yyyy-MM-dd'.");
    }

    if (isValidDate(contingencyDto.getValidFrom()) &&
        isValidDate(contingencyDto.getValidTo())) {
      var validFrom = parse(contingencyDto.getValidFromDateStr(), YYYY_MM_DD_DTF);
      var validTo = parse(contingencyDto.getValidToDateStr(), YYYY_MM_DD_DTF);

      if (validFrom.isAfter(validTo)) {
        errors.rejectValue("validFrom", INVALID,
            "Invalid value for 'validFrom'. It must be before 'validTo'.");
      }

      if (validTo.isBefore(LocalDate.now())) {
        errors.rejectValue("validTo", INVALID,
            "Invalid value for 'validTo'. It must be a future date.");
      }
    }

    if (isNull(contingencyDto.getContext())) {
      errors.rejectValue("context", REQUIRED,
          "Mandatory field 'context' is missing.");
    }

    if (nonNull(contingencyDto.getContext())) {
      if (!isValidDate(contingencyDto.getContext()
                                     .getConfigurationDateStr())) {
        errors.rejectValue("context.configurationDate", INVALID,
            "Invalid value for 'context - configurationDate'. It must be in the format 'yyyy-MM-dd'.");
      }

      if (!isValidDate(contingencyDto.getContext()
                                     .getPricingDateStr())) {
        errors.rejectValue("context.pricingDate", INVALID,
            "Invalid value for 'context - pricingDate'. It must be in the format 'yyyy-MM-dd'.");
      }
    }

    if (isNull(contingencyDto.getCustomerInfo())) {
      errors.rejectValue("customerInfo", REQUIRED,
          "Mandatory field 'customerInfo' is missing.");
    }

    if (nonNull(contingencyDto.getCustomerInfo())) {
      if (isNull(contingencyDto.getCustomerInfo()
                               .getFleetAccountNo())) {
        errors.rejectValue("customerInfo.fleetAccountNo", INVALID,
            "Invalid value for 'customerInfo - fleetAccountNo'.");
      }
    }
  }


  private boolean isValidDate(String dateStr) {
    if (isEmpty(dateStr)) {
      return false;
    }

    try {
      parse(dateStr, YYYY_MM_DD_DTF);
      return true;
    } catch (DateTimeParseException e) {
      return false;
    }
  }
}
