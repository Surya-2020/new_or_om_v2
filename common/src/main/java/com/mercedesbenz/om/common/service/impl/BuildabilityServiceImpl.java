package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.DateUtils.isBetween;
import static com.mercedesbenz.om.common.util.OmConstants.*;
import static java.time.format.DateTimeFormatter.ISO_LOCAL_DATE;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.bbc.BuildabilityRequestDto;
import com.mercedesbenz.om.common.dto.bbc.ContractPartyDto;
import com.mercedesbenz.om.common.dto.bbc.HealingComponentDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.exception.BuildabilityCheckException;
import com.mercedesbenz.om.common.exception.ChangeRequestedDeliveryDateValidationException;
import com.mercedesbenz.om.common.exception.ColourCodeNotFoundValidationException;
import com.mercedesbenz.om.common.exception.ConfigurationNotFoundException;
import com.mercedesbenz.om.common.exception.ConflictedCodeValidationException;
import com.mercedesbenz.om.common.exception.DuplicateCodeValidationException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.exception.InvalidCodeFormatValidationException;
import com.mercedesbenz.om.common.exception.MissingMandatoryCodeValidationException;
import com.mercedesbenz.om.common.exception.PresentInvalidCodeValidationException;
import com.mercedesbenz.om.common.exception.PriceInformationValidationException;
import com.mercedesbenz.om.common.exception.RegularBadRequestException;
import com.mercedesbenz.om.common.exception.RemovedAddedCodeValidationException;
import com.mercedesbenz.om.common.exception.RequestedDeliveryDateValidationException;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.BuildabilityService;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.OrderRequestValidationService;
import com.mercedesbenz.om.common.service.PriceProtectionService;
import com.mercedesbenz.om.common.util.ConfigurationUtils;
import com.mercedesbenz.om.common.util.CustomerAuthorizationUtils;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.common.util.MarketUtils;
import com.mercedesbenz.om.common.util.MasterDataPortfolioUtils;
import com.mercedesbenz.om.common.util.ModelUtils;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.util.PriceUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class BuildabilityServiceImpl implements BuildabilityService {

  private final BrandService brandService;
  private final MasterDataService masterDataService;
  private final OrderRequestValidationService orderRequestValidationService;
  private final CcsService ccsService;
  private final CountryService countryService;
  private final PriceProtectionService priceProtectionService;
  private static final String PRICE_INCORRECT = "Price incorrect: ";
/***private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z0-9]* ?[A-Z0-9]*$");//don't remove*/
  private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z0-9]+( [A-Z0-9]+)?$");
  private static final String CODE_VALIDATION_FAILURE_MESSAGE = "Invalid code format for code: ";

  @Override
  public void check(List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments,
      double totalVehiclePrice, double baseVehiclePrice, double contractPrice,
      LocalDate requestedDeliveryDateFrom, String language,
      MasterData portfolio, double discountEquipment, double discountBaseVehicle, Brand brand,
      LocalDate pricingDate, boolean fallsInto, boolean ignoreRequestedDeliveryDate,
      String consumingMarket) {

    log.info("Buildability check started");
    portfolio.checkAvailability();
    log.info("Master data availability check completed");
    if (!ignoreRequestedDeliveryDate) {
      validateRequestedDeliveryDate(brand.getId(), portfolio.getRange(), requestedDeliveryDateFrom,
          portfolio.getValidFrom(), portfolio.getValidTo());
      log.info("Requested delivery date validation completed");
    }

    validateOptionCodes(vehicleConfigurationEquipments);
    log.info("Option codes validation completed");

    var mandatoryCodes = portfolio.getConfiguration()
                                  .getMandatoryCodes();
    var invalidCodes = portfolio.getConfiguration()
                                .getInvalidCodes();

    validateAgainstPortfolioCodes(vehicleConfigurationEquipments, mandatoryCodes, invalidCodes);
    log.info("Mandatory and Invalid codes validation completed");

    if (!ignoreRequestedDeliveryDate) {
      var requestedDeliveryDate = ISO_LOCAL_DATE.format(requestedDeliveryDateFrom);
      var formattedPricingDate = ISO_LOCAL_DATE.format(pricingDate);
      var baseCCSResponse = makeCCSCall(
          ModelUtils.getModels(portfolio.getBaumuster(), portfolio.getNst()),
          vehicleConfigurationEquipments,
          !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : MarketUtils.getMarket(language, consumingMarket, brand.getParsedTargetMarket()),
          fallsInto ? formattedPricingDate : requestedDeliveryDate,
          requestedDeliveryDate);
      log.info("CCS call successful");

      validateHealingInfo(baseCCSResponse, mandatoryCodes, invalidCodes);

      comparePrices(vehicleConfigurationEquipments, totalVehiclePrice, baseVehiclePrice,
        contractPrice,
        baseCCSResponse, discountEquipment, discountBaseVehicle);
    }
    log.info("Buildability check passed successfully");
  }

  @Override
  public void checkWithCustomerValidation(String customerNumber, BuildabilityRequestDto request) {
    CustomerAuthorizationUtils.validateCustomer(customerNumber,
        Optional.ofNullable(request.getVehicleContracts())
                .map(VehicleContracts::getContractParty)
                .map(ContractPartyDto::getContractPartyId)
                .orElseThrow(RuntimeException::new));
    log.info("Customer validation completed");
    var consumingCountry = countryService
        .findByCountryCode(Optional.ofNullable
            (request.getConsumingMarket()).orElse(DE_MARKET_CODE));
    var isoCountryCode = consumingCountry.getIsoCountryCode();
    log.info("Consuming Country ISO Code: {}", isoCountryCode);
    var brand = fetchBrandByCustomerNumber(request);
    LogUtil.setBrandIdTag(brand.getId());
    var portfolio = masterDataService.fetchPortfolioByPortfolioIdAndBrandId(
        request.getPortfolioId(), brand.getId());
    log.info("Master Data with id: {} is retrieved", portfolio.getId());
    LogUtil.setMasterDataIdTag(portfolio.getId());
    log.info("Configuration Date: {}", request.getVehicleContracts().getRequestedDeliveryDateFrom());
    var pricingDate = priceProtectionService.getPricingDate(brand, request.getVehicleContracts()
            .getRequestedDeliveryDateFrom(), LocalDate.now());
    log.info("Pricing Date: {}", pricingDate);
    check(request.getVehicleConfiguration()
                 .getVehicleConfigurationEquipments(),
        request.getTotalVehiclePrice(), request.getBaseVehiclePrice(),
        request.getVehicleContracts()
               .getContractPrice(),
        request.getVehicleContracts()
               .getRequestedDeliveryDateFrom(), request.getLanguage(),
        portfolio, portfolio.getDiscountEquipment(), portfolio.getDiscountBaseVehicle(), brand,
        pricingDate, true, false, isoCountryCode);
  }

  @Override
  public void validateRequestedDeliveryDate(long brandId, String range,
      LocalDate requestedDeliveryDate) {
    var timeSpan = orderRequestValidationService.getTimeSpan(brandId, range);
    log.info("Entering requested delivery date check: {}, with timeSpan: {}",
        requestedDeliveryDate, timeSpan);
    var leadTime = LocalDate.now()
                            .plusDays(timeSpan);
    if (!requestedDeliveryDate.isBefore(leadTime)) {
      return;
    }
    LogUtil.logEnd();
    throw new ChangeRequestedDeliveryDateValidationException(String.format(
        "Earliest available delivery date is %s. Change request.",
        DD_MM_YYYY_DTF.format(leadTime)));
  }

  private void validateRequestedDeliveryDate(long brandId, String range,
      LocalDate requestedDeliveryDate, LocalDate portfolioValidFrom,
      LocalDate portfolioValidTo) {
    var timeSpan = orderRequestValidationService.getTimeSpan(brandId, range);
    log.info("Entering BBKP Requested Delivery Date validation: {}, with timeSpan: {}",
        requestedDeliveryDate, timeSpan);
    var earliestRequestedDeliveryDate = LocalDate.now()
                                                 .plusDays(timeSpan);
    if (!requestedDeliveryDate.isBefore(earliestRequestedDeliveryDate)) {
      if (!isBetween(requestedDeliveryDate, portfolioValidFrom, portfolioValidTo)) {
        if (isBetween(earliestRequestedDeliveryDate, portfolioValidFrom, portfolioValidTo)) {
          throw new RequestedDeliveryDateValidationException(earliestRequestedDeliveryDate,
              portfolioValidTo);
        } else {
          throw new RequestedDeliveryDateValidationException(portfolioValidFrom, portfolioValidTo);
        }
      }
    } else {
        if (isBetween(earliestRequestedDeliveryDate, portfolioValidFrom, portfolioValidTo)) {
          throw new RequestedDeliveryDateValidationException(earliestRequestedDeliveryDate,
              portfolioValidTo);
        } else {
          throw new RequestedDeliveryDateValidationException(portfolioValidFrom, portfolioValidTo);
        }
    }
  }

  @Override
  public void validateAgainstPortfolioCodes(List<VehicleConfigurationEquipmentDto> requestOptions,
      Set<String> portfolioMandatoryCodes, Set<String> portfolioInvalidCodes) {
    var requestCodes = requestOptions.stream()
                                     .map(VehicleConfigurationEquipmentDto::getCode)
                                     .collect(Collectors.toSet());

    var missingMandatoryCodes = portfolioMandatoryCodes.stream()
                                                       .filter(code -> !requestCodes.contains(code))
                                                       .collect(Collectors.joining(", "));

    if (!missingMandatoryCodes.isEmpty()) {
      LogUtil.logEnd();
      throw new MissingMandatoryCodeValidationException(
          "Missing mandatory codes: [" + missingMandatoryCodes
              + "]", missingMandatoryCodes);
    }

    var invalidCodes =
        portfolioInvalidCodes.stream()
                             .filter(requestCodes::contains)
                             .collect(Collectors.joining(", "));

    if (!invalidCodes.isEmpty()) {
      LogUtil.logEnd();
      throw new PresentInvalidCodeValidationException(
          "The action is not possible due to invalid codes: [" + invalidCodes + "]", invalidCodes);
    }
  }

  private void validateOptionCodes(List<VehicleConfigurationEquipmentDto> vehicleOptions) {
    log.info("Entering option codes validation...");
    validateColorCode(vehicleOptions);
    validateCodesFormat(vehicleOptions);
    validateCodesUniqueness(vehicleOptions);
  }

  private void validateCodesUniqueness(List<VehicleConfigurationEquipmentDto> vehicleOptions) {
    var codeFrequency = vehicleOptions.stream()
                                      .collect(Collectors.groupingBy(
                                          VehicleConfigurationEquipmentDto::getCode,
                                          Collectors.counting()));

    var duplicateCodes = codeFrequency.entrySet()
                                      .stream()
                                      .filter(entry -> entry.getValue() > 1)
                                      .map(Map.Entry::getKey)
                                      .toList();

    if (!duplicateCodes.isEmpty()) {
      var duplicateCodeString = String.join(", ", duplicateCodes);
      LogUtil.logEnd();
      throw new DuplicateCodeValidationException(
          CHECK_FAILURE + "Following codes aren't unique: " + duplicateCodeString,
          duplicateCodeString);
    }
  }

  private void validateCodesFormat(List<VehicleConfigurationEquipmentDto> vehicleOptions) {
    vehicleOptions.stream()
                  .filter(
                      option -> option.getCode() == null || !CODE_PATTERN.matcher(option.getCode())
                                                                         .matches())
                  .findFirst()
                  .ifPresent(invalidOption -> {
                    LogUtil.logEnd();
                    throw new InvalidCodeFormatValidationException(
                        CHECK_FAILURE + CODE_VALIDATION_FAILURE_MESSAGE + invalidOption.getCode(),
                        invalidOption.getCode());
                  });
  }

  private void validateColorCode(List<VehicleConfigurationEquipmentDto> vehicleOptions) {
    log.info("Checking color option existence...");
    if (vehicleOptions.stream()
                      .noneMatch(e -> e.getCodeType()
                                       .equals(COLOUR_CODE_TYPE))) {
      LogUtil.logEnd();
      throw new ColourCodeNotFoundValidationException(
          CHECK_FAILURE + REQUEST_MISSING_COLOR_CODE);
    }
  }

  private Brand fetchBrandByCustomerNumber(BuildabilityRequestDto requestDto) {
    log.info("Fetching corresponding Brand entity from DB...");
    try {
      return brandService.findByCustomerNumber(
          requestDto
              .getVehicleContracts()
              .getContractParty()
              .getContractPartyId()
      );
    } catch (EntityNotFoundException e) {
      LogUtil.logEnd();
      throw new BuildabilityCheckException(CHECK_FAILURE + e.getMessage());
    }
  }

  private VehicleConfigDto makeCCSCall(String models,
      List<VehicleConfigurationEquipmentDto> equipments, String targetMarket,
      String pricingDate, String configurationDate) {
    log.info("Making BBKP CCS call...");
    var vehicleId = ConfigurationUtils.buildVehicleIdForVehicleConfigurationEquipment(models, targetMarket, equipments);

    try {
    	 return ccsService.getVehicleConfig(
    	    		vehicleId,           
    	            configurationDate,
    	            pricingDate
    	        );
    } catch (ConfigurationNotFoundException e) {
      log.info("BBKP CCS response: " + e.getMessage());
      var message =
          e.getMessage()
           .contains(UNKNOWN_STATUS_CODE) ? CHECK_FAILURE
                                            + UNKNOWN_ELEMENT_IN_VEHICLE_EQUIPMENTS_LIST
              : PORTFOLIO_MODEL_NOT_AVAILABLE_ON + configurationDate;
      LogUtil.logEnd();
      throw new RegularBadRequestException(message);
    }
  }

  private void validateHealingInfo(VehicleConfigDto baseCCSResponse, Set<String> mandatoryCodes,
      Set<String> invalidCodes) {
    var healingInfo = baseCCSResponse.getHealingInformation();
    log.info("Checking healingInformation...");
    if (healingInfo == null ||
        (isEmpty(healingInfo.getAddedComponents()) && isEmpty(
            healingInfo.getRemovedComponents()))) {
      return;
    }
    var addedOptions = Optional.ofNullable(healingInfo.getAddedComponents())
                               .filter(CollectionUtils::isNotEmpty)
                               .map(ac -> filterAndUpdateAddedOptions(ac, baseCCSResponse))
                               .orElse(Collections.emptyList());
    var removedOptions = Optional.ofNullable(healingInfo.getRemovedComponents())
                                 .orElse(Collections.emptyList());

    var conflictDetected = addedOptions.stream()
                                       .anyMatch(option -> invalidCodes.contains(option.getCode()))
        || removedOptions.stream()
                         .anyMatch(option -> mandatoryCodes.contains(option.getCode()));

    if (conflictDetected) {
      var conflictedCodes = new ArrayList<String>();
      addedOptions.stream()
                  .filter(option -> invalidCodes.contains(option.getCode()))
                  .map(option -> PLUS + option.getCode())
                  .forEach(conflictedCodes::add);
      removedOptions.stream()
                    .filter(option -> mandatoryCodes.contains(option.getCode()))
                    .map(option -> MINUS + option.getCode())
                    .forEach(conflictedCodes::add);
      var conflicted = String.join(", ", conflictedCodes);
      log.info("Conflicted codes: " + conflictedCodes);
      LogUtil.logEnd();
      throw new ConflictedCodeValidationException(CHECK_FAILURE + "[" + conflicted
          + "] not compatible with portfolio. Contact KAM.",
          conflicted);
    }

    if (!addedOptions.isEmpty() || !removedOptions.isEmpty()) {
      String message;
      if (!addedOptions.isEmpty() && !removedOptions.isEmpty()) {
        var addedMessage = generateMessageForOptions(addedOptions, PLUS);
        var removedMessage = generateMessageForOptions(removedOptions, MINUS);
        message = BBC_FAILURE + String.join(", ", addedMessage, removedMessage);
      } else if (!addedOptions.isEmpty()) {
        message = BBC_FAILURE + generateMessageForOptions(addedOptions, PLUS);
      } else {
        message = BBC_FAILURE + generateMessageForOptions(removedOptions, MINUS);
      }
      LogUtil.logEnd();
      throw new RemovedAddedCodeValidationException(message,
          generateMessageForOptions(removedOptions, MINUS),
          generateMessageForOptions(addedOptions, PLUS));
    }
  }

  private List<HealingComponentDto> filterAndUpdateAddedOptions(
      List<HealingComponentDto> addedOptions, VehicleConfigDto baseCCSResponse) {
    var ccsPriceMap = baseCCSResponse.getVehicleComponents()
                                     .stream()
                                     .filter(SelectableOptionCodeDto::isHealing)
                                     .collect(Collectors.toMap(SelectableOptionCodeDto::getCode,
                                         SelectableOptionCodeDto::getPriceInformation));
    return addedOptions
        .stream()
        .filter(option -> ccsPriceMap.containsKey(option.getCode()))
        .peek(option -> option.setPriceInformation(ccsPriceMap.get(option.getCode())))
        .collect(Collectors.toList());
  }

  private String generateMessageForOptions(List<HealingComponentDto> options, String action) {
    return options.stream()
                  .map(option -> {
                    var messageBuilder = new StringBuilder();
                    if (action.equals(PLUS) && option.getPriceInformation() != null) {
                      messageBuilder.append(action)
                                    .append(option.getCode())
                                    .append(" (")
                                    .append(PriceUtils.formatToGerman(option.getPriceInformation()
                                                                            .getNetPrice(),
                                        option.getPriceInformation()
                                              .getCurrency()))
                                    .append(")");
                    } else {
                      messageBuilder.append(action)
                                    .append(option.getCode());
                    }
                    return messageBuilder.toString();
                  })
                  .collect(Collectors.joining(", "));
  }

  private void comparePrices(List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments,
      double totalVehiclePrice, double baseVehiclePrice, double contractPrice,
      VehicleConfigDto baseCCSResponse, Double discountEquipment, Double discountBaseVehicle) {
    log.info("Comparing prices with the ones from CCS...");
    var errorElems = new ArrayList<String>();
    var ccsBaseVehiclePrice = baseCCSResponse.getBasePrice()
                                             .getNetPrice();

    if (baseVehiclePrice != ccsBaseVehiclePrice) {
      log.info("Base Vehicle Price " + baseVehiclePrice + " is not matching with CCS Base Vehicle Price " + ccsBaseVehiclePrice);
      errorElems.add(
          "Base Price (" + PriceUtils.formatToGerman(ccsBaseVehiclePrice)
              + ")");
    }

    var ccsTotalVehiclePrice = PriceUtils.roundToHundredths(
        calculateCcsTotalVehiclePrice(baseCCSResponse.getVehicleComponents(), ccsBaseVehiclePrice));

    if (!hasSlightTolerance(totalVehiclePrice, ccsTotalVehiclePrice)) {
      log.info("Total Vehicle Price " + totalVehiclePrice + " is not matching with CCS Total Vehicle Price " + ccsTotalVehiclePrice);
      errorElems.add(
          "Total Price (" + PriceUtils.formatToGerman(ccsTotalVehiclePrice)
              + ")");
    }

    var ccsContractPrice = PriceUtils.roundToHundredths(
        calculateCCSContractPrice(
            baseCCSResponse,
            Optional.ofNullable(discountEquipment)
                    .orElse(0.0),
            Optional.ofNullable(discountBaseVehicle)
                    .orElse(0.0)
        )
    );

    if (!hasSlightTolerance(contractPrice, ccsContractPrice)) {
      log.info("Contract Price " + contractPrice + " is not matching with CCS Contract Price " + ccsContractPrice);
      errorElems.add(
          "Total Price disc (" + PriceUtils.formatToGerman(ccsContractPrice) + ")");
    }

    var ccsPricesMap = baseCCSResponse
        .getVehicleComponents()
        .stream()
        .filter(e -> e.getHidden() == null || !e.getHidden())
        .collect(Collectors.toMap(SelectableOptionCodeDto::getCode,
            SelectableOptionCodeDto::getPriceInformation));

    for (VehicleConfigurationEquipmentDto equipment : vehicleConfigurationEquipments) {
      var currentCode = equipment.getCode();
      var isBwfpsCode = StringUtils.startsWith(currentCode,
          OmConstants.BWFPS_COLOUR_CODE_LEADING_CHARS);

      var processedCode =
          isBwfpsCode ? currentCode.substring(OmConstants.BWFPS_COLOUR_CODE_LEADING_CHARS.length())
              : currentCode;

      if (ccsPricesMap.containsKey(processedCode)) {
        if (!Objects.equals(equipment.getPriceInformation()
                                     .getNetPrice(),
            ccsPricesMap.get(processedCode)
                        .getNetPrice())) {
          log.info("Code: " + currentCode + " with Net Price: " + equipment.getPriceInformation().getNetPrice() +
                  " is not matching with CCS Net Price: " + ccsPricesMap.get(processedCode).getNetPrice());
          var priceInformation = ccsPricesMap.get(processedCode);
          errorElems.add(currentCode + " (" +
              PriceUtils.formatToGerman(priceInformation.getNetPrice())
              + ")");
        }
      }
    }

    if (!errorElems.isEmpty()) {
      var elements = String.join(", ", errorElems);
      LogUtil.logEnd();
      throw new PriceInformationValidationException(PRICE_INCORRECT + elements,
          elements);
    }
    log.info("Prices checked successfully");
  }

  private boolean hasSlightTolerance(Double price1, Double price2) {
    return Math.abs(price1 - price2) <= 0.1;
  }

  private double calculateCCSContractPrice(VehicleConfigDto baseCCSResponse,
      double discountEquipment, double discountBaseVehicle) {
	  
	var baseVehiclePriceDiscount = PriceUtils.roundToHundredths(MasterDataPortfolioUtils.calculateBaseVehiclePriceDiscount(
				  baseCCSResponse.getVehicleComponents(),
				  baseCCSResponse.getBasePrice().getNetPrice(), 
				  discountBaseVehicle));
	var totalOptionPriceDiscount = PriceUtils.roundToHundredths(MasterDataPortfolioUtils.calculateTotalOptionsPriceDiscount(
	    		baseCCSResponse.getVehicleComponents(), 
	    		discountEquipment));
		  
	return MasterDataPortfolioUtils.calculateTotalVehiclePriceDiscount(baseVehiclePriceDiscount, totalOptionPriceDiscount);
  }

  private double calculateCcsTotalVehiclePrice(List<SelectableOptionCodeDto> vehicleComponents,
      double basePrice) {
    return Double.sum(basePrice, vehicleComponents.stream()
                                                  .mapToDouble(e -> e.getPriceInformation()
                                                                     .getNetPrice())
                                                  .sum());
  }
}
