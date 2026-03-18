package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_LANGUAGE;
import static com.mercedesbenz.om.common.util.OmConstants.DE_MARKET_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.PLUS;

import com.mercedesbenz.om.common.dto.request.ApiV1AlternativesRequest;
import com.mercedesbenz.om.common.dto.response.ApiV1AlternativesResponseElem;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.exception.ConfigurationNotFoundException;
import com.mercedesbenz.om.common.exception.RegularBadRequestException;
import com.mercedesbenz.om.common.service.AlternativesService;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.BuildabilityService;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.util.ConfigurationUtils;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.common.util.MarketUtils;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlternativesServiceImpl implements
    AlternativesService {

  private final CcsService ccsService;
  private final BrandService brandService;
  private final MasterDataService masterDataService;
  private final BuildabilityService buildabilityService;
  private final CountryService countryService;

  @Override
  public List<ApiV1AlternativesResponseElem> alternatives(String customerNumber,
      ApiV1AlternativesRequest request) {
    var consumingCountry = countryService
        .findByCountryCode(Optional.ofNullable
            (request.getConsumingMarket()).orElse(DE_MARKET_CODE));
    var isoCountryCode = consumingCountry.getIsoCountryCode();
    log.info("Consuming Country ISO Code: {}", isoCountryCode);

    validateMandatoryFields(request);
    log.info("Mandatory Fields Validation Completed");

    var brand = brandService.findByCustomerNumber(customerNumber);
    log.info("Brand: {} is retrieved", brand.getName());
    LogUtil.setBrandIdTag(brand.getId());
    var portfolio = findPortfolioByPortfolioId(request, brand);
    log.info("Master Data with id: {} is retrieved", portfolio.getId());
    LogUtil.setMasterDataIdTag(portfolio.getId());
    var portfolioMandatoryCodes = portfolio.getConfiguration()
                                           .getMandatoryCodes();
    var portfolioInvalidCodes = portfolio.getConfiguration()
                                         .getInvalidCodes();

    portfolio.checkAvailability();
    log.info("Master Data availability check completed");
    buildabilityService.validateAgainstPortfolioCodes(
        request.getVehicleConfiguration()
               .getVehicleConfigurationEquipments(),
        portfolioMandatoryCodes, portfolioInvalidCodes);
    log.info("Mandatory and Invalid codes validation completed");

    var configurationDate = request.getVehicleContracts()
                                   .getRequestedDeliveryDateFrom()
                                   .toString();
    log.info("Configuration date: {}", configurationDate);

    try {
      var alternativeCCSResponse = ccsService.getAlternativesPublicApi(portfolio.getModel(),
          ConfigurationUtils.buildConfigurationId(
              request.getVehicleConfiguration()
                     .getVehicleConfigurationEquipments()),
          configurationDate, configurationDate,
          !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : MarketUtils.getMarket(DEFAULT_LANGUAGE, isoCountryCode, brand.getParsedTargetMarket()),
          PLUS.concat(
              ConfigurationUtils.buildConfigurationIdForConfigurator(request.getAddedCodes())));
      log.info("CCS Alternatives call completed");
      if (alternativeCCSResponse.isEmpty()) {
        LogUtil.logEnd();
        throw new RegularBadRequestException("CCS Response is empty. No alternatives found.");
      }

      var validAlternatives = alternativeCCSResponse.stream()
                                                    .filter(
                                                        alternative -> isValidAlternative(
                                                            alternative,
                                                            portfolioInvalidCodes,
                                                            portfolioMandatoryCodes))
                                                    .toList();
      log.info("{} valid alternatives returned", validAlternatives.size());

      if (validAlternatives.isEmpty()) {
        LogUtil.logEnd();
        throw new RegularBadRequestException(
            "Alternative(s) are not compatible with portfolio. Please contact your key account manager");
      }

      return validAlternatives;
    } catch (ConfigurationNotFoundException e) {
      log.info("Message from CCS: {}", e.getMessage());
      throw new RegularBadRequestException(
          String.format("This portfolio model is not available on %s", configurationDate));
    }
  }

  private boolean isValidAlternative(ApiV1AlternativesResponseElem alternative,
      Set<String> invalidCodes, Set<String> mandatoryCodes) {
    boolean hasInvalidAdded = alternative.getAddedComponents()
                                         .stream()
                                         .anyMatch(component -> invalidCodes.contains(
                                             component.getCode()));
    boolean hasMandatoryRemoved = alternative.getRemovedComponents()
                                             .stream()
                                             .anyMatch(component -> mandatoryCodes.contains(
                                                 component.getCode()));

    return !hasInvalidAdded && !hasMandatoryRemoved;
  }


  private MasterData findPortfolioByPortfolioId(ApiV1AlternativesRequest request, Brand brand) {
    var portfolio = masterDataService.findPortfolioByPortfolioId(request.getPortfolioId());
    if (!brand.getName()
              .equals(portfolio.getBrand()
                               .getName())) {
      throw new RegularBadRequestException(
          "Provided Portfolio id is not authorized for the calling client");
    }
    return portfolio;
  }

  private void validateMandatoryFields(ApiV1AlternativesRequest request) {
    if (request.getPortfolioId() == null) {
      throw new IllegalArgumentException("Missing parameter: Portfolio Id");
    }
    if (request.getVehicleContracts() == null
        || request.getVehicleContracts()
                  .getRequestedDeliveryDateFrom() == null) {
      throw new IllegalArgumentException("Missing parameter: requested delivery date");
    }
    if (request.getVehicleConfiguration() == null || CollectionUtils.isEmpty(
        request.getVehicleConfiguration()
               .getVehicleConfigurationEquipments())) {
      throw new IllegalArgumentException("Missing parameter: configuration");
    }
    if (request.getAddedCodes() == null || CollectionUtils.isEmpty(request.getAddedCodes())) {
      throw new IllegalArgumentException("Missing parameter: added codes");
    }
  }

}
