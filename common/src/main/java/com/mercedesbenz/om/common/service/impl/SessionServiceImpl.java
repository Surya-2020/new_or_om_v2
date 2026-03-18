package com.mercedesbenz.om.common.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.dto.SessionPriceProtectionDto;
import com.mercedesbenz.om.common.dto.bbc.HealingComponentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.*;
import com.mercedesbenz.om.common.dto.request.LineItems;
import com.mercedesbenz.om.common.dto.session.*;
import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.entity.enumerated.ConfigValidationStatus;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.exception.*;
import com.mercedesbenz.om.common.repository.BulkOrderDetailsRepository;
import com.mercedesbenz.om.common.repository.CustomerInfoRepository;
import com.mercedesbenz.om.common.repository.SessionRepository;
import com.mercedesbenz.om.common.repository.TransportationCostRepository;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.*;
import com.mercedesbenz.om.common.util.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.mercedesbenz.om.common.dto.session.SessionOptionType.ADDED;
import static com.mercedesbenz.om.common.dto.session.SessionView.from;
import static com.mercedesbenz.om.common.util.MarketUtils.getMarket;
import static com.mercedesbenz.om.common.util.OmConstants.*;
import static java.util.Comparator.comparing;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.Optional.ofNullable;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;
import static org.apache.commons.lang3.StringUtils.startsWithIgnoreCase;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionServiceImpl implements SessionService {

  private final CcsService ccsService;
  private final BrandService brandService;
  private final CountryService countryService;
  private final MasterDataService masterDataService;
  private final PriceProtectionService priceProtectionService;
  private final ConfigurationService configurationService;
  private final DeliveryLocationService deliveryLocationService;
  private final OrderRequestValidationService orderRequestValidationService;
  private final SessionRepository repository;
  private final BulkOrderDetailsRepository bulkOrderDetailsRepository;
  private final ObjectMapper mapper;
  private final ApplicationContextUtil applicationContextUtil;
  private final SessionFactory sessionFactory;
  private final AuthorityHelper authorityHelper;
  private final CustomerInfoRepository customerInfoRepository;
  private final TransportationCostRepository transportationCostRepository;

  @Override
  public long init(long brandId, SessionRequest request) {
    StopWatch stopWatch = new StopWatch("Init Method");
    var brand = brandService.findById(brandId);
    var isSpain=brand.isOrganizationLevelEs();
    var portfolio = nonNull(request.getMasterDataId()) ?
        masterDataService.findById(request.getMasterDataId()) : null;

    var options = ofNullable(portfolio)
        .map(MasterData::getConfiguration)
        .map(Configuration::getOptions)
        .orElseGet(() ->
            this.getOptionsFromTechnicalConfig(request, brand, request.getRequestDeliveryDate()
                                                                      .toString()));

    var deltaWeight = ofNullable(portfolio)
        .map(MasterData::getConfiguration)
        .map(Configuration::getDeltaWeight)
        .orElse(WeightDto.builder()
                         .amount(OmConstants.ZERO)
                         .unit(OmConstants.KG)
                         .build());

    var country = countryService.findByCountryCode(request.getCountryList()
                                                          .stream()
                                                          .map(TargetCountry::getCountryCode)
                                                          .findFirst()
                                                          .orElseThrow(RuntimeException::new));

    var model = ModelUtils.getModels(request.getBaumuster(), request.getNst());
    var market = !brand.isOrganizationLevelDE() ? brand.getTargetMarket() :
              getMarket(
                      request.getLanguage(),
                      country.getIsoCountryCode(),
                      brand.getParsedTargetMarket()
              );
    var pricingDate = priceProtectionService.getPricingDate(brand, request.getRequestDeliveryDate(), LocalDate.now());
    var lineItems = ofNullable(portfolio)
                    .map(MasterData::getLineItems)
                    .orElse(null);
    stopWatch.start("CCS Call - Sales reference name");
    String salesReferenceName = nonNull(portfolio) ? portfolio.getSalesReferenceName() :
            ccsService.getBaseVehicleInformation(request.getRequestDeliveryDate().toString(), pricingDate.toString(), model, market).getName();
    stopWatch.stop();
    stopWatch.start("CCS Call - Initial");
    var initialConfiguration = ccsService.getTechnicalConfig(model, request.getRequestDeliveryDate().toString(), pricingDate.toString(), market);
    stopWatch.stop();
    log.info("CCS Calls timings : {}", stopWatch.prettyPrint());
    return repository.save(Session.builder()
                                  .configurationDate(request.getConfigurationDate())
                                  .pricingDate(isSpain ?  request.getConfigurationDate():null)                                  .salesReferenceName(salesReferenceName)
                                  .dataLanguage(request.getLanguage())
                                  .baumuster(request.getBaumuster())
                                  .nst(request.getNst())
                                  .typeRestrictions(request.getTypeRestrictions())
                                  .range(request.getRange())
                                  .targetCountry(request.getCountryList())
                                  .country(country)
                                  .active(ACTIVE)
                                  .requestDeliveryDate(request.getRequestDeliveryDate())
                                  .brand(brand)
                                  .options(options)
                                  .user(CustomerAuthorizationUtils.getCurrentUser())
                                  .origin(request.getOrigin()
                                                 .getId())
                                  .deltaWeight(deltaWeight)
                                  .masterData(portfolio)
                                  .vehicleId(initialConfiguration.getVehicleId())
                                  .basePrice(initialConfiguration.getBasePrice())
                                  .lineItems(lineItems)
                                  .build())
                     .getId();
  }

  @Override
  public long bulkSessionInit(SessionRequest request, BulkOrderDetails detail) {
    StatelessSession statelessSession = null;
    Transaction tx = null;
    try {
        statelessSession = sessionFactory.openStatelessSession();
        tx = statelessSession.beginTransaction();
        var brand = brandService.findById(detail.getBulkOrderMaster().getBrand().getId());
        var isUkBrand = brand.isOrganizationLevelUk();
        var portfolio = masterDataService.findById(detail.getMasterData().getId());
        var pricingDate = detail.getPricingDate();

        var configurationDate = isUkBrand ? portfolio.getConfigurationDate().toString()
                : request.getRequestDeliveryDate().toString();
        var uploadedCodes = new ArrayList<>(detail.getCodes());
        var bulkOrderConfig = uploadedCodes.stream().map(
                code -> (SelectableOptionCodeDto) SelectableOptionCodeDto.builder()
                        .code(code)
                        .codeType(ZERO_CODE_TYPE)
                        .selected(Boolean.TRUE)
                        .priceInformation(PriceInformationDto.builder()
                                .build())
                        .build()
        ).collect(Collectors.toList());
        
        bulkOrderConfig.add(SelectableOptionCodeDto.builder()
                .code(detail.getPaint())
                .codeType(COLOUR_CODE_TYPE)
                .selected(Boolean.TRUE)
                .priceInformation(PriceInformationDto.builder()
                        .build())
                .build());
      
		var deltaWeight = nonNull(detail.getDeltaWeight())
				? WeightDto.builder().amount(Double.valueOf(detail.getDeltaWeight())).unit(DEFAULT_WEIGHT).build()
				: portfolio.getConfiguration().getDeltaWeight();
        var country = detail.getCountry();

	        var session = Session.builder()
	                .configurationDate(request.getConfigurationDate())
	                .salesReferenceName(request.getSalesReferenceName())
	                .dataLanguage(request.getLanguage())
	                .baumuster(request.getBaumuster())
	                .nst(request.getNst())
	                .typeRestrictions(request.getTypeRestrictions())
	                .range(request.getRange())
	                .targetCountry(request.getCountryList())
	                .country(country)
	                .active(ACTIVE)
	                .requestDeliveryDate(request.getRequestDeliveryDate())
	                .brand(brand)
	                .user(CustomerAuthorizationUtils.getCurrentUser())
	                .origin(request.getOrigin().getId())
	                .deltaWeight(deltaWeight)
	                .masterData(portfolio)
	                .build();

	        session.setCreatedBy(authorityHelper.extractUser());
	        session.setLastModifiedBy(authorityHelper.extractUser());
	        session.setCreatedDate(ZonedDateTime.now());
	        session.setLastModifiedDate(ZonedDateTime.now());
	        
            var market = !brand.isOrganizationLevelDE() ? brand.getTargetMarket()
                    : getMarket(request.getLanguage(), country.getIsoCountryCode(),
                    brand.getParsedTargetMarket());
	        var baseVehicleInfo = fetchBaseVehicleInformation(request.getBaumuster(), request.getNst(),
	                market, configurationDate,
	                pricingDate.toString());
            var initialConfiguration = ccsService.getTechnicalConfig(ModelUtils.getModels(request.getBaumuster(), request.getNst())
                    , configurationDate, pricingDate.toString(), market);
            
           var options= this.getSelectablesConfigLongDescription( ModelUtils.getModels(portfolio.getBaumuster(), portfolio.getNst()), market,
                    SessionUtils.getConfigurationId(bulkOrderConfig), configurationDate, pricingDate.toString())
                .stream()
                .filter(o -> isApplicable(o, brand))
                .sorted(comparing(SelectableOptionCodeDto::getCode))
                .collect(Collectors.toList());
           
            session.setOptions(options);	
            setBaseAndNetPrice(session, portfolio, request, brand);
            session.setBaseVehicleInfo(baseVehicleInfo);
            session.setBasePrice(initialConfiguration.getBasePrice());
            session.setVehicleId(initialConfiguration.getVehicleId());
	        long id = (long) statelessSession.insert(session);
	        tx.commit();
	        return id;
	    }catch (Exception e){
	        log.error("Error when creating session for bulk order with detail id {}", detail.getId());
	        throw e;
	    }finally {
	        try {
	            if (statelessSession != null)
	                statelessSession.close();
	        }catch (Exception e)
	        {
	            log.error("Failed to close session", e);
	        }
	    }
	  }

  private SalesRefConfigurationDto fetchBaseVehicleInformation(String baumuster, String nst, String market,
                                                               String configurationDate, String pricingDate) {
		var models = ModelUtils.getModels(baumuster, nst);
		log.info("Fetching base vehicle information . . .");
		return ccsService.getBaseVehicleInformation(configurationDate, pricingDate, models, market);
	}


private void setBaseAndNetPrice(Session session, MasterData portfolio, SessionRequest request, Brand brand) {
		var market = getMarket(request.getLanguage(), session.getCountry().getIsoCountryCode(),
				brand.getParsedTargetMarket());
		var fixedPrice = portfolio.getFixedPrice();
		var pricingDate = priceProtectionService.getPricingDate(brand, session.getRequestDeliveryDate(),
				LocalDate.now());
		log.info("Fetch Base price information...");
		var initialConfiguration = ccsService.getTechnicalConfig(session.getModel(),
				request.getRequestDeliveryDate().toString(), pricingDate.toString(), market);
		var basePrice = initialConfiguration.getBasePrice();
		session.setBaseVehiclePrice(
				nonNull(basePrice) && nonNull(basePrice.getNetPrice()) ? basePrice.getNetPrice() : 0.0);
		var baseVehiclePriceDiscount = isNull(basePrice) || isNull(basePrice.getNetPrice()) ? 0.0: MasterDataPortfolioUtils.calculateBaseVehiclePriceDiscount(session.getOptions(),
				basePrice.getNetPrice(), portfolio.getDiscountBaseVehicle());
		var totalOptionPriceDiscount = MasterDataPortfolioUtils.calculateTotalOptionsPriceDiscount(session.getOptions(),
				portfolio.getDiscountEquipment());
		var totalvehiclePriceDiscount = MasterDataPortfolioUtils
				.calculateTotalVehiclePriceDiscount(baseVehiclePriceDiscount, totalOptionPriceDiscount);
		session.setNetVehiclePrice(Objects.nonNull(fixedPrice) ? fixedPrice.doubleValue() : totalvehiclePriceDiscount);

	}

private List<SelectableOptionCodeDto> getOptionsFromTechnicalConfig(SessionRequest request,
      Brand brand, String requestDeliveryDate) {
    var model = ModelUtils.getModels(request.getBaumuster(), request.getNst());
    var country = countryService.findByCountryCode(request.getCountryList()
                                                          .stream()
                                                          .map(TargetCountry::getCountryCode)
                                                          .findFirst()
                                                          .orElseThrow(RuntimeException::new));
    var market = !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(request.getLanguage(),
        country.getIsoCountryCode(),
        brand.getParsedTargetMarket());

    var pricingDate = priceProtectionService.getPricingDate(
        brand, request.getRequestDeliveryDate(), LocalDate.now()
    );

    var technicalInitialConfiguration = ccsService.getTechnicalConfig(model, requestDeliveryDate,
        pricingDate.toString(), market);
    var targetMarketSelectableConfiguration = ccsService.getSelectablesConfigLongDescription(market,
        technicalInitialConfiguration.getConfigurationId(), requestDeliveryDate,
        pricingDate.toString(), model);

    var options = ccsService.getOptionsWithSecondLevelAttr(targetMarketSelectableConfiguration);
    return options.stream() // TODO: 11/14/2023 Waiting for Anup's feedback on common nst_prefixes between SALES_TYPES and CONFIGURATOR
//                .filter(option -> StringUtils.isEmpty(option.getLegacyCodeType()) || brand.getNstPrefixes().contains(option.getFirstLegacyCodeTypeChar()))
                  .filter(o -> isApplicable(o, brand))
                  .toList();
  }

  @Override
  public SessionView retrieve(long id, Long portfolioId, String language, boolean buildability) {
    StopWatch stopWatch = new StopWatch("Retrieve Method");
    var session = findById(id);
    var brand = session.getBrand();
    var isUK = brand.isUK();

   
    var portfolio = nonNull(portfolioId) ? masterDataService.findById(portfolioId) : null;

    var configurationDate = session.getRequestDeliveryDate()
                                   .toString();

    var model = session.getModel();
    var market = !brand.isOrganizationLevelDE() ? brand.getTargetMarket() :
        getMarket(
            language,
            session.getCountry()
                   .getIsoCountryCode(),
            brand.getParsedTargetMarket()
        );

    var pricingDate = forInternalUserAndOnlineCode(session) ? session.getPricingDate() : priceProtectionService.getPricingDate(brand, session.getRequestDeliveryDate(),
        LocalDate.now());
    var sessionPriceProtectionDto = forInternalUserAndOnlineCode(session) ? SessionPriceProtectionDto.builder().pricingDate(String.valueOf(session.getPricingDate())).build() :
            priceProtectionService.getPriceProtectionDetails(brand, session.getRequestDeliveryDate(), LocalDate.now());
      var basePrice = session.isLoadedByOnlinecode() ? PriceInformationDto.builder()
              .currency(session.getCurrency())
              .netPrice(session.getBaseVehiclePrice())
              .build() : session.getBasePrice();

    stopWatch.start("CCS Call - Selectable");
    var enrichedOptions = (isUK) ?
        session.getOptions().stream().sorted(comparing(SelectableOptionCodeDto::getCode)).toList() :
        buildability ? this.getSelectablesConfigLongDescription(model, market,
                session.getConfigurationId(), configurationDate, pricingDate.toString())
            .stream()
            .filter(o -> isApplicable(o, brand))
            .sorted(comparing(SelectableOptionCodeDto::getCode))
            .collect(Collectors.toList()) : session.getOptions();
    stopWatch.stop();
    stopWatch.start("CCS Call - Buildability");
    var alternatives = buildabilityCheck(session.getId(), session.getConfigurationDate());
    stopWatch.stop();
    var deltaList = new ArrayList<SelectableOptionCodeDto>();
	if (!isUK && buildability) {
		SessionUtils.populateOptions(enrichedOptions, session.getOptions(), deltaList);
	}
	Double transportationCost =null;
	if (nonNull(portfolio) && nonNull(portfolio.getRange()) && brand.isOrganizationLevelEs()) {
		var transportCost = transportationCostRepository.findByRangeAndActiveTrue(portfolio.getRange());
		if (nonNull(transportCost)) {
			transportationCost = transportCost.getTransportationCost();
		}
	}
	session.setTransportationCost(transportationCost);
	
    var view = from(session, portfolio, alternatives, basePrice,
        enrichedOptions, sessionPriceProtectionDto, session.getSalesReferenceName(),
        applicationContextUtil.isExternalApp(), false,transportationCost);
    session.setNetVehiclePrice(view.getNetPriceValue());
    if (!isUK) {
      session.setBaseVehiclePrice(basePrice.getNetPrice());
      session.setNetVehiclePrice(view.getNetPriceValue());
      session.setAdditionalOptionsPrice(view.getAdditionalOptionsPriceValue());
      session.setTotalVehiclePrice(view.getGrossPriceValue());
      session.setDeltaOptions(deltaList);
      session.setOptions(enrichedOptions);
    } else {
      if (nonNull(portfolio)) {
        view.setPlannedVolume(portfolio.getPlannedVolume());
      }
    }
  
    if (isUK && nonNull(portfolio)) {
      portfolio.setForceHidden(isNotEmpty(alternatives.getAlternatives()));
      masterDataService.save(portfolio);
    }

    repository.save(session);
    log.info("CCS Calls timings : {}", stopWatch.prettyPrint());
    return view;
  }


@Override
  public OnlineCode retrieveOnlineCode(long id) {
    Session session = findById(id);
    OnlineCode onlineCode = ccsService.getOnlineCode(session.getVehicleId());
    session.setOnlineCode(onlineCode.getValue());
    repository.save(session);
    return onlineCode;
  }

  private List<SelectableOptionCodeDto> getSelectablesConfigLongDescription(String model,
      String market, String configurationId, String configurationDate, String pricingDate) {
    return ccsService.getOptionsWithSecondLevelAttr(
        ccsService.getSelectablesConfigLongDescription(market, configurationId, configurationDate,
            pricingDate, model));
  }

  @Override
  public SessionAlternatives alternatives(long id, SessionChangeOptions options) {
    var session = findById(id);
    var configurationId = session.getConfigurationId();
    log.info("Fetching alternatives for session id: {}, configuration id: {}, options: {}", id,
        configurationId, options);
    var configurationDate = session.getRequestDeliveryDate()
                                   .toString();
    var brand = session.getBrand();
    var pricingDate = forInternalUserAndOnlineCode(session) ? session.getPricingDate() : priceProtectionService.getPricingDate(brand, session.getRequestDeliveryDate(), LocalDate.now());
    var alternativeConfiguration = ccsService.getAlternatives(session.getModel(),
        configurationId, configurationDate, pricingDate.toString(),
        session.getMarket(), options.getComponentList());
    log.info("Retrieved alternatives from CCS: {}", alternativeConfiguration);

    var mandatoryCodes = session.getMandatoryCodes();
    var invalidCodes = session.getInvalidCodes();

    var alternatives = alternativeConfiguration.stream()
                                               .filter(alternative -> options.getOptions()
                                                                             .stream()
                                                                             .anyMatch(
                                                                                 option -> filterAlternatives(
                                                                                     ADDED
                                                                                     == option.getType()
                                                                                         ?
                                                                                         alternative.getAddedComponents()
                                                                                         :
                                                                                             alternative.getRemovedComponents(),
                                                                                     option))
                                               )
                                               .collect(Collectors.toList());

    if (hasConflicts(alternatives, mandatoryCodes, invalidCodes)) {
      handleConflicts(alternatives, mandatoryCodes, invalidCodes, session.getRequestDeliveryDate(),
          false);
    }

    return SessionAlternatives.builder()
                              .alternatives(alternatives)
                              .build();
  }

  @Override
  public SessionAlternatives buildabilityCheck(long id, LocalDate buildabilityDate) {
    var session = findById(id);
    var brand = session.getBrand();
    var isUkBrand = brand.isUK();
    var pricingDate = forInternalUserAndOnlineCode(session) ? session.getPricingDate() : priceProtectionService.getPricingDate(brand, buildabilityDate,
        LocalDate.now());
    log.info("Making validation CCS call for session with id: {}", id);
    var config = ccsService.getVehicleConfig(
            session.getVehicleId(ModelUtils.getModels(session.getBaumuster(), session.getNst()),
            		!brand.isOrganizationLevelDE() ? brand.getTargetMarket() :
                        getMarket(DEFAULT_LANGUAGE,
                            session.getCountry()
                                   .getIsoCountryCode(),
                            brand.getParsedTargetMarket())),
            buildabilityDate.toString(),
            pricingDate.toString()
            );

    if (!config.hasHealingInfo()) {
      return SessionAlternatives.builder()
                                .alternatives(Collections.emptyList())
                                .build();
    }

    var healingInfo = config.getHealingInformation();
    var currency = config.getBasePrice() != null ? config.getBasePrice()
                                                         .getCurrency() : null;
    var existingCodes = session.getCodes();
    var mandatoryCodes = session.getMandatoryCodes();
    var invalidCodes = session.getInvalidCodes();
    var hiddenCodes = config.getVehicleComponents()
                            .stream()
                            .filter(SelectableOptionCodeDto::getHidden)
                            .map(SelectableOptionCodeDto::getCode)
                            .toList();

    var addedComponents = healingInfo.getAddedComponents()
                                     .stream()
                                     .filter(e -> !hiddenCodes.contains(e.getCode()))
                                     .filter(f-> filterBulkOrderLegacyCode(f,session.getOrigin()))
                                     .map(e -> healingToSelectable(
                                         e, existingCodes,
                                         mandatoryCodes, invalidCodes, currency
                                     ))
                                     .collect(Collectors.toList());
    var removedComponents = healingInfo.getRemovedComponents()
                                       .stream()
                                       .filter(e -> !hiddenCodes.contains(e.getCode()))
                                       .filter(f-> filterBulkOrderLegacyCode(f,session.getOrigin()))
                                       .map(e -> healingToSelectable(
                                           e, existingCodes,
                                           mandatoryCodes, invalidCodes, currency
                                       ))
                                       .collect(Collectors.toList());
    if (addedComponents.isEmpty() && removedComponents.isEmpty()) {
      return SessionAlternatives.builder()
                                .alternatives(Collections.emptyList())
                                .build();
    }
    var alternatives = new ArrayList<>(
        Collections.singletonList(SessionAlternative.builder()
                                                    .addedComponents(addedComponents)
                                                    .removedComponents(removedComponents)
                                                    .build()));

    if (!isUkBrand && hasConflicts(alternatives, mandatoryCodes, invalidCodes)) {
      handleConflicts(alternatives, mandatoryCodes, invalidCodes, buildabilityDate, true);
    }
  
    return SessionAlternatives.builder()
                              .alternatives(updateComponentName(alternatives, session.getOptions()))
                              .build();
  }

  private boolean filterBulkOrderLegacyCode(HealingComponentDto code, int origin) {
	return origin==4 ? nonNull(code.getCodeType()) && !LEGACY_CODES.contains(code.getCodeType()) :true;
}


private List<SessionAlternative> updateComponentName(List<SessionAlternative> alternatives, List<SelectableOptionCodeDto> options) {
	  alternatives.forEach(alterNative -> alterNative.getRemovedComponents().stream()
			  	  .filter(removedComponent ->  removedComponent.getName() == null || removedComponent.getName().isBlank())
			  	  .forEach(removedComponent -> options.stream()
			  			  .filter(option -> option.getCode().equals(removedComponent.getCode())
			  					  && option.getCodeType().equals(removedComponent.getCodeType()))
			  			  .findFirst()
			  			  .ifPresent(option -> removedComponent.setName(option.getName())))
	  );
	  return alternatives;
  }

private boolean isApplicable(SelectableOptionCodeDto option, Brand brand) {
    if (option.getCode()
              .length() >= 4 &&
        ofNullable(option.getLegacyCodeType())
            .map(LEGACY_CODE_TYPES::contains)
            .orElse(false)) {
      return startsWithIgnoreCase(option.getCode(), brand.getNameFirstTypeChar());
    }
    return true;
  }

  private SelectableOptionCodeDto healingToSelectable(HealingComponentDto component,
      Set<String> existingCodes, Set<String> mandatoryCodes, Set<String> invalidCodes,
      String currency) {
    return SelectableOptionCodeDto.builder()
                                  .code(component.getCode())
                                  .name(component.getName())
                                  .id(component.getId())
                                  .codeType(component.getCodeType())
                                  .valid(invalidCodes.stream()
                                                     .noneMatch(e -> component.getCode()
                                                                              .equals(e)))
                                  .locked(mandatoryCodes.stream()
                                                        .anyMatch(e -> component.getCode()
                                                                                .equals(e)))
                                  .existing(existingCodes.stream()
                                                         .anyMatch(e -> component.getCode()
                                                                                  .equals(e)))
                                  .priceInformation(PriceInformationDto.builder()
                                                                       .currency(currency)
                                                                       .price(0d)
                                                                       .netPrice(0d)
                                                                       .build())
                                  .build();
  }

  private void handleConflicts(List<SessionAlternative> alternatives, Set<String> mandatoryCodes,
      Set<String> invalidCodes, LocalDate requestDeliveryDate, boolean isBuildability) {
    Set<String> conflictedMandatoryCodes = new HashSet<>();
    Set<String> conflictedInvalidCodes = new HashSet<>();

    alternatives.forEach(alternative -> {
      addConflictedCodes(alternative.getAddedComponents(), invalidCodes, conflictedInvalidCodes);
      addConflictedCodes(alternative.getRemovedComponents(), mandatoryCodes,
          conflictedMandatoryCodes);
    });

    if (!applicationContextUtil.isExternalApp() && isBuildability) {
      return;
    }

    alternatives.removeIf(alternative ->
        alternative.getAddedComponents()
                   .stream()
                   .anyMatch(o -> invalidCodes.contains(o.getCode())) ||
        alternative.getRemovedComponents()
                   .stream()
                   .anyMatch(o -> mandatoryCodes.contains(o.getCode())));

    if (isNotEmpty(alternatives)) {
      return;
    }

    if (isNotEmpty(conflictedMandatoryCodes)) {
      if (applicationContextUtil.isExternalApp()) {
        if (!isBuildability) {
          throw new BuildabilityCheckException(
              "The selected code cannot be applied to the current configuration due to the existing mandatory code(s) "
              + String.join(",", conflictedMandatoryCodes)
              + ". Please contact your key account manager");
        } else {
          var dtf = DateTimeFormatter.ofPattern(OmConstants.DD_MM_YYYY);
          throw new BuildabilityCheckException(
              MessageFormat.format(
                  "Portfolio Model is not buildable on the selected date {0}. Please contact your key account manager",
                  dtf.format(requestDeliveryDate)));
        }
      } else {
        throw new BuildabilityCheckException(
            "The selected code cannot be applied to the current configuration due to the existing mandatory code(s) "
            + String.join(",", conflictedMandatoryCodes));

      }
    }

    if (isNotEmpty(conflictedInvalidCodes)) {
      if (applicationContextUtil.isExternalApp()) {
        if (!isBuildability) {
          throw new BuildabilityCheckException(
              "The selected code cannot be applied to the current configuration due to existing invalid code(s). Please contact your key account manager");
        } else {
          var dtf = DateTimeFormatter.ofPattern(OmConstants.DD_MM_YYYY);
          throw new BuildabilityCheckException(
              MessageFormat.format(
                  "Portfolio Model is not buildable on the selected date {0}. Please contact your key account manager",
                  dtf.format(requestDeliveryDate)));
        }
      } else {
        throw new BuildabilityCheckException(
            "The selected code cannot be applied to the current configuration due to existing invalid code(s) "
            + String.join(",", conflictedInvalidCodes));
      }
    }
  }

  private void addConflictedCodes(List<SelectableOptionCodeDto> components, Set<String> codes,
      Set<String> conflictedCodes) {
    components.stream()
              .map(SelectableOptionCodeDto::getCode)
              .filter(codes::contains)
              .forEach(conflictedCodes::add);
  }

  private boolean hasConflicts(List<SessionAlternative> alternatives, Set<String> mandatoryCodes,
      Set<String> invalidCodes) {
    return alternatives.stream()
                       .anyMatch(alternative ->
                           hasConflict(alternative.getAddedComponents(), invalidCodes) ||
                           hasConflict(alternative.getRemovedComponents(), mandatoryCodes)
                       );
  }

  private boolean hasConflict(List<SelectableOptionCodeDto> components, Set<String> codes) {
    return components.stream()
                     .anyMatch(option -> codes.contains(option.getCode()));
  }

  @Override
  public Session findById(long sessionId) {
    return repository.findById(sessionId)
                     .orElseThrow(EntityNotFoundException::new);
  }

  @Override
  public long updateWeight(long id, WeightDto weight) {
    return repository.save(findById(id).toBuilder()
                                       .deltaWeight(weight)
                                       .build())
                     .getId();
  }

  @Override
  public long updateConfigurationId(long id, SessionAlternative alternative) {
    try {
      var session = findById(id);
      var brand = session.getBrand();
      List<SelectableOptionCodeDto> vehicleComponents = new ArrayList<>();
      log.info("Applying alternative to session id: {}, alternative: {}", id, alternative);

      if(SessionUtils.hasMissingOptions(session.getCodes(), alternative.getAddedComponents(), alternative.getRemovedComponents())) {
        vehicleComponents = ofNullable(session.getMasterData())
                .map(md -> {
                  var model = ModelUtils.getModels(session.getBaumuster(),
                          session.getNst());
                  var market = !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(session.getDataLanguage(),
                          session.getCountry()
                                  .getIsoCountryCode(),
                                  brand
                                  .getParsedTargetMarket());
                  var requestDeliveryDate = session.getConfigurationDate()
                          .toString();

                  var pricingDate = forInternalUserAndOnlineCode(session) ? session.getPricingDate() : priceProtectionService.getPricingDate(brand, session.getConfigurationDate(), LocalDate.now());
                  var initialConfiguration = ccsService.getTechnicalConfig(
                          model, requestDeliveryDate, pricingDate.toString(), market);
                  return ccsService.getOptionsWithSecondLevelAttr(ccsService.getSelectablesConfigLongDescription(
                          market, initialConfiguration.getConfigurationId(),
                          requestDeliveryDate, pricingDate.toString(), model));
                })
                .orElse(new ArrayList<>());
      }
      if (nonNull(session.getDeltaOptions()) && !session.getDeltaOptions().isEmpty()) {
   			session.setOptions(SessionUtils.removeDeltaOptions(session.getDeltaOptions(), session.getOptions()));
   		}
      // option set stays the same, only 'selected' attribute changes
      session.setOptionsSelected(true, ofNullable(alternative.getAddedComponents())
          .orElse(Collections.emptyList()), vehicleComponents, applicationContextUtil.isExternalApp());
      session.setOptionsSelected(false, ofNullable(alternative.getRemovedComponents())
          .orElse(Collections.emptyList()), vehicleComponents, applicationContextUtil.isExternalApp());

      var sessionId = repository.save(session).getId();
      setGreenStatus(sessionId);
      return sessionId;
    } catch (EntityNotFoundException exception) {
      throw new EntityNotFoundException(id);
    } catch (ConfigurationNotFoundException exception) {
      throw new RegularBadRequestException(
          "CCS call failed for session with id: " + id
      );
    } catch (Exception exception) {
      throw new RegularBadRequestException(
          "Error occurred while applying alternatives"
      );
    }
  }


  private boolean forInternalUserAndOnlineCode(Session session) {
      return !applicationContextUtil.isExternalApp() && nonNull(session.getOnlineCode());
  }

  public void setGreenStatus(Long sessionId) {
	    var optionalBulkOrderDetail = getBulkOrderDetailFromSessionId(sessionId);
	    if(optionalBulkOrderDetail.isPresent()) {
	      var detail = optionalBulkOrderDetail.get();
	      detail.setValidationStatus(ConfigValidationStatus.GREEN);
	      bulkOrderDetailsRepository.save(detail);
	    }
	  }

  public Optional<BulkOrderDetails> getBulkOrderDetailFromSessionId(Long sessionId) {
    return bulkOrderDetailsRepository.getBulkOrderDetailFromSessionId(sessionId);
  }

  @Override
  public long option(long id, SelectableOptionCodeDto option) {
    var session = findById(id);
    log.info("Applying to session id: {}, option: {}", id, option);
    session.updateOptionByCode(option);
    var saved = repository.save(session);
    return saved.getId();
  }

  @Override
  public long updatePossibleConfiguratorOptions(long id,
      String toggle,
      boolean activated,
      List<String> codes) {
    var session = findById(id);
    var options = session.getOptions()
                         .stream()
                         .peek(option -> {
                           if (codes.contains(option.getCode())) {
                             if (toggle.equals("locked")) {
                               option.setLocked(activated);
                             } else if (toggle.equals("valid")) {
                               option.setValid(!activated);
                             }
                           }
                         })
                         .toList();

    session.setOptions(options);
    repository.save(session);
    return id;
  }

  @Override
  @SneakyThrows
  public long patch(long id, String jsonNode) {
    JsonPatch patch = null;
    try{
       patch = JsonPatch.fromJson(new ObjectMapper().readTree(jsonNode));
    }catch(Exception e){
       log.error("Error while applying patch to session with id: {}, error: {}", id, e.getMessage());
       throw new RegularBadRequestException("Error parsing request");
    }
    var session = findById(id);
    var patched = patch.apply(mapper.convertValue(session, JsonNode.class));
    return repository.save(mapper.treeToValue(patched, Session.class))
                     .getId();
  }

  @Override
  @Transactional
  public MasterData createPortfolio(long id, Long portfolioId,
      PortfolioCreateOrEditRequest request) {
    var session = findById(id);
    var brand = session.getBrand();
    var exitingPortfolioModelWithValidityCount = masterDataService.getCountByPortfolioModelNameAndValidity(
        request.getPortfolioModelName(),
        request.getValidFrom(), request.getValidTo(), brand.getId(), ACTIVE);
    var exitingPortfolioModelWithValidityRangeCount = masterDataService.getCountByPortfolioModelNameAndValidityPeriod(
        request.getPortfolioModelName(),
        request.getValidFrom(), request.getValidTo(), brand.getId(), ACTIVE);

    if (exitingPortfolioModelWithValidityCount > 0) {
      log.error(
          "Portfolio is already exist with Portfolio Model Name and Validity and Count is : {}",
          exitingPortfolioModelWithValidityCount);
      throw new DuplicateValueException("Portfolio Model Name and Validity Period are not unique.");
    } else if (exitingPortfolioModelWithValidityRangeCount > 0) {
      log.error("Validity period for same Portfolio Model Name is overlapping and Count is : {}",
          exitingPortfolioModelWithValidityRangeCount);
      throw new DuplicateValueException(
          "Validity period for same Portfolio Model Name is overlapping.");
    }

    return ofNullable(portfolioId)
        .map(e -> this.fromExistingPortfolio(e, session, request))
        .orElseGet(() -> this.fromConfigurator(session, request));
  }

  private MasterData fromExistingPortfolio(long portfolioId, Session session,
      PortfolioCreateOrEditRequest request) {
    var masterData = masterDataService.findById(portfolioId);
    var configuration = masterData.getConfiguration();
    var brand = masterData.getBrand();
    var isSpain= brand.isOrganizationLevelEs();
    DeliveryLocation deliveryLocation = null;
	if (isSpain) {
	  var customerInfo = customerInfoRepository.findByBrandId(brand.getId());
	  if(isNull(customerInfo) || StringUtils.isBlank(customerInfo.getStockFlc())) {
		  throw new CustomerInfoNotFoundException(CUSTOMER_INFO_ERROR_MSG);
	  }else {
		  deliveryLocation= getDeliveryLocationForSpain(brand,customerInfo.getStockFlc());
	  }
	} else {
		deliveryLocation = deliveryLocationService
				.findByBaumusterAndBrandId(session.getBaumuster(), brand.getId());
	}


    var orderRequestValidation = orderRequestValidationService.findByRangeAndBrandIdAndActive(
                                                                  session.getRange(), brand.getId(),
                                                                  ACTIVE)
                                                              .orElseThrow(
                                                                  OrderRequestValidationNotFoundException::new);
    if (isNull(orderRequestValidation.getRequestedDeliveryLeadTime())) {
      throw new OrderRequestValidationNotFoundException();
    }
    var isFixedPrice = Objects.nonNull(request.getFixedPrice());
    var contractPrice = NetPriceCalculatorUtil.calculateWithFixedCheck(isFixedPrice,
        session.getBaseVehiclePrice(), request.getBaseVehicleDiscount(),
        request.getSpecialEquipmentDiscount(), request.getFixedPrice(), session.getOptions());
    var saved = configurationService.save(Configuration.builder()
                                                       .vehicleClass(
                                                           configuration.getVehicleClass())
                                                       .vehicleBody(configuration.getVehicleBody())
                                                       .vehicleModelName(
                                                           configuration.getVehicleModelName())
                                                       .productStructure(
                                                           configuration.getProductStructure())
                                                       .options(collectOptionsAndSetStandardFlag(
                                                           session.getOptions()))
                                                       .basePrice(configuration.getBasePrice())
                                                       .contractPrice(contractPrice.doubleValue())
                                                       .deltaWeight(session.getDeltaWeight())
                                                       .active(ACTIVE)
                                                       .build());

    return masterDataService.save(MasterData.builder()
                                            .configuration(saved)
                                            .fixedPrice(request.getFixedPrice())
                                          
                                            .portfolioId(masterDataService.generatePortfolioId())
                                            .baumuster(masterData.getBaumuster())
                                            .nst(masterData.getNst())
                                            .pricingDate(isSpain ? session.getPricingDate():null)
                                            .configurationDate(masterData.getConfigurationDate())
                                            .range(masterData.getRange())
                                            .validFrom(request.getValidFrom())
                                            .validTo(request.getValidTo())
                                            .discountBaseVehicle(request.getBaseVehicleDiscount())
                                            .discountEquipment(
                                                request.getSpecialEquipmentDiscount())
                                            .availableToOrder(true)
                                            .active(ACTIVE)
                                            .brand(brand)
                                            .deliveryLocation(deliveryLocation)
                                            .customerModelName(request.getPortfolioModelName())
                                            .salesReferenceName(masterData.getSalesReferenceName())
                                            .typeRestrictions(masterData.getTypeRestrictions())
                                            .type(MasterDataType.SALES_TYPES.getTypeId())
                                            .targetCountry(session.getTargetCountry())
                                            .country(session.getCountry())
                                            .hidden(true)
                                            .build());
  }

	private DeliveryLocation getDeliveryLocationForSpain(Brand brand, String stockFlc) {
		DeliveryLocation deliveryLocation= deliveryLocationService.findByBrandId(brand.getId());
    	if(isNull(deliveryLocation)){
    		return saveDeliveryLocationForSpain(stockFlc,brand);
    	}
    	return deliveryLocation;

}

	private DeliveryLocation saveDeliveryLocationForSpain(String stockFlc, Brand brand) {
		  DeliveryLocation deliveryLocation = DeliveryLocation.builder()
	               .baumuster(SAMPLE_BAUMUSTER_SPAIN)
	               .tosKey(SPACE)
	               .name(stockFlc)
	               .active(ACTIVE)
	               .brand(brand)
	               .build();
	   return deliveryLocationService.save(deliveryLocation);

}

private MasterData fromConfigurator(Session session, PortfolioCreateOrEditRequest request) {
    var brand = session.getBrand();
    var date = session.getRequestDeliveryDate()
                      .toString();
    var salesRefConfiguration = ccsService.getSalesRefConfiguration(date, date, session.getModel(),
        session.getMarket());
   var isSpain= brand.isOrganizationLevelEs();
    DeliveryLocation deliveryLocation = null;
	if (isSpain) {
		var customerInfo = customerInfoRepository.findByBrandId(brand.getId());
		if (isNull(customerInfo) || StringUtils.isBlank(customerInfo.getStockFlc())) {
			throw new CustomerInfoNotFoundException(CUSTOMER_INFO_ERROR_MSG);
		} else {
			deliveryLocation = getDeliveryLocationForSpain(brand, customerInfo.getStockFlc());
		}
	} else {
		deliveryLocation = deliveryLocationService
				.findByBaumusterAndBrandId(session.getBaumuster(), brand.getId());
	}

    var orderRequestValidation = orderRequestValidationService.findByRangeAndBrandIdAndActive(
                                                                  session.getRange(), brand.getId(),
                                                                  ACTIVE)
                                                              .orElseThrow(
                                                                  OrderRequestValidationNotFoundException::new);
    if (isNull(orderRequestValidation.getRequestedDeliveryLeadTime())) {
      throw new OrderRequestValidationNotFoundException();
    }
    var isFixedPrice = Objects.nonNull(request.getFixedPrice());
    var contractPrice = NetPriceCalculatorUtil.calculateWithFixedCheck(isFixedPrice,
        session.getBaseVehiclePrice(), request.getBaseVehicleDiscount(),
        request.getSpecialEquipmentDiscount(), request.getFixedPrice(), session.getOptions());
    return masterDataService.save(MasterData.builder()
                                            .fixedPrice(request.getFixedPrice())
                                            .portfolioId(masterDataService.generatePortfolioId())
                                            .baumuster(session.getBaumuster())
                                            .nst(session.getNst())
                                            .configurationDate(session.getConfigurationDate())
                                            .pricingDate(isSpain ? session.getPricingDate():null)
                                            .sourceOnlineCode(session.getOnlineCode())
                                            .range(session.getRange())
                                            .validFrom(request.getValidFrom())
                                            .validTo(request.getValidTo())
                                            .discountBaseVehicle(request.getBaseVehicleDiscount())
                                            .discountEquipment(
                                                request.getSpecialEquipmentDiscount())
                                            .availableToOrder(true)
                                            .active(ACTIVE)
                                            .brand(brand)
                                            .deliveryLocation(deliveryLocation)
                                            .customerModelName(request.getPortfolioModelName())
                                            .salesReferenceName(session.getSalesReferenceName())
                                            .typeRestrictions(session.getTypeRestrictions())
                                            .configuration(Configuration.builder()
                                                                        .vehicleClass(
                                                                            salesRefConfiguration.getVehicleClass()
                                                                                                 .getClassName())
                                                                        .vehicleBody(
                                                                            salesRefConfiguration.getVehicleBody()
                                                                                                 .getBodyName())
                                                                        .vehicleModelName(
                                                                            salesRefConfiguration.getName())
                                                                        .productStructure(
                                                                            salesRefConfiguration.getProductStructure()
                                                                                                 .getName())
                                                                        .options(
                                                                            collectOptionsAndSetStandardFlag(
                                                                                session.getOptions()))
                                                                        .basePrice(
                                                                            session.getBaseVehiclePrice())
                                                                        .contractPrice(
                                                                                contractPrice.doubleValue())
                                                                        .deltaWeight(
                                                                            session.getDeltaWeight())
                                                                        .active(ACTIVE)
                                                                        .build())
                                            .type(MasterDataType.SALES_TYPES.getTypeId())
                                            .targetCountry(session.getTargetCountry())
                                            .country(session.getCountry())
                                            .hidden(true)
                                            .build());
  }

  @Override
  @Transactional
  public MasterData createTemplate(long portfolioId, long sessionId, String templateName) {
	    var session = findById(sessionId);
	    var masterData = masterDataService.findById(portfolioId);
	    var alternatives = buildabilityCheck(session.getId(), session.getConfigurationDate());
	    var buildable = isNull(masterData) || alternatives.getAlternatives()
	                                                      .isEmpty();

	    var configuration = ofNullable(masterData).map(m-> masterData.getConfiguration()).orElse(null);
	    var isFixedPrice =nonNull(masterData) && nonNull(masterData.getFixedPrice());
	    var contractPrice = NetPriceCalculatorUtil.calculateWithFixedCheck(isFixedPrice,
	        session.getBaseVehiclePrice(),nonNull(masterData) ? ofNullable(masterData.getDiscountBaseVehicle()).orElse(ZERO) :ZERO,
	       nonNull(masterData)? ofNullable(masterData.getDiscountEquipment()).orElse(ZERO):ZERO, ofNullable(masterData).map(m->  masterData.getFixedPrice()).orElse(null), session.getOptions());
	    var saved = configurationService.save(Configuration.builder()
	                                                       .vehicleClass(
	                                                    		   ofNullable(configuration).map(c-> configuration.getVehicleClass()).orElse(null))
	                                                       .vehicleBody(ofNullable(configuration).map(c->configuration.getVehicleBody()).orElse(null))
	                                                       .vehicleModelName(
	                                                    		   ofNullable(configuration).map(c-> configuration.getVehicleModelName()).orElse(null))
	                                                       .productStructure(
	                                                    		   ofNullable(configuration).map(c->configuration.getProductStructure()).orElse(null))
	                                                       .options(session.getOptions())
	                                                       .basePrice(ofNullable(configuration).map(c-> configuration.getBasePrice()).orElse(null))
	                                                       .contractPrice(contractPrice.doubleValue())
	                                                       .deltaWeight(session.getDeltaWeight())
	                                                       .active(ACTIVE)
	                                                       .build());

	    return masterDataService.save(MasterData.builder()
	                                            .configuration(saved)
	                                            .parentMasterData(
	                                                Objects.equals(MasterDataType.TEMPLATES.getTypeId(),
	                                                    ofNullable(masterData).map(m-> masterData.getType()).orElse(null)) ?
	                                                    ofNullable(masterData).map(m-> masterData.getParentMasterData()).orElse(null): masterData)
	                                            .name(templateName)
	                                            .fixedPrice(ofNullable(masterData).map(m-> masterData.getFixedPrice()).orElse(null))
	                                            .portfolioId(ofNullable(masterData).map(m-> masterData.getPortfolioId()).orElse(null))
	                                            .baumuster(ofNullable(masterData).map(m-> masterData.getBaumuster()).orElse(null))
	                                            .nst(ofNullable(masterData).map(m-> masterData.getNst()).orElse(null))
	                                            .configurationDate(ofNullable(masterData).map(m-> masterData.getConfigurationDate()).orElse(null))
	                                            .range(ofNullable(masterData).map(m-> masterData.getRange()).orElse(null))
	                                            .validFrom(ofNullable(masterData).map(m-> masterData.getValidFrom()).orElse(null))
	                                            .validTo(ofNullable(masterData).map(m-> masterData.getValidTo()).orElse(null))
	                                            .discountBaseVehicle(ofNullable(masterData).map(m-> masterData.getDiscountBaseVehicle()).orElse(null))
	                                            .discountEquipment(ofNullable(masterData).map(m-> masterData.getDiscountEquipment()).orElse(null))
	                                            .availableToOrder(true)
	                                            .active(ACTIVE)
	                                            .brand(ofNullable(masterData).map(m -> masterData.getBrand()).orElse(null))
	                                            .deliveryLocation(ofNullable(masterData).map(m-> masterData.getDeliveryLocation()).orElse(null))
	                                            .customerModelName(ofNullable(masterData).map(m-> masterData.getCustomerModelName()).orElse(null))
	                                            .salesReferenceName(ofNullable(masterData).map(m->masterData.getSalesReferenceName()).orElse(null))
	                                            .typeRestrictions(ofNullable(masterData).map(m-> masterData.getTypeRestrictions()).orElse(null))
	                                            .type(MasterDataType.TEMPLATES.getTypeId())
	                                            .targetCountry(session.getTargetCountry())
	                                            .country(session.getCountry())
	                                            .lastValidatedOn(ZonedDateTime.now())
	                                            .isValid(buildable)
	                                            .hidden(false)
	                                            .forceHidden(isNotEmpty(alternatives.getAlternatives()))
	                                            .build());
	  }

  @Override
  @Transactional
  public MasterData savePortfolio(long id, long portfolioId, LineItems lineItem) {
    Session session;
    try {
      session = findById(id);
    } catch (EntityNotFoundException exception) {
      throw new EntityNotFoundException("Session", id);
    }

    MasterData masterData;
    try {
      masterData = masterDataService.findById(portfolioId);
    } catch (EntityNotFoundException exception) {
      throw new EntityNotFoundException("Master Data", id);
    }
    try {
      var date = session.getRequestDeliveryDate()
                        .toString();

      var salesRefConfiguration = ccsService.getSalesRefConfiguration(date, date,
          session.getModel(),
          session.getMarket());

      var configurationNew = configurationService.save(Configuration.builder()
                                                                    .vehicleClass(
                                                                        salesRefConfiguration.getVehicleClass()
                                                                                             .getClassName())
                                                                    .vehicleBody(
                                                                        salesRefConfiguration.getVehicleBody()
                                                                                             .getBodyName())
                                                                    .vehicleModelName(
                                                                        salesRefConfiguration.getName())
                                                                    .productStructure(
                                                                        salesRefConfiguration.getProductStructure()
                                                                                             .getName())
                                                                    .options(
                                                                        collectOptionsAndSetStandardFlag(
                                                                            session.getOptions()))
                                                                    .basePrice(
                                                                        session.getBaseVehiclePrice())
                                                                    .contractPrice(
                                                                        session.getNetVehiclePrice())
                                                                    .deltaWeight(
                                                                        session.getDeltaWeight())
                                                                    .active(ACTIVE)
                                                                    .build());

      var country = countryService.findByCountryCode(session.getTargetCountry()
                                                            .stream()
                                                            .map(TargetCountry::getCountryCode)
                                                            .findFirst()
                                                            .orElseThrow(RuntimeException::new));
      session.setLineItems(lineItem);
      repository.save(session);
      return masterDataService.save(masterData.toBuilder()
                                              .configuration(configurationNew)
                                              .country(country)
                                              .targetCountry(session.getTargetCountry())
                                              .configurationDate(session.getConfigurationDate())
                                              .lineItems(lineItem)
                                              .build());
    } catch (ConfigurationNotFoundException exception) {
      throw new RegularBadRequestException(
          "CCS call failed for session with id: " + id
      );
    } catch (Exception exception) {
      throw new RegularBadRequestException(
          "Error occurred while saving session with id: " + id
      );
    }
  }

  private static List<SelectableOptionCodeDto> collectOptionsAndSetStandardFlag(
      List<SelectableOptionCodeDto> options) {
    return options.stream()
                  .peek(option -> option.setStandard(ofNullable(option.getSelected())
                      .orElse(false)))
                  .collect(Collectors.toList());
  }

  private boolean filterAlternatives(List<SelectableOptionCodeDto> components,
      SessionChangeOption option) {
    return !(isEmpty(components) &&
             components.size() == 1 &&
             isTheSameOption(components.get(0), option));
  }

  private boolean isTheSameOption(SelectableOptionCodeDto alternativeOption,
      SessionChangeOption option) {
    return alternativeOption.getId()
                            .equals(option.getChangedComponent()
                                          .getCodeId());
  }
}
