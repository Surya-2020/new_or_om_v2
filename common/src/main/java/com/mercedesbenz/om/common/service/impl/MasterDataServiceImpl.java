package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.enumeration.FileType.XLSX;
import static com.mercedesbenz.om.common.export.util.ExportHeaderUtils.MasterData.BWFPS_CSV_HEADERS;
import static com.mercedesbenz.om.common.util.DateUtils.doPeriodsOverlap;
import static com.mercedesbenz.om.common.util.DateUtils.isBetween;
import static com.mercedesbenz.om.common.util.MarketUtils.getMarket;
import static com.mercedesbenz.om.common.util.MasterDataPortfolioUtils.updateAuditFieldsForOptionalCodeJob;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.CSV_GAP;
import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_LANGUAGE;
import static com.mercedesbenz.om.common.util.OmConstants.DE_MARKET_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_MD_VALIDATION;
import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_NIGHTLY_BUILDABILITY_JOB;
import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_NIGHTLY_NOTIFICATION_JOB;
import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_NIGHTLY_OPTIONAL_CODE_JOB;
import static com.mercedesbenz.om.common.util.OmConstants.SEMICOLON;
import static com.mercedesbenz.om.common.util.OmConstants.COMMA;
import static com.mercedesbenz.om.common.util.OmConstants.SR0;
import static com.mercedesbenz.om.common.util.OmConstants.SR1;
import static com.mercedesbenz.om.common.util.OmConstants.TYPE_MASTERDATA;
import static com.mercedesbenz.om.common.util.OmConstants.VS11;
import static com.mercedesbenz.om.common.util.OmConstants.VS20;
import static com.mercedesbenz.om.common.util.OmConstants.VS30;
import static com.mercedesbenz.om.common.util.OmConstants.GERMANY_ISO_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.M;
import static com.mercedesbenz.om.common.util.OmConstants.DE_MARKET_CODE_AFAB;
import static java.util.Collections.emptyList;
import static java.util.Comparator.comparing;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;


import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.config.MemoryMonitorLogger;
import com.mercedesbenz.om.common.util.*;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.SessionFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercedesbenz.om.common.dto.AbhOverviewDetails;
import com.mercedesbenz.om.common.dto.ApiV1ConstraintsResponse;
import com.mercedesbenz.om.common.dto.CodesDto;
import com.mercedesbenz.om.common.dto.HilfsDetailsCode;
import com.mercedesbenz.om.common.dto.KeyValue;
import com.mercedesbenz.om.common.dto.OptionalCodeDto;
import com.mercedesbenz.om.common.dto.OptionalDetailsCode;
import com.mercedesbenz.om.common.dto.OrderCountDto;
import com.mercedesbenz.om.common.dto.PortfolioOptionalCodesDto;
import com.mercedesbenz.om.common.dto.PriceDto;
import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.dto.bbc.HealingComponentDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.email.Attachment;
import com.mercedesbenz.om.common.dto.notification.count.MDDCount;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.session.PortfolioCreateOrEditRequest;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.entity.Contact;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.FrameContract;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.OrderRequestValidation;
import com.mercedesbenz.om.common.entity.Session;
import com.mercedesbenz.om.common.entity.TechData;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.enumeration.TechDataAttributes;
import com.mercedesbenz.om.common.exception.AccessDeniedException;
import com.mercedesbenz.om.common.exception.ConfigurationNotFoundException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.exception.FetchConfigurationException;
import com.mercedesbenz.om.common.exception.PortfolioNotActiveValidationException;
import com.mercedesbenz.om.common.exception.RegularBadRequestException;
import com.mercedesbenz.om.common.exception.UserUnauthorizedException;
import com.mercedesbenz.om.common.export.model.ExternalPortfolioCsvContentHolder;
import com.mercedesbenz.om.common.export.model.ExternalPortfolioExcelContentHolder;
import com.mercedesbenz.om.common.export.model.InternalPortfolioCsvContentHolder;
import com.mercedesbenz.om.common.export.model.InternalPortfolioExcelContentHolder;
import com.mercedesbenz.om.common.export.service.csv.CsvExportService;
import com.mercedesbenz.om.common.export.service.excel.ExcelExportService;
import com.mercedesbenz.om.common.notification.event.impl.TenderFrameworkContractNotificationEvent;
import com.mercedesbenz.om.common.notification.service.NotificationService;
import com.mercedesbenz.om.common.property.BwfpsProperty;
import com.mercedesbenz.om.common.property.OptionalCodesProperty;
import com.mercedesbenz.om.common.repository.BrandRepository;
import com.mercedesbenz.om.common.repository.ContactRepository;
import com.mercedesbenz.om.common.repository.ExportHeaderMappingRepository;
import com.mercedesbenz.om.common.repository.FrameContractRepository;
import com.mercedesbenz.om.common.repository.MasterDataRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.repository.SessionRepository;
import com.mercedesbenz.om.common.repository.TechDataRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.OptionalCodeService;
import com.mercedesbenz.om.common.service.OrderAmendmentSettingsService;
import com.mercedesbenz.om.common.service.OrderRequestValidationService;
import com.mercedesbenz.om.common.service.PriceProtectionService;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import com.mercedesbenz.om.common.service.UserNotificationService;
import com.mercedesbenz.om.common.service.ZwangsVerbindungService;
import com.mercedesbenz.om.common.workerthreads.OptionalCodeFetchWorkerThread;
import com.mercedesbenz.om.common.workerthreads.OptionalCodeUpdateWorkerThread;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MasterDataServiceImpl implements MasterDataService {

  private final BrandService brandService;
  private final MasterDataRepository repository;
  private final CcsService ccsService;
  private final ObjectMapper objectMapper;
  private final CsvExportService csvExportService;
  private final FrameContractRepository frameContractRepository;
  private final ContactRepository contactRepository;
  private final NotificationService notificationService;
  private final TechDataRepository techDataRepository;
  private final BwfpsProperty bwfpsProperty;
  private final OptionalCodeService optionalCodeService;
  private final ApplicationContextUtil applicationContextUtil;
  private final ZwangsVerbindungService zwangsVerbindungService;
  private final ExecutorService executor;
  private final OptionalCodesProperty optionalCodesProperty;
  private final BrandRepository brandRepository;
  private final SessionRepository sessionRepository;
  private final OrderRequestValidationService orderRequestValidationService;
  private final SteeringCodeService steeringCodeService;
  private final ExcelExportService excelExportService;
  private final CountryService countryService;
  private final ExportHeaderMappingRepository exportHeaderMappingRepository;
  private final UserNotificationService userNotificationService;
  private final PriceProtectionService priceProtectionService;
  private final OrderRepository orderService;
  private final OrderAmendmentSettingsService orderAmendmentSettingsService;
  private final SessionFactory sessionFactory;
  private final MemoryMonitorLogger memoryMonitorLogger;

  @Override
  public Page<MasterData> search(long brandId, MasterDataType type, String language,
      boolean current, PageableRequest pageableRequest) {
    if (isNull(pageableRequest)) {
      return new PageImpl<>(
          getMasterData(brandId, type, current, Collections.emptyList()));
    }
    return repository.findAllByBrandIdAndTypeAndActiveAndQuery(brandId, type,
        current, pageableRequest);
  }

  @Override
  public byte[] export(long brandId, MasterDataType type, String language, boolean current,
      List<Long> ids, FileType fileType, String brandName) {
    var isExternal = applicationContextUtil.isExternalApp();
    var masterData = getMasterData(brandId, type, current, ids);
    var brand = brandService.findById(brandId);
    var isUK = brand.isUK();
    var headers = exportHeaderMappingRepository.findByExportType(
    		isUK ? (isExternal ? OmConstants.MDD_EXTERNAL_UK_DATA_EXPORT : OmConstants.MDD_INTERNAL_UK_DATA_EXPORT)
    	    		 : (isExternal ? OmConstants.MDD_EXTERNAL_DATA_EXPORT : OmConstants.MDD_INTERNAL_DATA_EXPORT)).getHeaderList();
    var contentHolders = masterData.stream()
                                   .map(data -> isExternal 
                                	   ? fileType.name().equals(CSV.name())
	                                       ? ExternalPortfolioCsvContentHolder.fromMasterData(data, fileType.name())
	                                       : ExternalPortfolioExcelContentHolder.fromMasterData(data, fileType.name()) 
                                       : fileType.name().equals(CSV.name())
	                                       ? InternalPortfolioCsvContentHolder.fromMasterData(data, fileType.name())
	                                       : InternalPortfolioExcelContentHolder.fromMasterData(data, fileType.name())
                                   )
                                   .toList();

    return CSV == fileType ?
        csvExportService.export(headers, contentHolders) :
        XLSX == fileType ?
            excelExportService.export(headers, contentHolders,
                getSheetName(brandName))
            : null;
  }

  private String getSheetName(String brandName) {
    return String.format(OmConstants.MASTERDATA_PORTFOLIO_XLSX_SHEETNAME,
        DateTimeFormatter.ofPattern(OmConstants.CSV_FILE_NAME_TIMESTAMP)
                         .format(Instant.now()
                                        .atZone(ZoneId.of(OmConstants.BERLIN_TIMEZONE))),
        brandName);
  }

  private List<MasterData> getMasterData(long brandId, MasterDataType type,
      boolean current, List<Long> ids) {
    var portfolios = isEmpty(ids) ?
        repository.findAllByBrandIdAndTypeAndActive(brandId, type, current) :
        repository.findAllByIdInAndBrandIdAndTypeAndActive(ids, brandId, type, current);
    return portfolios.stream()
                     .sorted(comparing(MasterData::getBaumuster)
                         .thenComparing(MasterData::getTypeRestrictionsString))
                     .toList();
  }

  @Override
  public MasterData findById(long id) {
    return repository.findById(id)
                     .orElseThrow(() -> new EntityNotFoundException(id));
  }

  @Override
  public void delete(List<Long> ids, boolean active, long brandId, MasterDataType type) {
    var portfolios =
        isEmpty(ids) ?
            repository.findAllByBrandIdAndTypeAndActive(brandId, type, ACTIVE) :
            repository.findAllById(ids);
    portfolios.forEach(portfolio -> portfolio.setActive(active));
    repository.saveAll(portfolios);
  }

  @Override
  public void toggleHidden(long brandId, List<Long> ids) {
    var brand = brandService.findById(brandId);
    var masterDatas = repository.findAllByIdOrParentId(ids);
    if (brand.isUK()) {
      var hasForceHidden = masterDatas.stream()
                                      .anyMatch(masterData -> Boolean.TRUE.equals(
                                          masterData.getForceHidden()));
      if (hasForceHidden) {
        throw new PortfolioNotActiveValidationException(OmConstants.PORTFOLIO_DISABLE_MESSAGE);
      }
    }
    masterDatas.forEach(masterData -> {
      masterData.toggleHidden();
      if(!masterData.isHidden()) {
        userNotificationService.saveNotification(
                5L, brandId, "INT", String.valueOf(1), 3
        );
      }
    });
    repository.saveAll(masterDatas);
  }

  @Override
  public void validate() {
    log.info("Portfolios validation started");
    brandRepository.findAllByActive(ACTIVE)
            .forEach(
              brand -> {
                LogUtil.logStartWithBrandId(PROCESS_NIGHTLY_BUILDABILITY_JOB, brand.getId());
                validate(brand.getId());
                LogUtil.logEndNestedWithBrandId(PROCESS_NIGHTLY_BUILDABILITY_JOB, brand.getId());
              }
            );
  }

  @Override
  public boolean validateById(long id) {
    var masterData = findById(id);
    var isValid = validate(masterData);
    log.info("Master data with id: {} is valid: {}", id, isValid);
    repository.save(masterData);
    return isValid;
  }

  private void validate(long brandId) {
    log.info("Portfolios validation started for brandId: {}", brandId);
    StatelessSession statelessSession = null;
    Transaction tx = null;
    try {
      statelessSession = sessionFactory.openStatelessSession();
      tx = statelessSession.beginTransaction();
      var activePortfolios = repository.findAllByBrandIdAndActive(brandId, ACTIVE);
      for(MasterData md : activePortfolios){
        validate(md);
        md.setLastModifiedBy("SYSTEM");
        md.setLastModifiedDate(ZonedDateTime.now());
        statelessSession.update(md);
      }
      tx.commit();
      memoryMonitorLogger.logMemoryUsage(": after validating brandId "+brandId);
    }catch (Exception exp) {
      log.error("Exception during MDV for brandId {} with message {}", brandId, Arrays.toString(exp.getStackTrace()));
    } finally {
      try {
        if (statelessSession != null)
          statelessSession.close();
      } catch (Exception e) {
        log.error("Failed to close session", e);
      }
    }
  }

  @Override
  @SneakyThrows
  public MasterData patch(long id, String jsonPatch) {
    JsonPatch patch = null;
    try{
      patch = JsonPatch.fromJson(new ObjectMapper().readTree(jsonPatch));
    }catch(Exception e){
      log.error("Error while applying patch to session with id: {}, error: {}", id, e.getMessage());
      throw new RegularBadRequestException("Error parsing request");
    }
    var masterData = findById(id);
    var patched = patch.apply(objectMapper.convertValue(masterData, JsonNode.class));
    return repository.save(objectMapper.treeToValue(patched, MasterData.class));
  }

  @Override
  public MasterData save(MasterData masterData) {
    return repository.save(masterData);
  }

  @Override
  public Set<Integer> years(long brandId) {
    return repository.findYears(brandId, ACTIVE)
                     .stream()
                     .flatMap(yearProjection ->
                         Stream.of(yearProjection.getValidFrom(), yearProjection.getValidTo()))
                     .collect(Collectors.toSet());
  }

  public List<MasterData> findAllByBrandIdAndTypeAndActiveAndYear(long brandId, MasterDataType type,
      boolean active,
      LocalDate validFrom, LocalDate validTo) {
    return repository.findAllByBranIdAndTypeAndActiveAndValidFromAndValidTo(brandId, type, active,
        validFrom,
        validTo);
  }

  @Override
  public List<MasterData> findAllById(List<Long> ids) {
    return repository.findAllById(ids);
  }

  @Override
  public Page<MasterData> findAllByActiveAndCustomerNumber(boolean active, String customerNumber,
      int page, int pageSize, String sort, String direction) {
    var brand = brandService.findByCustomerNumber(customerNumber);
    log.info("Brand:  {} is retrieved", brand.getName());
    var response = repository.findAllByActiveAndBrandCustomerNumber(ACTIVE, customerNumber,
        PageRequest.of(page - 1, pageSize,
            Sort.by(Sort.Direction.fromString(direction.toUpperCase()), sort)));
    log.info("{} entries were retrieved", response.getTotalElements());
    return response;
  }

  @Override
  public long generatePortfolioId() {
    return repository.getNextSequenceValue("portfolio_id_seq");
  }

  @Override
  public ApiV1ConstraintsResponse getConstraints(String baumuster, String nst, LocalDate configurationDate,
      LocalDate pricingDate, String salesLevel, String customerNumber, String consumingMarket, LocalDate validFrom,
      LocalDate validTo) {
    var brand = Optional.ofNullable(brandService.findByCustomerNumber(customerNumber))
                        .filter(Brand::isPlausibilityRules)
                        .orElseThrow(
                            () -> new UserUnauthorizedException("Not authorized to view data"));

    log.info("Brand : {} is retrieved", brand.getName());
    LogUtil.setBrandIdTag(brand.getId());
    var consumingCountry = countryService.findByCountryCode(
        Optional.ofNullable(consumingMarket)
                .orElse(DE_MARKET_CODE));
    var isoCountryCode = consumingCountry.getIsoCountryCode();
    log.info("Consuming Country ISO Code: {}", isoCountryCode);
    var constraints = repository.findAllByConstraintsRequestAndActive(baumuster, nst,
            brand.getId(), ACTIVE);
    log.info("{} constraints were retrieved", constraints.size());
    return Optional.ofNullable(constraints).filter(CollectionUtils::isNotEmpty)
            .map(atLeastOneFound -> ccsService.getConstraints(
            		!brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(brand.getParsedLanguage(), isoCountryCode,
                            brand.getParsedTargetMarket()),
                    ModelUtils.getModels(baumuster, nst),
                    configurationDate, pricingDate, salesLevel, validFrom, validTo
            )
            ).orElseThrow(() -> new RegularBadRequestException(
                    "No master data record has been found for your request"));
  }

  @Override
  public MasterData fetchPortfolioByPortfolioIdAndBrandId(long portfolioId, long brandId) {
    return Optional.ofNullable(
                       repository.findByPortfolioIdAndBrand_IdAndParentMasterDataIsNull(portfolioId, brandId))
                   .flatMap(portfolios -> {
                     if (portfolios.size() > 1) {
                       log.warn("More than one parent portfolio found for ID: {}", portfolioId);
                       throw new RegularBadRequestException(String.format(
                           "More than one portfolio model (parent) found for ID: %s and brandId: %s",
                           portfolioId, brandId));
                     }
                     return portfolios.stream()
                                      .findFirst();
                   })
                   .orElseThrow(
                       () -> new EntityNotFoundException(OmConstants.PORTFOLIO, portfolioId));
  }

  public MasterData retrieveByPortfolioId(long portfolioId, String customerNumber,
      String language) {
    var brand = brandService.findByCustomerNumber(customerNumber);
    log.info("Brand:{} is retrieved", brand.getName());
    LogUtil.setBrandIdTag(brand.getId());
    var portfolio = fetchPortfolioByPortfolioIdAndBrandId(portfolioId, brand.getId());
    log.info("Master Data with id: {} is retrieved", portfolio.getId());
    LogUtil.setMasterDataIdTag(portfolio.getId());
    portfolio.checkAvailability();
    log.info("Master Data availability check completed");
    var configuration = portfolio.getConfiguration();
    var configurationDate = Optional.ofNullable(portfolio.getConfigurationDate())
                                    .map(LocalDate::toString)
                                    .orElseGet(() -> LocalDate.now()
                                                              .toString());
    var validOptions = configuration.getOptions()
                                    .stream()
                                    .filter(option -> !option.getHidden() && option.getValid())
                                    .toList();

    Optional.ofNullable(language)
            .ifPresent(source -> {
              log.info("Updating ccs descriptions based on language");
              var market = !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(source, portfolio.getCountry()
                                                      .getIsoCountryCode(),
                  brand.getParsedTargetMarket());
              var models = ModelUtils.getModels(portfolio.getBaumuster(), portfolio.getNst());
              updateOptionsWithCcsCodeDescription(market, models, configuration, validOptions,
                  configurationDate);
              updateConfigurationWithCcsVehicleDescription(market, models, configuration,
                  configurationDate);
            });

    configuration.setOptions(validOptions);
    return portfolio;
  }

  @Override
  public Set<String> getTemplateNames(long brandId) {
    return repository.findTemplateNamesByBrandIdAndActive(brandId, ACTIVE);
  }

  @Override
  public Set<String> getPortfolioModelNames(long brandId) {
    return repository.findPortfolioModelNamesByBrandIdAndActiveAndType(brandId, ACTIVE,
        MasterDataType.SALES_TYPES.getTypeId());
  }

  @Override
  public List<MasterData> findAllByCustomerModelName(String customerModelName, long brandId) {
    return repository.findAllByCustomerModelName(customerModelName, brandId);
  }

  private void updateOptionsWithCcsCodeDescription(String market, String models,
      Configuration configuration, List<SelectableOptionCodeDto> validOptions,
      String configurationDate) {
    log.info("Making first CCS call...");
    Optional.ofNullable(ccsService.getSelectablesConfig(
                models,
                ConfigurationUtils.buildConfigurationIdForConfigurator(configuration.getOptions()),
                configurationDate,
                configurationDate,
                market))
            .map(SelectableConfigurationDto::getVehicleComponents)
            .ifPresent(ccsOptions -> {
              log.info("First CCS call passed successfully. Translating code description...");
              validOptions.stream()
                          .filter(option -> ccsOptions.containsKey(option.getId()))
                          .forEach(option -> option.setName(ccsOptions.get(option.getId())
                                                                      .getName()));
            });
  }

  @Override
  public List<MasterData> findAllPortfoliosByIds(Set<Long> ids, long brandId) {
    return repository.findAllByActiveAndBrand_IdAndTypeAndPortfolioIdIn(ACTIVE, brandId,
        MasterDataType.SALES_TYPES.getTypeId(), ids);
  }

  private void updateConfigurationWithCcsVehicleDescription(String market, String models,
      Configuration configuration, String configurationDate) {
    log.info("Making second CCS call...");
    Optional.ofNullable(
                ccsService.getSalesRefConfiguration(configurationDate, configurationDate, models, market))
            .ifPresent(ccsVehicleDescription -> {
              log.info("Second CCS call passed successfully. Translating vehicle description...");
              configuration.setVehicleBody(ccsVehicleDescription.getVehicleBody()
                                                                .getBodyName());
              configuration.setVehicleClass(ccsVehicleDescription.getVehicleClass()
                                                                 .getClassName());
              configuration.setVehicleModelName(ccsVehicleDescription.getName());
            });
  }

  private boolean validate(MasterData portfolio) {
    try {
    LogUtil.logStartWithTags(PROCESS_MD_VALIDATION, Map.of(
            "masterDataId", String.valueOf(portfolio.getId()),
            "portfolioId", String.valueOf(portfolio.getPortfolioId()),
            "brandId", String.valueOf(portfolio.getBrand().getId()),
            "type", TYPE_MASTERDATA
    ));
    var now = LocalDate.now();
    var brand = portfolio.getBrand();
    var isUkBrand = brand.isUK();
    var configuration = portfolio.getConfiguration();


    portfolio.setLastValidatedOn(ZonedDateTime.now());
    portfolio.clearBuildabilityCheckDate();
    portfolio.clearValidationStatus();
    LocalDate buildabilityCheckDate;
    if(isUkBrand) {
      buildabilityCheckDate = portfolio.getConfigurationDate();
      if(Objects.isNull(buildabilityCheckDate))
        return false;
    }
    else{
      Optional<OrderRequestValidation> orderRequestValidation = orderRequestValidationService.findByRangeAndBrandIdAndActive(
                      portfolio.getRange(), portfolio.getBrand()
                              .getId(), ACTIVE);
      if (orderRequestValidation.isEmpty()
              || Objects.isNull(orderRequestValidation.get().getBuildabilityCheckLeadTime())) {
        log.error("Order Request Validation is empty for masterdataId {}", portfolio.getId().toString());
        LogUtil.logEnd();
        return false;
      }
      buildabilityCheckDate = now.plusDays(orderRequestValidation.get().getBuildabilityCheckLeadTime());
    }

    portfolio.setBuildabilityCheckDate(buildabilityCheckDate);

    if (!isBetween(buildabilityCheckDate, portfolio.getValidFrom(),
        portfolio.getValidTo())) {
      log.info("buildability check date is not within portfolio validity");
      LogUtil.logEnd();
      return false;
    }

      log.info("Making validation CCS call for masterData with id: {}", portfolio.getId());

      var ccsResponse = ccsService.getVehicleConfig(
    		  configuration.getVehicleId(ModelUtils.getModels(portfolio.getBaumuster(), portfolio.getNst()),
    				  !brand.isOrganizationLevelDE() ? brand.getTargetMarket() :
    		                  getMarket(DEFAULT_LANGUAGE,
    		                      portfolio.getCountry()
    		                               .getIsoCountryCode(),
    		                      portfolio.getBrand()
    		                               .getParsedTargetMarket())),
    		  buildabilityCheckDate.toString(),
    		  buildabilityCheckDate.toString()
              );

      if (Objects.nonNull(ccsResponse)) {
        var valid = validateByHealingInfo(ccsResponse, configuration);
        portfolio.setIsValid(valid);
        if (isUkBrand) {
          portfolio.setForceHidden(!valid);
        }
        LogUtil.logEnd();
        return valid;
      }

      log.info("CCS call failed: ccsResponse is null for masterData with id: {}",
          portfolio.getId());
      return false;
    } catch (ConfigurationNotFoundException e) {
      log.info(
          "CCS call failed: configuration not found for masterData with id: {}, errorMessage: {}",
          portfolio.getId(), e.getMessage());
      return false;
    }
    catch (Exception e) {
      log.info(
              "MDD validation failed for masterData with id: {}, errorMessage: {}",
              portfolio.getId(), e.getMessage());
      return false;
    }
  }

  private boolean validateByHealingInfo(VehicleConfigDto ccsResponse, Configuration configuration) {
    var healingInfo = ccsResponse.getHealingInformation();
    if (isNull(healingInfo)) {
      return true;
    }
    var ccsVehicleComponents = ccsResponse.getVehicleComponents();
    return validateAddedOptions(healingInfo.getAddedComponents(), ccsVehicleComponents)
           && validateRemovedOptions(healingInfo.getRemovedComponents(), configuration);
  }

  private boolean validateRemovedOptions(List<HealingComponentDto> removedComponents, Configuration
      configuration) {
    if (CollectionUtils.isNotEmpty(removedComponents)) {
      var removedOptionCodes = removedComponents
          .stream()
          .map(HealingComponentDto::getCode)
          .collect(Collectors.toSet());
      return configuration.getOptions()
                          .stream()
                          .filter(e -> removedOptionCodes.contains(e.getCode()))
                          .noneMatch(e -> e.getHidden() == null || !e.getHidden());
    }
    return true;
  }

  private boolean validateAddedOptions
      (List<HealingComponentDto> addedComponents, List<SelectableOptionCodeDto> ccsOptions) {
    if (CollectionUtils.isNotEmpty(addedComponents)) {
      var addedOptionCodes = addedComponents
          .stream()
          .map(HealingComponentDto::getCode)
          .collect(Collectors.toSet());
      return ccsOptions
          .stream()
          .filter(e -> addedOptionCodes.contains(e.getCode()))
          .noneMatch(SelectableOptionCodeDto::isHealing);
    }
    return true;
  }

  @Override
  public long getCountByPortfolioModelNameAndValidity(String customerModelName, LocalDate validFrom,
      LocalDate validTo, long brandId, boolean active) {
    return repository.getCountByCustomerModelNameAndValidFromAndValidToAndBrandIdAndActive(
        customerModelName,
        validFrom, validTo, brandId, active);
  }

  @Override
  public long getCountByPortfolioModelNameAndValidityPeriod(String customerModelName,
      LocalDate validFrom, LocalDate validTo, long brandId, boolean active) {
    return repository.getCountByCustomerModelNameAndValidityRangeAndBrandIdAndActive(
        customerModelName,
        validFrom, validTo, brandId, active);
  }

  @Override
  public void notify(LocalDate referenceDate, List<Long> list) {
    try {
      log.info("Entering notify with reference date: {}, id set request: {}", referenceDate, list);
      var masterData = repository.findAllByActiveEqualsAndIdIn(ACTIVE, list);
      var frameContract = frameContractRepository.findTopByActiveAndBrandName(ACTIVE,
                                                     OmConstants.BWFPS)
                                                 .orElseThrow(EntityNotFoundException::new);
      var emailContacts = contactRepository.findAllByBrandNameAndActive(OmConstants.BWFPS,
                                               ACTIVE)
                                           .stream()
                                           .filter(recipient -> recipient.getEmailRecipientFor()
                                                                         .contains(CSV))
                                           .collect(Collectors.toList());
      var contractNumber = Optional.ofNullable(frameContract.getFrameContractName())
                                   .filter(cn -> cn.chars()
                                                   .allMatch(Character::isDigit))
                                   .map(cn -> cn.split(OmConstants.COLON))
                                   .filter(cn -> cn.length == 2)
                                   .map(pair -> pair[1] + OmConstants.COLON)
                                   .orElse(OmConstants.CONTRACT_NUMBER_PLACEHOLDER);
      var attachments = getAttachments(referenceDate, masterData);
      var portfolioModelNames = masterData.stream()
                                          .map(MasterData::getCustomerModelName)
                                          .toList();
      boolean isMailSent = sendNotifications(masterData, frameContract, emailContacts,
          contractNumber, attachments, portfolioModelNames);
      if (isMailSent) {
        masterData.forEach(MasterData::refreshCsvGenerationDate);
        repository.saveAll(masterData);
      }
    } catch (RuntimeException e) {
      log.error("Exception: notify with reference date: {}, id set request: {}", referenceDate,
          list, e);
      throw new RuntimeException(e);
    }
  }

  @Override
  public MasterData findPortfolioByPortfolioId(long portfolioId) {
    return Optional.ofNullable(repository.findByPortfolioIdAndParentMasterDataIsNull(portfolioId))
                   .flatMap(portfolios -> {
                     if (portfolios.size() > 1) {
                       log.warn("More than one parent portfolio found for portfolioId: {}",
                           portfolioId);
                       throw new RegularBadRequestException(String.format(
                           "More than one portfolio model (parent) found for portfolioId: %s",
                           portfolioId));
                     }
                     return portfolios.stream()
                                      .findFirst();
                   })
                   .orElseThrow(
                       () -> new EntityNotFoundException(OmConstants.PORTFOLIO, portfolioId));
  }

  private boolean sendNotifications(List<MasterData> masterData, FrameContract frameContract,
      List<Contact> emailContacts, String contractNumber,
      List<Attachment> attachments, List<String> portfolioModelNames) {
    try {
      log.info("Entering sending mail notification with attachment");
      emailContacts.forEach(
          clientContact -> notificationService.sendNotification(
              TenderFrameworkContractNotificationEvent.builder()
                                                      .subjectCN(
                                                          frameContract.getFrameContractName())
                                                      .portfolioModelNames(portfolioModelNames)
                                                      .contractNumber(contractNumber)
                                                      .recipient(clientContact.getEmail())
                                                      .isNew(
                                                          masterData.stream()
                                                                    .anyMatch(e -> !isNull(
                                                                        e.getCsvGenerationDate())))
                                                      .attachments(attachments)
                                                      .build()));
      return true;
    } catch (RuntimeException e) {
      log.error("Exception: while sending mail notification", e);
      throw new RuntimeException(e);
    }
  }

  private List<Attachment> getAttachments(LocalDate referenceDate, List<MasterData> masterData) {
    return masterData.stream()
                     .map(md -> Attachment.builder()
                                          .name(String.format(
                                              OmConstants.TENDER_FRAMEWORK_CONTRACT_CSV_FILENAME,
                                              DateTimeFormatter.ofPattern(
                                                                   OmConstants.CSV_FILE_NAME_TIMESTAMP)
                                                               .format(Instant.now()
                                                                              .atZone(ZoneId.of(
                                                                                  OmConstants.BERLIN_TIMEZONE))),
                                              Optional.ofNullable(md.getCustomerModelName())
                                                      .orElse(StringUtils.EMPTY)))
                                          .content(csvExportService.export(emptyList(),
                                              generateCsvContent(md, referenceDate), SEMICOLON))
                                          .build())
                     .toList();
  }

  private List<List<?>> generateCsvContent(MasterData masterData, LocalDate referenceDate) {
    log.info("Entering Csv Content generation.");
    var techData = getTechData(masterData.getCustomerModelName(), masterData.getBrand()
                                                                            .getId());
    var optionalCodesDto = getOptionalCodesDto(masterData);
    var abhOptionsControlTable = getAbhOptionsControlTable(masterData, referenceDate);

    /*  filtering only valid and non-hidden codes */
    var bwfpsConfigOptions = masterData.getConfiguration()
                                       .getOptions()
                                       .stream()
                                       .filter(
                                           option -> option.getValid() && !option.getHidden()
                                       )
                                       .toList();

    var hilfscodeList = calculateHilfsCodeList(bwfpsConfigOptions,
        optionalCodesDto);
    var optionalCodeList = calculateOptionalCodeList(bwfpsConfigOptions,
        optionalCodesDto);

    var brand = masterData.getBrand();
    var targetMarket = !brand.isOrganizationLevelDE() ? brand.getTargetMarket(): MarketUtils.getMarket(
            DEFAULT_LANGUAGE,
            brand.getParsedCountryIsoCode(),
            brand.getParsedTargetMarket()
    );
    var models = ModelUtils.getModels(masterData.getBaumuster(), masterData.getNst());
    var configurationId = masterData.getConfiguration().getConfigurationId();
    var pricingDate = priceProtectionService.getPricingDate(brand, referenceDate, LocalDate.now());

    SelectableConfigurationDto selectableConfigurationDto;
    try {
      selectableConfigurationDto = ccsService.getSelectablesConfig(models, configurationId,
              referenceDate.toString(), pricingDate.toString(), targetMarket);
    } catch (Exception exception) {
      throw new FetchConfigurationException();
    }
    HashMap<String, SelectableOptionCodeDto> selectableConfigurationMap = new HashMap<>();
    selectableConfigurationDto.getVehicleComponents()
            .forEach((key, value) -> selectableConfigurationMap.put(value.getCode(), value));
    var abhOverviewCCS = new ArrayList<AbhOverviewDetails>();
    var abhOverview = calculteAbhOverviewList(bwfpsConfigOptions, abhOptionsControlTable,
            referenceDate, selectableConfigurationMap, abhOverviewCCS);

    List<List<?>> content = new ArrayList<>();
    addTechDataToContent(content, techData);
    addColorCodeToContent(content, bwfpsConfigOptions);
    addPolsterCodeToContent(content, bwfpsConfigOptions);
    addLogoCodeToContent(content, bwfpsConfigOptions);
    addOtherCodeContent(content, bwfpsConfigOptions);
    addHilfsCodesContent(content, hilfscodeList);
    addTransportationCodesContent(content, bwfpsConfigOptions);
    addReturnCostsContent(content, bwfpsConfigOptions);
    var optionalParentCodes = addOptionalCodeContent(optionalCodeList, optionalCodesDto,
        bwfpsConfigOptions);
    addAdditionalOptionalCodesContent(content, optionalParentCodes, optionalCodesDto,
        bwfpsConfigOptions);
    var abhParentCodes = addAbhCodesContent(abhOverview, referenceDate, bwfpsConfigOptions);
    addAdditionalAbhCodesContent(content, abhParentCodes, abhOptionsControlTable,
        bwfpsConfigOptions, abhOverview, referenceDate, abhOverviewCCS);
    return content;
  }

  private TechData getTechData(String customerModelName, long brandId) {
    return techDataRepository.findAllByActiveAndCustomerModelNameAndBrandId(
                                 ACTIVE, customerModelName, brandId)
                             .orElseThrow(EntityNotFoundException::new);
  }

  private List<OptionalCodeDto> getOptionalCodesDto(MasterData masterData) {
    return optionalCodeService.findAllThatMatchBaumuster(masterData.getBaumuster());
  }

  private List<ZwangsVerbindungDto> getAbhOptionsControlTable(MasterData masterData,
      LocalDate referenceDate) {
    return zwangsVerbindungService.findAllThatMatchBaumuster(masterData.getBaumuster(),
        referenceDate);
  }

  /* Tech Data*/
  private void addTechDataToContent(List<List<?>> content, TechData techData) {
    Arrays.stream(TechDataAttributes.values())
          .map(attribute -> {
            String value = Optional.ofNullable(
                                       TechDataAttributes.getAttributeValue(techData, attribute))
                                   .orElse(BLANK);
            return Arrays.asList(
                attribute.name(),
                CSV_GAP,
                value,
                attribute.getDescription(),
                CSV_GAP,
                CSV_GAP,
                CSV_GAP,
                CSV_GAP,
                CSV_GAP,
                CSV_GAP
            );
          })
          .forEach(content::add);
    content.add(IntStream.range(0, BWFPS_CSV_HEADERS.size())
                         .mapToObj(e -> CSV_GAP)
                         .toList());
    content.add(BWFPS_CSV_HEADERS);
  }

  /* 1. Color Code */
  private void addColorCodeToContent(List<List<?>> content, List<SelectableOptionCodeDto> options) {
    options
        .stream()
        .filter(e -> e.getCodeType()
                      .equals(OmConstants.COLOUR_CODE_TYPE))
        .map(e -> Arrays.asList(
            OmConstants.FARBE,
            OmConstants.FARBE,
            OmConstants.COLOR_CODE_PREFIX
                .concat(StringUtils.SPACE)
                .concat(e.getCode()),
            e.getName(),
            options
                .stream()
                .filter(mbvd -> mbvd.getCode()
                                    .equals(e.getCode()))
                .map(SelectableOptionCodeDto::getPriceInformation)
                .findFirst()
                .filter(pi -> pi.getNetPrice() > 0)
                .map(PriceInformationDto::getNetPrice)
                .map(pi -> String.format(
                    OmConstants.BWFPS_CSV_PRICE_PATTERN, pi))
                .orElse(CSV_GAP),
            BooleanUtils.toBoolean(e.getRebatable()) ? OmConstants.LF3
                : OmConstants.LF2,
            CSV_GAP,
            CSV_GAP,
            CSV_GAP,
            CSV_GAP))
        .forEach(content::add);
  }

  /* 2. Polster Code */
  private void addPolsterCodeToContent(List<List<?>> content,
      List<SelectableOptionCodeDto> options) {
    options
        .stream()
        .filter(e -> e.getComponentType()
                      .equals(OmConstants.UPHOLSTERIES))
        .map(e -> Arrays.asList(
            OmConstants.POLSTER,
            OmConstants.POLSTER,
            e.getCode(),
            e.getName(),
            options
                .stream()
                .filter(mbvd -> mbvd.getCode()
                                    .equals(e.getCode()))
                .map(SelectableOptionCodeDto::getPriceInformation)
                .findFirst()
                .filter(pi -> pi.getNetPrice() > 0)
                .map(PriceInformationDto::getNetPrice)
                .map(pi -> String.format(
                    OmConstants.BWFPS_CSV_PRICE_PATTERN, pi))
                .orElse(CSV_GAP),
            nonNull(e.getLegacyCodeType()) ?
                Set.of(OmConstants.ABH_LEGACY_CODE_TYPE, OmConstants.LEGACY_CODE_NINE,
                       OmConstants.HILFSCODE_LEGACY_CODE_TYPE)
                   .contains(e.getLegacyCodeType())
                    ? OmConstants.LF2
                    : e.getLegacyCodeType()
                       .equals(OmConstants.RUCKRUSTUNG_LEGACY_CODE_TYPE)
                        ? OmConstants.LFA
                        : checkCodeType(e)
                : checkCodeType(e),
            CSV_GAP,
            CSV_GAP,
            CSV_GAP,
            CSV_GAP))
        .forEach(content::add);
  }

  /* 3. logo Code */
  private void addLogoCodeToContent(List<List<?>> content, List<SelectableOptionCodeDto> options) {
    options
        .stream()
        .filter(e -> bwfpsProperty.logoCodesLF2()
                                  .contains(e.getCode())
                     || bwfpsProperty.logoCodesLFA()
                                     .contains(e.getCode()))
        .map(e -> Arrays.asList(
            OmConstants.LOGO,
            OmConstants.LOGO,
            e.getCode(),
            e.getName(),
            options
                .stream()
                .filter(mbvd -> mbvd.getCode()
                                    .equals(e.getCode()))
                .map(SelectableOptionCodeDto::getPriceInformation)
                .findFirst()
                .filter(pi -> pi.getNetPrice() > 0)
                .map(PriceInformationDto::getNetPrice)
                .map(pi -> String.format(
                    OmConstants.BWFPS_CSV_PRICE_PATTERN, pi))
                .orElse(CSV_GAP),
            nonNull(e.getLegacyCodeType()) ?
                Set.of(OmConstants.ABH_LEGACY_CODE_TYPE, OmConstants.LEGACY_CODE_NINE,
                       OmConstants.HILFSCODE_LEGACY_CODE_TYPE)
                   .contains(e.getLegacyCodeType())
                    ? OmConstants.LF2
                    : e.getLegacyCodeType()
                       .equals(OmConstants.RUCKRUSTUNG_LEGACY_CODE_TYPE)
                        ? OmConstants.LFA
                        : checkCodeType(e)
                : checkCodeType(e),
            CSV_GAP,
            CSV_GAP,
            CSV_GAP,
            CSV_GAP))
        .forEach(content::add);
  }

  /* 4. Other Code */
  private void addOtherCodeContent(List<List<?>> content, List<SelectableOptionCodeDto> options) {
    options
        .stream()
        .filter(SelectableOptionCodeDto::getSelected)
        .filter(e -> !e.getHidden())
        .filter(e -> !OmConstants.COLOUR_CODE_TYPE
            .equals(e.getCodeType()))
        .filter(e -> !OmConstants.LEGACY_CODES.contains(
            Optional.ofNullable(e.getLegacyCodeType())
                    .orElse(BLANK)))
        .filter(e -> !e.getComponentType()
                       .equals(OmConstants.UPHOLSTERIES))
        .map(e -> Arrays.asList(
            OmConstants.FZG_BASIS,
            OmConstants.FZG_BASIS,
            e.getCode(),
            e.getName(),
            options
                .stream()
                .filter(mbvd -> mbvd.getCode()
                                    .equals(e.getCode()))
                .map(SelectableOptionCodeDto::getPriceInformation)
                .findFirst()
                .filter(pi -> pi.getNetPrice() > 0)
                .map(PriceInformationDto::getNetPrice)
                .map(pi -> String.format(
                    OmConstants.BWFPS_CSV_PRICE_PATTERN, pi))
                .orElse(BLANK),
            e.getCodeType()
             .equals(OmConstants.ZERO_CODE_TYPE) ?
                BooleanUtils.toBoolean(e.getRebatable()) ? OmConstants.LF3
                    : OmConstants.LF2 : OmConstants.CSV_GAP,
            CSV_GAP,
            CSV_GAP,
            CSV_GAP,
            CSV_GAP))
        .forEach(content::add);
  }

  /* 5. HilfsCodes */
  private void addHilfsCodesContent(List<List<?>> content, List<HilfsDetailsCode> hilfscodeList) {
    hilfscodeList.stream()
                 .map(e -> Arrays.asList(
                     OmConstants.FZG_BASIS,
                     OmConstants.FZG_BASIS,
                     e.getMbHilfsCode(),
                     Optional.ofNullable(e.getMbHilfsCodeDescription())
                             .map(this::format)
                             .orElse(StringUtils.EMPTY),
                     Optional.ofNullable(e.getPrice())
                             .filter(pi -> pi.getAmount() > OmConstants.ZERO)
                             .map(PriceDto::getAmount)
                             .map(
                                 price -> String.format(OmConstants.BWFPS_CSV_PRICE_PATTERN, price))
                             .orElse(StringUtils.EMPTY),
                     OmConstants.LF2,
                     CSV_GAP,
                     CSV_GAP,
                     CSV_GAP,
                     CSV_GAP))
                 .forEach(content::add);
  }

  /* 6. Transportation codes */
  private void addTransportationCodesContent(List<List<?>> content,
      List<SelectableOptionCodeDto> options) {
    options
        .stream()
        .filter(e -> !e.getHidden())
        .filter(e -> bwfpsProperty.transportationCodes()
                                  .contains(e.getCode()))
        .filter(SelectableOptionCodeDto::getSelected)
        .map(e -> Arrays.asList(
            OmConstants.FZG_BASIS,
            OmConstants.FZG_BASIS,
            e.getCode(),
            e.getName(),
            Optional.ofNullable(e.getPriceInformation())
                    .map(PriceInformationDto::getNetPrice)
                    .map(pi -> String.format(OmConstants.BWFPS_CSV_PRICE_PATTERN, pi))
                    .orElse(CSV_GAP),
            nonNull(e.getLegacyCodeType()) ?
                Set.of(OmConstants.ABH_LEGACY_CODE_TYPE, OmConstants.LEGACY_CODE_NINE,
                       OmConstants.HILFSCODE_LEGACY_CODE_TYPE)
                   .contains(e.getLegacyCodeType())
                    ? OmConstants.LF2
                    : e.getLegacyCodeType()
                       .equals(OmConstants.RUCKRUSTUNG_LEGACY_CODE_TYPE)
                        ? OmConstants.LFA
                        : checkCodeType(e)
                : checkCodeType(e),
            CSV_GAP,
            CSV_GAP,
            CSV_GAP,
            CSV_GAP))
        .forEach(content::add);
  }

  /* 7. Return costs */
  private void addReturnCostsContent(List<List<?>> content, List<SelectableOptionCodeDto> options) {
    options
        .stream()
        .filter(e -> !e.getHidden())
        .filter(e -> bwfpsProperty.returnCosts()
                                  .contains(e.getCode()))
        .filter(SelectableOptionCodeDto::getSelected)
        .map(e -> Arrays.asList(
            OmConstants.FZG_BASIS,
            OmConstants.FZG_BASIS,
            e.getCode(),
            e.getName(),
            Optional.ofNullable(e.getPriceInformation())
                    .map(PriceInformationDto::getNetPrice)
                    .map(pi -> String.format(OmConstants.BWFPS_CSV_PRICE_PATTERN, pi))
                    .orElse(CSV_GAP),
            nonNull(e.getLegacyCodeType()) ?
                Set.of(OmConstants.ABH_LEGACY_CODE_TYPE, OmConstants.LEGACY_CODE_NINE,
                       OmConstants.HILFSCODE_LEGACY_CODE_TYPE)
                   .contains(e.getLegacyCodeType())
                    ? OmConstants.LF2
                    : e.getLegacyCodeType()
                       .equals(OmConstants.RUCKRUSTUNG_LEGACY_CODE_TYPE)
                        ? OmConstants.LFA
                        : checkCodeType(e)
                : checkCodeType(e),
            CSV_GAP,
            CSV_GAP,
            CSV_GAP,
            CSV_GAP))
        .forEach(content::add);
  }

  /* 8.Optional Code */
  private List<List<String>> addOptionalCodeContent(List<OptionalDetailsCode> optionalCodeList,
      List<OptionalCodeDto> optionalCodesDto,
      List<SelectableOptionCodeDto> options) {
    return optionalCodeList.stream()
                           .filter(
                               e -> e.getMbOptionalCodeType()
                                     .equals(String.valueOf(OmConstants.STANDARD_OPTION_CODE)))
                           .filter(e -> optionalCodesDto.stream()
                                                        .anyMatch(code -> code.getBwfpsCode()
                                                                              .equals(
                                                                                  e.getBwfpsCode())))
                           .map(e -> Arrays.asList(
                               optionalCodesDto.stream()
                                               .filter(code -> code.getBwfpsCode()
                                                                   .equals(e.getBwfpsCode()))
                                               .findFirst()
                                               .map(OptionalCodeDto::getBwfpsCode)
                                               .filter(StringUtils::isNotBlank)
                                               .orElse(CSV_GAP),
                               optionalCodesDto.stream()
                                               .filter(code -> code.getBwfpsCodeDescription()
                                                                   .equals(
                                                                       e.getBwfpsCodeDescription()))
                                               .findFirst()
                                               .map(OptionalCodeDto::getBwfpsCodeDescription)
                                               .map(this::format)
                                               .filter(StringUtils::isNotBlank)
                                               .orElse(CSV_GAP),
                               Optional.ofNullable(e.getMbOptionalCode())
                                       .map(this::format)
                                       .orElse(StringUtils.EMPTY),
                               Optional.ofNullable(e.getMbCodeDescription())
                                       .map(this::format)
                                       .orElse(StringUtils.EMPTY),
                               options
                                   .stream()
                                   .filter(mbvd -> mbvd.getCode()
                                                       .equals(e.getMbOptionalCode()))
                                   .map(SelectableOptionCodeDto::getPriceInformation)
                                   .findFirst()
                                   .filter(pi -> pi.getNetPrice() > 0)
                                   .map(PriceInformationDto::getNetPrice)
                                   .map(pi -> String.format(
                                       OmConstants.BWFPS_CSV_PRICE_PATTERN, pi))
                                   .orElse(CSV_GAP),
                               options
                                   .stream()
                                   .filter(mbvd -> mbvd.getCode()
                                                       .equals(e.getMbOptionalCode()))
                                   .findFirst()
                                   .map(mbvd -> checkCodeType(mbvd))
                                   .orElse(OmConstants.CSV_GAP),
                               CSV_GAP,
                               CSV_GAP,
                               CSV_GAP,
                               CSV_GAP
                           ))
                           .collect(Collectors.toList());
  }

  /* 9.Additional optional codes */
  private void addAdditionalOptionalCodesContent(List<List<?>> content,
      List<List<String>> optionalParentCodes,
      List<OptionalCodeDto> optionalCodesDto,
      List<SelectableOptionCodeDto> options) {
    optionalParentCodes.forEach(codeList -> {
      var bwfpsCode = codeList.get(0);
      var bwfpsCodeDescription = codeList.get(1);
      var hilfsCode = codeList.get(2);

      optionalCodesDto.stream()
                      .filter(e -> hilfsCode.equals(e.getMbOptionalCode()))
                      .findFirst()
                      .ifPresentOrElse(
                          (optionalCode) -> {
                            var omitted = Optional.ofNullable(optionalCode.getOmittedCodes())
                                                  .map(CodesDto::getCodes)
                                                  .orElse(Collections.emptyList());
                            var related = Optional.ofNullable(optionalCode.getRelatedCodes())
                                                  .map(CodesDto::getCodes)
                                                  .orElse(Collections.emptyList());

                            log.info(
                                "Optional codes for hilfsCode: {} were fround omitted: {}, related: {}",
                                hilfsCode, omitted, related);

                            codeList.set(7, omitted.stream()
                                                   .findFirst()
                                                   .orElse(CSV_GAP));
                            content.add(codeList);

                            var pairs = zipToKeyValue(omitted.stream()
                                                             .skip(1)
                                                             .collect(Collectors.toList()),
                                related);
                            pairs.forEach((keyValue) ->
                                content.add(
                                    Arrays.asList(
                                        bwfpsCode,
                                        bwfpsCodeDescription,
                                        keyValue.getValue(),
                                        options
                                            .stream()
                                            .filter(e -> e.getCode()
                                                          .equals(keyValue.getValue()))
                                            .map(SelectableOptionCodeDto::getName)
                                            .findFirst()
                                            .orElse(CSV_GAP),
                                        options
                                            .stream()
                                            .filter(e -> e.getCode()
                                                          .equals(keyValue.getValue()))
                                            .map(SelectableOptionCodeDto::getPriceInformation)
                                            .findFirst()
                                            .filter(pi -> pi.getNetPrice() > 0)
                                            .map(PriceInformationDto::getNetPrice)
                                            .map(pi -> String.format(
                                                OmConstants.BWFPS_CSV_PRICE_PATTERN, pi))
                                            .orElse(CSV_GAP),
                                        options
                                            .stream()
                                            .filter(mbvd -> mbvd.getCode()
                                                                .equals(
                                                                    keyValue.getValue()))
                                            .findFirst()
                                            .map(mbvd ->
                                                nonNull(mbvd.getLegacyCodeType())
                                                    ? Set.of(
                                                             OmConstants.ABH_LEGACY_CODE_TYPE,
                                                             OmConstants.LEGACY_CODE_NINE,
                                                             OmConstants.HILFSCODE_LEGACY_CODE_TYPE)
                                                         .contains(
                                                             mbvd.getLegacyCodeType())
                                                    ? OmConstants.LF2
                                                    : mbvd.getLegacyCodeType()
                                                          .equals(
                                                              OmConstants.RUCKRUSTUNG_LEGACY_CODE_TYPE)
                                                        ? OmConstants.LFA
                                                        : checkCodeType(mbvd)
                                                    : checkCodeType(mbvd))
                                            .orElse(OmConstants.CSV_GAP),
                                        CSV_GAP,
                                        keyValue.getKey(),
                                        CSV_GAP,
                                        CSV_GAP)
                                )
                            );
                          },
                          () -> {
                            log.info("Optional codes for hilfsCode: {} were not fround", hilfsCode);
                            codeList.set(7, CSV_GAP);
                            content.add(codeList);
                          });
    });
  }

  /* 10. ABH Codes */
  private List<List<String>> addAbhCodesContent(List<AbhOverviewDetails> abhOverview,
      LocalDate referenceDate, List<SelectableOptionCodeDto> options) {
    var dtf = DateTimeFormatter.ofPattern(OmConstants.YYYY_MM_DD);
    return abhOverview.stream()
                      .filter(e -> !bwfpsProperty.returnCosts()
                                                 .contains(e.getAbhCode()))
                      .filter(e -> !bwfpsProperty.transportationCodes()
                                                 .contains(e.getAbhCode()))
                      .filter(e -> !(bwfpsProperty.logoCodesLF2()
                                                  .contains(e.getAbhCode())
                                     || bwfpsProperty.logoCodesLFA()
                                                     .contains(e.getAbhCode())))
                      .filter(e ->
                          Optional.ofNullable(e.getOfferValidFrom())
                                  .filter(StringUtils::isNotBlank)
                                  .map(validFrom -> LocalDate.parse(e.getOfferValidFrom(), dtf)
                                                             .isBefore(referenceDate))
                                  .orElse(false) &&
                          Optional.ofNullable(e.getOfferValidTo())
                                  .filter(StringUtils::isNotBlank)
                                  .map(validTo -> LocalDate.parse(validTo, dtf)
                                                           .isAfter(referenceDate))
                                  .orElse(false))
                      .map(e -> Arrays.asList(
                          Optional.ofNullable(e.getBwfpsCode())
                                  .filter(StringUtils::isNotBlank)
                                  .orElse(CSV_GAP),
                          Optional.ofNullable(e.getBwfpsCodeDescription())
                                  .map(this::format)
                                  .orElse(StringUtils.EMPTY),
                          e.getAbhCode(),
                          Optional.ofNullable(e.getName())
                                  .map(this::format)
                                  .orElse(StringUtils.EMPTY),
                          Optional.ofNullable(e.getCustomerPrice())
                                  .filter(pi -> pi > 0)
                                  .map(price -> String.format(OmConstants.BWFPS_CSV_PRICE_PATTERN,
                                      price))
                                  .orElse(StringUtils.EMPTY),
                          options
                              .stream()
                              .filter(mbvd -> mbvd.getCode()
                                                  .equals(e.getAbhCode()))
                              .findFirst()
                              .map(mbvd -> Set.of(OmConstants.ABH_LEGACY_CODE_TYPE,
                                                  OmConstants.LEGACY_CODE_NINE)
                                              .contains(mbvd.getLegacyCodeType())
                                  ? OmConstants.LF2 : mbvd.getLegacyCodeType()
                                                          .equals(
                                                              OmConstants.RUCKRUSTUNG_LEGACY_CODE_TYPE)
                                  ? OmConstants.LFA : OmConstants.CSV_GAP)
                              .orElse(OmConstants.CSV_GAP),
                          CSV_GAP,
                          CSV_GAP,
                          Optional.ofNullable(e.getAbhCodeLf())
                                  .filter(OmConstants.LFA::equals)
                                  .map(lf -> OmConstants.BWFPS_IGNORE_OPTION)
                                  .orElse(StringUtils.EMPTY),
                          CSV_GAP))
                      .collect(Collectors.toList());
  }

  /* 11. Additional ABH Codes */
  private void addAdditionalAbhCodesContent(List<List<?>> content,
                                            List<List<String>> abhParentCodes,
                                            List<ZwangsVerbindungDto> abhOptionsControlTable,
                                            List<SelectableOptionCodeDto> options,
                                            List<AbhOverviewDetails> abhOverview,
                                            LocalDate referenceDate,
                                            List<AbhOverviewDetails> abhOverviewCCS) {
    abhParentCodes.forEach(codeList -> {
      var bwfpsCode = codeList.get(0);
      var bwfpsCodeDescription = codeList.get(1);
      var abhCode = codeList.get(2);
      if (bwfpsCode != null && !bwfpsCode.equals(OmConstants.WILDCARD)) {
        content.add(codeList);
      }
      abhOptionsControlTable.stream()
                            .filter(e -> abhCode.equals(e.getAbhCode()))
                            .findFirst()
                            .ifPresent(code -> {
                              var omitted = Optional.ofNullable(code.getOmittedCodes())
                                                    .map(CodesDto::getCodes)
                                                    .orElse(Collections.emptyList());
                              var related = Optional.ofNullable(code.getRelatedCodes())
                                                    .map(CodesDto::getCodes)
                                                    .orElse(Collections.emptyList());
                              log.info(
                                  "Abh codes for abhCode: {} were fround omitted: {}, related: {}",
                                  abhCode, omitted, related);
                              var pairs = zipToKeyValue(omitted, related);
                              pairs.forEach((keyValue) ->
                                  content.add(
                                      Arrays.asList(
                                          bwfpsCode,
                                          bwfpsCodeDescription,
                                          keyValue.getValue(),
                                          options
                                              .stream()
                                              .filter(e -> e.getCode()
                                                            .equals(keyValue.getValue()))
                                              .map(SelectableOptionCodeDto::getName)
                                              .findFirst()
                                              .orElse(CSV_GAP),
                                          getFormattedPrice(abhOverview, abhOverviewCCS, referenceDate, keyValue),
                                          options
                                              .stream()
                                              .filter(e -> e.getCode()
                                                            .equals(keyValue.getValue()))
                                              .findFirst()
                                              .map(mbvd -> nonNull(mbvd.getLegacyCodeType())
                                                  ? Set.of(OmConstants.ABH_LEGACY_CODE_TYPE,
                                                           OmConstants.LEGACY_CODE_NINE,
                                                           OmConstants.HILFSCODE_LEGACY_CODE_TYPE)
                                                       .contains(mbvd.getLegacyCodeType())
                                                  ? OmConstants.LF2
                                                  : mbvd.getLegacyCodeType()
                                                        .equals(
                                                            OmConstants.RUCKRUSTUNG_LEGACY_CODE_TYPE)
                                                      ? OmConstants.LFA
                                                      : checkCodeType(mbvd)
                                                  : checkCodeType(mbvd))
                                              .orElse(CSV_GAP),
                                          CSV_GAP,
                                          keyValue.getKey(),
                                          CSV_GAP,
                                          CSV_GAP)
                                  )
                              );
                            });
    });
  }

  private String getFormattedPrice(List<AbhOverviewDetails> abhOverview,
                                   List<AbhOverviewDetails> abhOverviewCCS,
                                   LocalDate referenceDate,
                                   KeyValue<String, String> keyValue) {
    var dtf = DateTimeFormatter.ofPattern(OmConstants.YYYY_MM_DD);
    return abhOverview.stream()
            .filter(e ->
                    Optional.ofNullable(e.getOfferValidFrom())
                            .filter(StringUtils::isNotBlank)
                            .map(validFrom -> LocalDate.parse(
                                            e.getOfferValidFrom(), dtf)
                                    .isBefore(
                                            referenceDate))
                            .orElse(false) &&
                            Optional.ofNullable(
                                            e.getOfferValidTo())
                                    .filter(
                                            StringUtils::isNotBlank)
                                    .map(
                                            validTo -> LocalDate.parse(
                                                            validTo, dtf)
                                                    .isAfter(
                                                            referenceDate))
                                    .orElse(false))
            .filter(e -> !(bwfpsProperty.logoCodesLF2()
                    .contains(
                            e.getAbhCode())
                    || bwfpsProperty.logoCodesLFA()
                    .contains(
                            e.getAbhCode())))
            .filter(e -> e.getAbhCode()
                    .equals(keyValue.getValue()))
            .filter(e -> e.getCustomerPrice() > 0)
            .findFirst()
            .map(e -> String.format(
                    OmConstants.BWFPS_CSV_PRICE_PATTERN,
                    e.getCustomerPrice()))
            .orElse(
                    abhOverviewCCS.stream()
                            .filter(e -> e.getAbhCode()
                                    .equals(keyValue.getValue()))
                            .filter(e -> e.getCustomerPrice() > 0)
                            .findFirst()
                            .map(e -> String.format(
                                    OmConstants.BWFPS_CSV_PRICE_PATTERN,
                                    e.getCustomerPrice()))
                            .orElse(StringUtils.EMPTY)
            );
  }

  private List<HilfsDetailsCode> calculateHilfsCodeList(
      List<SelectableOptionCodeDto> optionCodesSecondCall, List<OptionalCodeDto> optionalCodesDto) {
    return optionCodesSecondCall.stream()
                                .filter(SelectableOptionCodeDto::getSelected)
                                .filter(e -> !e.getHidden())
                                .filter(e -> OmConstants.HILFSCODE_LEGACY_CODE_TYPE.equals(
                                    Optional.ofNullable(e.getLegacyCodeType())
                                            .orElse(BLANK)))
                                .map(e -> {
                                  var optionFromControlTable = findOption(optionalCodesDto,
                                      e.getCode());
                                  return HilfsDetailsCode.builder()
                                                         .mbHilfsCode(e.getCode())
                                                         .mbHilfsCodeDescription(e.getName())
                                                         .bwfpsHilfscode(Optional.ofNullable(
                                                                                     optionFromControlTable)
                                                                                 .map(
                                                                                     OptionalCodeDto::getBwfpsCode)
                                                                                 .orElse(BLANK))
                                                         .bwfpsCodeDescription(Optional.ofNullable(
                                                                                           optionFromControlTable)
                                                                                       .map(
                                                                                           OptionalCodeDto::getBwfpsCodeDescription)
                                                                                       .orElse(
                                                                                           BLANK))
                                                         .price(Optional.ofNullable(
                                                                            e.getPriceInformation())
                                                                        .map(
                                                                            pi -> PriceDto.builder()
                                                                                          .amount(
                                                                                              pi.getNetPrice())
                                                                                          .unit(
                                                                                              pi.getCurrency())
                                                                                          .build())
                                                                        .orElse(PriceDto.builder()
                                                                                        .build()))
                                                         .omittedCodes(Optional.ofNullable(
                                                                                   optionFromControlTable)
                                                                               .map(
                                                                                   option -> Optional.ofNullable(
                                                                                                         option.getOmittedCodes())
                                                                                                     .filter(
                                                                                                         oc -> CollectionUtils.isNotEmpty(
                                                                                                             oc.getCodes()))
                                                                                                     .map(
                                                                                                         CodesDto::getCodes)
                                                                                                     .orElse(
                                                                                                         Collections.emptyList()))
                                                                               .orElse(
                                                                                   Collections.emptyList()))
                                                         .build();
                                })
                                .toList();
  }

  private OptionalCodeDto findOption(List<OptionalCodeDto> listOfControlTableCodes, String code) {
    return listOfControlTableCodes.stream()
                                  .filter(e -> e.getMbOptionalCode()
                                                .equals(code))
                                  .findFirst()
                                  .orElse(null);
  }

  private String format(String input) {
    return input.replaceAll("\\r\\n|\\r|\\n|\\t", StringUtils.EMPTY);
  }

  private List<OptionalDetailsCode> calculateOptionalCodeList(
      List<SelectableOptionCodeDto> optionCodesSecondCall, List<OptionalCodeDto> optionalCodesDto) {
    return optionCodesSecondCall.stream()
                                .filter(e -> !e.getHidden())
                                .filter(e -> !e.getComponentType()
                                               .equals(OmConstants.UPHOLSTERIES))
                                .filter(e -> OmConstants.COLOUR_CODE_TYPE
                                                 .equals(e.getCodeType())
                                             || OmConstants.ZERO_CODE_TYPE.equals(e.getCodeType()))
                                .filter(e -> !e.getSelected())
                                .filter(e -> !OmConstants.LEGACY_CODES
                                    .contains(Optional.ofNullable(e.getLegacyCodeType())
                                                      .orElse(BLANK)))
                                .map(e -> {
                                  var optionFromControlTable = findOption(optionalCodesDto,
                                      e.getCode());
                                  return OptionalDetailsCode.builder()
                                                            .mbOptionalCode(e.getCode())
                                                            .mbOptionalCodeType(e.getCodeType())
                                                            .mbCodeDescription(e.getName())
                                                            .bwfpsCode(
                                                                Optional.ofNullable(
                                                                            optionFromControlTable)
                                                                        .map(
                                                                            OptionalCodeDto::getBwfpsCode)
                                                                        .orElse(BLANK))
                                                            .bwfpsCodeDescription(
                                                                Optional.ofNullable(
                                                                            optionFromControlTable)
                                                                        .map(
                                                                            OptionalCodeDto::getBwfpsCodeDescription)
                                                                        .orElse(BLANK))
                                                            .optionListPrice(Optional.ofNullable(
                                                                                         e.getPriceInformation())
                                                                                     .map(
                                                                                         priceInfo -> PriceDto.builder()
                                                                                                              .amount(
                                                                                                                  priceInfo.getNetPrice())
                                                                                                              .unit(
                                                                                                                  OmConstants.DEFAULT_CURRENCY)
                                                                                                              .build())
                                                                                     .orElse(null))
                                                            .omittedCodes(Optional.ofNullable(
                                                                                      optionFromControlTable)
                                                                                  .map(
                                                                                      option -> Optional.ofNullable(
                                                                                                            option.getOmittedCodes())
                                                                                                        .filter(
                                                                                                            oc -> CollectionUtils.isNotEmpty(
                                                                                                                oc.getCodes()))
                                                                                                        .map(
                                                                                                            CodesDto::getCodes)
                                                                                                        .orElse(
                                                                                                            Collections.emptyList()))
                                                                                  .orElse(
                                                                                      Collections.emptyList()))
                                                            .build();
                                })
                                .toList();
  }

  private <K, V> List<KeyValue<K, V>> zipToKeyValue(List<K> keys, List<V> values) {
    return IntStream.range(0, Math.max(keys.size(), values.size()))
                    .boxed()
                    .map(index -> new KeyValue<>(
                        Optional.of(index)
                                .filter(idx -> idx < keys.size())
                                .map(keys::get)
                                .orElse(null),
                        Optional.of(index)
                                .filter(idx -> idx < values.size())
                                .map(values::get)
                                .orElse(null)))
                    .collect(Collectors.toList());
  }

  private List<AbhOverviewDetails> calculteAbhOverviewList(List<SelectableOptionCodeDto> abhOptions,
                                                           List<ZwangsVerbindungDto> abhOptionsControlTable,
                                                           LocalDate referenceDate,
                                                           HashMap<String, SelectableOptionCodeDto> selectableConfigurationMap,
                                                           List<AbhOverviewDetails> abhOverviewCCS) {
    var abhOverview = new ArrayList<AbhOverviewDetails>();
    abhOptions.forEach(
            abhOption -> {
              var condition1 = !abhOption.getHidden();
              var legacyCodeType = Optional.ofNullable(abhOption.getLegacyCodeType())
                      .orElse(BLANK);
              var condition2 = legacyCodeType.equals(OmConstants.ABH_LEGACY_CODE_TYPE)
                      || legacyCodeType.equals(OmConstants.RUCKRUSTUNG_LEGACY_CODE_TYPE)
                      || legacyCodeType.equals(OmConstants.LEGACY_CODE_NINE);
              var condition3 = !abhOptionsControlTable.stream()
                      .filter(option ->
                              option.getOrderAvailable() != null
                                      && !option.getOrderAvailable())
                      .map(ZwangsVerbindungDto::getAbhCode)
                      .toList()
                      .contains(abhOption.getCode());
              var zw = findOptionInAbhControlTable(abhOption.getCode(), abhOptionsControlTable,
                      referenceDate, selectableConfigurationMap);
              var abhOverviewDetails = AbhOverviewDetails.builder()
                      .abhCode(abhOption.getCode())
                      .name(abhOption.getName())
                      .customerPrice(zw.getAbhPrice())
                      .bwfpsCode(zw.getBwCode())
                      .bwfpsCodeDescription(zw.getBwfpsCodeDescription())
                      .abhCodeLf(zw.getAbhCodeLF())
                      .abhPartner(zw.getAbhPartner())
                      .offerNumber(zw.getOfferNumber())
                      .offerValidFrom(
                              Optional.ofNullable(zw.getOfferValidFrom())
                                      .map(LocalDate::toString)
                                      .orElse(BLANK))
                      .offerValidTo(
                              Optional.ofNullable(zw.getOfferValidTo())
                                      .map(LocalDate::toString)
                                      .orElse(BLANK))
                      .build();
              if(condition1 && condition2 && condition3) {
                abhOverview.add(abhOverviewDetails);
              } else {
                abhOverviewCCS.add(abhOverviewDetails);
              }
            }
    );
    return abhOverview;
  }

  private ZwangsVerbindungDto findOptionInAbhControlTable(String code,
                                                          List<ZwangsVerbindungDto> table,
                                                          LocalDate referenceDate,
                                                          HashMap<String, SelectableOptionCodeDto> selectableConfigurationMap) {
    List<ZwangsVerbindungDto> zwList = table.stream()
                                            .filter(e -> e.getAbhCode()
                                                          .equals(code) && calculateValidity(e,
                                                referenceDate))
                                            .toList();
    if (zwList.size() > 1) {
      log.error("Multiple ABH Codes Covered Validity Period: " + code);
    }
    return zwList.stream()
                 .filter(e -> e.getAbhCode()
                               .equals(code))
                 .findFirst()
                 .orElse(ZwangsVerbindungDto.builder()
                                            .abhCode(BLANK)
                                            .abhPrice(getCustomerPrice(selectableConfigurationMap, code))
                                            .bwCode(BLANK)
                                            .bwDescription(BLANK)
                                            .customerPrice(BLANK)
                                            .leasingFactor(BLANK)
                                            .regieprice(null)
                                            .leasingFactor(BLANK)
                                            .abhPartner(BLANK)
                                            .offerNumber(BLANK)
                                            .offerValidFrom(referenceDate.minusDays(1L))
                                            .offerValidTo(referenceDate.plusDays(1L))
                                            .build());
  }

  private Double getCustomerPrice(HashMap<String, SelectableOptionCodeDto> selectableConfigurationMap, String code) {
    var codeInfo = selectableConfigurationMap.get(code);
    return (codeInfo == null) ? 0d : codeInfo.getPriceInformation().getNetPrice();
  }

  private boolean calculateValidity(ZwangsVerbindungDto zw, LocalDate referenceDate) {
    return StringUtils.isNotBlank(Optional.ofNullable(zw.getOfferValidFrom())
                                          .map(LocalDate::toString)
                                          .orElse(BLANK)) &&
           StringUtils.isNotBlank(Optional.ofNullable(zw.getOfferValidTo())
                                          .map(LocalDate::toString)
                                          .orElse(BLANK)) &&
           StringUtils.isNotBlank(referenceDate.toString()) &&
           !zw.getOfferValidFrom()
              .isAfter(referenceDate) &&
           !zw.getOfferValidTo()
              .isBefore(referenceDate);
  }

  @Override
  public void optionalCodeJob() {
    brandRepository.findAllByActive(ACTIVE)
                   .forEach(brand -> {
                     LogUtil.logStartWithBrandId(PROCESS_NIGHTLY_OPTIONAL_CODE_JOB, brand.getId());
                     log.info("optional code fetch job for brandId:{}", brand.getId());
                     getOptionalCodes(brand.getId());
                     LogUtil.logEnd();
                   });
  }

  @Override
  @SneakyThrows
  public List<PortfolioOptionalCodesDto> getOptionalCodes(long brandId) {
    List<PortfolioOptionalCodesDto> optionalCodesDtoList = new CopyOnWriteArrayList<>();
    var portfolios = repository.findAllBuildableActiveMasterData(brandId,
        MasterDataType.SALES_TYPES, ACTIVE, true);
    log.info("{} portfolio were retrieved", portfolios.size());
    var latch = new CountDownLatch(portfolios.size());
    portfolios.forEach(portfolio -> orderRequestValidationService.findByRangeAndBrandIdAndActive(portfolio.getRange(),
                                     portfolio.getBrand()
                                              .getId(), ACTIVE)
                                 .map(OrderRequestValidation::getRequestedDeliveryLeadTime)
                                 .ifPresentOrElse(requestedDeliveryLeadTime -> {
                                   var optionalCodeFetchWorkerThread = new OptionalCodeFetchWorkerThread(
                                       ccsService, steeringCodeService,
                                       portfolio, requestedDeliveryLeadTime, optionalCodesDtoList,
                                       optionalCodesProperty,
                                       latch);
                                   executor.execute(optionalCodeFetchWorkerThread);
                                 }, () -> {
                                   boolean oldOptionalCodeUpdateFlag = portfolio.isOptionalCodeUpdate();
                                   portfolio.setOptionalCodeUpdate(false);
                                   latch.countDown();
                                   updateAuditFieldsForOptionalCodeJob(oldOptionalCodeUpdateFlag, portfolio);
                                 }));
    latch.await();
    updatePortfoliosUsingStatelessSession(brandId, portfolios);
    return optionalCodesDtoList.stream()
                               .sorted(
                                   comparing(PortfolioOptionalCodesDto::getBaumuster)
                                       .thenComparing(
                                           PortfolioOptionalCodesDto::getTypeRestrictionsString))
                               .toList();
  }

  private void updatePortfoliosUsingStatelessSession(long brandId, List<MasterData> portfolios) {
      Transaction tx = null;
      StatelessSession statelessSession = null;
      try {
        statelessSession = sessionFactory.openStatelessSession();
        tx = statelessSession.beginTransaction();
        for (MasterData md : portfolios) {
          statelessSession.update(md);
        }
        tx.commit();
      } catch (Exception exp) {
        log.error("Exception during optional code job for brandId {} with message {}", brandId, Arrays.toString(exp.getStackTrace()));
        throw exp;
      } finally {
        try {
          if (statelessSession != null)
            statelessSession.close();
        }catch (Exception e)
        {
          log.error("Failed to close session", e);
        }
      }
  }

  @Override
  @SneakyThrows
  public List<PortfolioOptionalCodesDto> updateOptionalCodes(
      List<PortfolioOptionalCodesDto> optionalCodes) {
    var latch = new CountDownLatch(optionalCodes.size());
    optionalCodes.forEach(optionalCode -> {
      var masterData = findById(optionalCode.getId());
      var optionalCodeUpdateWorkerThread = new OptionalCodeUpdateWorkerThread(repository,
          masterData, optionalCode, latch);
      executor.execute(optionalCodeUpdateWorkerThread);
    });
    latch.await();
    return optionalCodes;
  }

  @Override
  public long editPortfolio(long masterDataId, PortfolioCreateOrEditRequest request) {
    var portfolio = findById(masterDataId);
    var brand = portfolio.getBrand();

    if(Objects.isNull(portfolio.getParentMasterData())) {
        validatePortfolioNameAndValidityPeriod(brand.getId(), portfolio.getId(), request);
    }
    var isFixedPrice = Objects.nonNull(request.getFixedPrice());
    var configuration = portfolio.getConfiguration();
    var contractPrice = NetPriceCalculatorUtil.calculateWithFixedCheck(isFixedPrice,
        configuration.getBasePrice(), request.getBaseVehicleDiscount(),
        request.getSpecialEquipmentDiscount(), request.getFixedPrice(), configuration.getOptions());

    var updatedPortfolio = portfolio.toBuilder()
                                    .fixedPrice(request.getFixedPrice())
                                    .validFrom(request.getValidFrom())
                                    .validTo(request.getValidTo())
                                    .discountBaseVehicle(request.getBaseVehicleDiscount())
                                    .discountEquipment(request.getSpecialEquipmentDiscount())
                                    .customerModelName(request.getPortfolioModelName())
                                    .build();

    configuration.setContractPrice(contractPrice.doubleValue());
    var saved = save(updatedPortfolio);

    repository.findAllByActiveAndTypeAndParentMasterData_Id(ACTIVE,
                  MasterDataType.TEMPLATES.getTypeId(),
                  saved.getId())
              .forEach(template -> editPortfolio(template.getId(), request));

    return saved.getId();
  }

  @Override
  public List<String> getFilterOptions(long brandId, MasterDataType type, boolean current,
      String columnName) {
    return repository.getDistinctValuesByColumnNameAndMasterDateTypeAndActiveAndBrand_Id(columnName,
        type, current, brandId);
  }

  @Override
  public Long getExistingBaumusterCount(List<String> baumuster, long brandId) {
    return repository.countAllByBaumusterAndBrandIdAndActive(baumuster, brandId);
  }

  private void validatePortfolioNameAndValidityPeriod(long brandId, long portfolioId,
      PortfolioCreateOrEditRequest request) {
    repository.findAllByActiveAndBrand_IdAndIdNotAndType(ACTIVE, brandId, portfolioId, MasterDataType.SALES_TYPES.getTypeId())
              .stream()
              .filter(md ->
                  md.getCustomerModelName()
                    .equals(request.getPortfolioModelName()) &&
                  doPeriodsOverlap(md.getValidFrom(), md.getValidTo(), request.getValidFrom(),
                      request.getValidTo()))
              .findFirst()
              .ifPresent(md -> {
                throw new RegularBadRequestException(
                    "Validity Period of the same Portfolio Model Name should not be overlapping");
              });
  }

  private String checkCodeType(SelectableOptionCodeDto option) {
    return Set.of(OmConstants.COLOUR_CODE_TYPE, OmConstants.ZERO_CODE_TYPE)
              .contains(option.getCodeType())
        ? BooleanUtils.toBoolean(option.getRebatable())
        ? OmConstants.LF3
        : OmConstants.LF2 : OmConstants.CSV_GAP;
  }

  @Override
  public void mddNotificationJob() {
    LogUtil.logStart(PROCESS_NIGHTLY_NOTIFICATION_JOB);
    var masterDataList = repository.fetchAllActivePortfolios();
    log.info("Total portfolios: {}", masterDataList.size());
    HashMap<Long, MDDCount> map = new HashMap<>();
    masterDataList.forEach(
            masterData -> {

              var brandId = masterData.getBrand()
                      .getId();
              var value = map.getOrDefault(brandId, new MDDCount());
              value.process(masterData);
              map.put(brandId, value);
            }
    );
    log.info("Order Amendment Settting Check: {}");
    var orderAmendmentSettingList  = orderAmendmentSettingsService.getOrderAmendmentSettingsList();

    var configChangeBrandIds = orderAmendmentSettingList.stream()
    													.filter(e -> e.getDeltaWeightChange() || e.getColorCodeChange() || e.getOptionsCodeChange())
    													.map(e -> e.getBrand().getId())
    													.toList();
    log.info("Configuration change brandids : {}", configChangeBrandIds.size());
    var typeChangeBrandIds = orderAmendmentSettingList.stream()
														.filter(e -> e.getNstChange() || e.getSteeringChange() || e.getWheelbaseChange())
														.map(e -> e.getBrand().getId())
														.toList();
    log.info("Type change brandids : {}", typeChangeBrandIds.size());
	if (!typeChangeBrandIds.isEmpty()) {
		var typeChangeresult = orderService.fetchOrderCountForTypeChangeByBrandID(typeChangeBrandIds);
		 log.info("Type change count : {}", typeChangeresult.size());
		if (!typeChangeresult.isEmpty()) {
			var typeChangeOrderList = mapToDTO(typeChangeresult);
			typeChangeOrderList.forEach(orderCount -> {
				var brandId = orderCount.getBrandId();
				var count = orderCount.getOrderCount();
				var value = map.getOrDefault(brandId, new MDDCount());
				value.addTypeChangeCount(count);
				map.put(brandId, value);
			});
		}
	}
	if (!configChangeBrandIds.isEmpty()) {
		var configChangeresult = orderService.fetchOrderCountForConfigChangeByBrandID(configChangeBrandIds);
		log.info("Config change count : {}", configChangeresult.size());
		if (!configChangeresult.isEmpty()) {
			var configChangeOrderList = mapToDTO(configChangeresult);
			configChangeOrderList.forEach(orderCount -> {
				var brandId = orderCount.getBrandId();
				var count = orderCount.getOrderCount();
				var value = map.getOrDefault(brandId, new MDDCount());
				value.addConfigChangeCount(count);
				map.put(brandId, value);
			});
		}
	}
    map.forEach(
            (brandId, response) -> {
              log.info("Current state for the brandId: {} is: {}", brandId, response);
              populateNotifications(1L, brandId, response.getNotSuccessful(), 2);
              populateNotifications(2L, brandId, response.getNotExecuted(), 2);
              if(Boolean.TRUE.equals(response.getOptionalCodeUpdate())) {
                populateNotifications(3L, brandId, 0, 1);
              }
              populateNotifications(4L, brandId, response.getValidityEnds(), 2);
              populateNotifications(21L, brandId, response.getTypeChange(), 2);
              populateNotifications(22L, brandId, response.getConfigurationChange(), 2);
            }
    );
    LogUtil.logEnd();
  }

  void populateNotifications(Long typeId, Long brandId, Integer count, Integer counterType) {
    userNotificationService.saveNotification(
            typeId, brandId, "Nightly Job", String.valueOf(count), counterType
    );
  }

  @Override
	public MasterData findAllByPortfolioIdAndActive(Long portfolioId, boolean active) {
		return repository.findByPortfolioIdAndActive(portfolioId, active);
	}

  @Override
  public MasterData findByPortfolioIdAndBrandIdAndActive(Long portfolioId, Long brandId, boolean active) {
    return repository.findByPortfolioIdAndBrandIdAndActive(portfolioId, brandId, active)
            .orElseThrow(() -> new EntityNotFoundException(portfolioId + " portfolio"));
  }

	@Override
	public void updateMasterData(Long brandId, List<Long> portfolioId) {	
		log.info("Update masterdata price:{} : {} " + brandId, portfolioId);
		var portfolios =
		        isEmpty(portfolioId) ?
		        	repository.findAllByBrandIdAndActive(brandId, ACTIVE)	:
		            repository.findAllByBrandIdAndActiveAndPortfolioIdIn(brandId, ACTIVE, portfolioId);
		if (nonNull(portfolios)) {
			portfolios.forEach(portfolio -> {
				var netPrice = NetPriceCalculatorUtil.calculateWithFixedCheck(Objects.nonNull(portfolio.getFixedPrice()),
						portfolio.getConfiguration().getBasePrice(), portfolio.getDiscountBaseVehicle(),
						portfolio.getDiscountEquipment(), portfolio.getFixedPrice(),
						portfolio.getConfiguration().getOptions());
				portfolio.setFixedPrice(netPrice);
				portfolio.getConfiguration().setContractPrice(netPrice.doubleValue());
			});
			repository.saveAll(portfolios);
		} else {
			 log.error("No active portfolio is available for the brand: " + brandId);
		      throw new EntityNotFoundException("No active portfolio is available for the brand: ",brandId);
		}
	}

	@Override
	public MasterData findByDealNumber(String dealNumber) {		
		return repository.findByDealNumber(dealNumber);
	}

	@Override
	public MasterData findByPortfolioIdAndBrandIdAndActiveAndType(Long portfolioId, long brandId, boolean active,
				int typeId) {		
			return repository.findByPortfolioIdAndBrandIdAndActiveAndType(portfolioId,brandId,active,typeId);
		}
	
	private List<OrderCountDto> mapToDTO(List<Object[]> resultList) {
		List<OrderCountDto> orderCountDTOList = new ArrayList<>();
		for (Object[] result : resultList) {
			Long brandId = (Long) result[0];
			Long orderCount = (Long) result[1];
			OrderCountDto dto = new OrderCountDto(brandId, orderCount.intValue());
			orderCountDTOList.add(dto);
		}
		return orderCountDTOList;
	}

	@Override
	public long getOnlineCodeConfiguration(String onlineCode, long brandId) {
		log.info("Entered to fetch onlicde configuration :: {}", onlineCode);
		var brand = brandService.findById(brandId);
		var organizationLevel = brand.getOrganization().getOrganizationLevel().toString();
		var onlinecodeConfiguration = ccsService.getOnlineCodeConfiguration(onlineCode);
		log.info("onlinecode configuration :: {}", onlinecodeConfiguration);
		var countryCode =  onlinecodeConfiguration.getContext().getMarket().getCountry();
		log.info("onlinecode configuration countryCode:: {}", countryCode);
		var isoCountryCode = countryCode.substring(0,2);
		var organizationCountry = !brand.isOrganizationLevelDE() ? organizationLevel
									: MarketUtils.getMarketForOnlineCode(organizationLevel, brand.getParsedTargetMarket());
		log.info("Organization countryCode:: {}", organizationCountry);
		if (!countryCode.equals(organizationCountry)){
			log.error("onlinecode configuration Country and Organization countryCode missmatch:: {} : {}", countryCode, organizationCountry);
			throw new AccessDeniedException();
		}
		var country = getCountryByIsoCode(isoCountryCode);
		var configurationDate = onlinecodeConfiguration.getContext().getConfigurationDate();
		var range = onlinecodeConfiguration.getProductStructure().getName();
		var salesReferenceName = onlinecodeConfiguration.getName();
		var vehicleId = onlinecodeConfiguration.getVehicleId();
		var dataLanguage = onlinecodeConfiguration.getContext().getMarket().getLanguage();
		var baumister = vehicleId.split("__")[1].split("_")[0];
		var nst = vehicleId.split("__")[1].split("_")[1];
		var options = onlinecodeConfiguration.getVehicleComponents();
		var typeRestrictions =  getTypeRestriction(options, range);
		var targetCountry = List.of(TargetCountry.builder()
										.countryCode(country.getCountryCode())
										.countryName(country.getCountryName())
										.build());
		var deltaWeight = WeightDto.builder()
									.amount(OmConstants.ZERO)
									.unit(OmConstants.KG)
									.build();

		var basePrice = onlinecodeConfiguration.getBasePrice().getNetPrice();
		var currency = onlinecodeConfiguration.getBasePrice().getCurrency();
		var sessionId = sessionRepository.save(
				 Session.builder()
				.onlineCode(onlineCode)
                .configurationDate(configurationDate)
                .pricingDate(onlinecodeConfiguration.getContext().getPricingDate())
                .salesReferenceName(salesReferenceName)
                .vehicleId(vehicleId)
                .dataLanguage(dataLanguage)
                .baumuster(baumister)
                .nst(nst)
                .typeRestrictions(typeRestrictions)
                .range(range)
                .targetCountry(targetCountry)
                .country(country)
                .active(ACTIVE)
                .requestDeliveryDate(configurationDate)
                .brand(brand)
                .options(options)
                .user(CustomerAuthorizationUtils.getCurrentUser())
                .origin(1)
                .deltaWeight(deltaWeight)
                .isLoadedByOnlinecode(true)
                .baseVehiclePrice(basePrice)
                .currency(currency)
                .build()).getId();
		log.info("onlinecode configuration sessionid :: {}", sessionId);
		return sessionId;
	}
	
	@Override
	public void updatePortfolios(String baumuster, List<DeliveryLocation> delvList, Long brandId) {
		if (baumuster.split(COMMA).length > 1) {
              String baumusterPrefix1=baumuster.split(COMMA)[0];
              String baumusterPrefix2=baumuster.split(COMMA)[1];
              List<MasterData> portfolios = repository.findAllByBrandIdAndBaumusterStartingWithTwoPrefixes(brandId,baumusterPrefix1,baumusterPrefix2);
              update(delvList,portfolios);
		}else {
			List<MasterData> portfolios = repository.findAllByBrandIdAndBaumusterStartingWith(
					brandId, baumuster);
		    update(delvList,portfolios);
		}
	}

	private void update(List<DeliveryLocation> delvList, List<MasterData> portfolios) {
		if(!portfolios.isEmpty()) {
			Set<String> processedBaumusters = setSpecificDeliveryLocationForPortfolios(delvList, portfolios);
			if (!processedBaumusters.isEmpty()) {
				var notMatchedPortfolios = portfolios.stream()
						.filter(portfolio -> !processedBaumusters.contains(portfolio.getBaumuster())).toList();
				if (!notMatchedPortfolios.isEmpty()) {
					savePortfolio(notMatchedPortfolios);
				}
			} else {
				savePortfolio(portfolios);
			}
		}
	}

	private void savePortfolio(List<MasterData> portfolios) {
		portfolios.forEach(p -> p.setDeliveryLocation(null));
		repository.saveAll(portfolios);
	}

@Override
	public void updatePortfoliosWithLatestDeliveryLocation(DeliveryLocation deliveryLocation,
			List<DeliveryLocation> deliveryLocations) {
		List<MasterData> portfolios = repository.findAllByBrandIdAndBaumusterStartingWith(
				deliveryLocation.getBrand().getId(), deliveryLocation.getBaumuster());

		setSpecificDeliveryLocationForPortfolios(deliveryLocations,portfolios);
		log.info("Updated {} portfolios with latest delivery location id {}", portfolios.size(),
				deliveryLocation.getId());
	}



	private Set<String> setSpecificDeliveryLocationForPortfolios(List<DeliveryLocation> deliveryLocations,List<MasterData> portfolios) {
		Set<String> processedBaumusters = new HashSet<>();
		deliveryLocations.forEach(currentDeliveryLocation -> {
			String deliveryLocBaumuster = currentDeliveryLocation.getBaumuster();
			if (deliveryLocBaumuster == null) {
				return;
			}
			if (!portfolios.isEmpty()) {
				var matchingPortfolios = portfolios.stream().filter(portfolio -> nonNull(portfolio.getBaumuster()))
						.filter(portfolio -> !processedBaumusters.contains(portfolio.getBaumuster()))
						.filter(portfolio -> portfolio.getBaumuster().startsWith(deliveryLocBaumuster))
				.toList();

				matchingPortfolios.forEach(portfolio -> {
					portfolio.setDeliveryLocation(currentDeliveryLocation);
					processedBaumusters.add(portfolio.getBaumuster());
				});

				if (!matchingPortfolios.isEmpty()) {
					repository.saveAll(matchingPortfolios);
				}
			}
		});
		return processedBaumusters;
	}

@Override
  public List<MasterData> getActivePortfoliosForBaumuster(long brandId, String baumuster) {
    return repository.findAllByBaumusterAndBrandIdAndActive(baumuster, brandId, ACTIVE);
  }

  private List<String> getTypeRestriction(List<SelectableOptionCodeDto> options, String range){
		log.info("Generating TypeRestrictions from OnlineCode Configuration for the range :{} " ,range);
		return options.stream().filter(option -> {
			if (VS20.equalsIgnoreCase(range) || VS30.equalsIgnoreCase(range)) {
				return SR1.equalsIgnoreCase(option.getSalesReference());
			} else if (VS11.equalsIgnoreCase(range)) {
				return SR0.equalsIgnoreCase(option.getSalesReference()) && option.getCode() != null
						&& option.getCode().startsWith(M);
			}
			return false;
		}).map(SelectableOptionCodeDto::getCode).collect(Collectors.toList());
	}

	private Country getCountryByIsoCode(String isoCountryCode) {
		log.info("Getting Country Details from OnlineCode Configuration for the isoCountryCode :{} " ,isoCountryCode);
		var countries = countryService.findByIsoCountryCode(isoCountryCode);
		   if (countries == null || countries.isEmpty()) {
		       throw new EntityNotFoundException("No country found for ISO code: " + isoCountryCode);
		   }
		   if (GERMANY_ISO_CODE.equalsIgnoreCase(isoCountryCode)) {
		       return countries.stream()
		           .filter(c -> DE_MARKET_CODE.equals(c.getCountryCode()))
		           .findFirst()
		           .or(() -> countries.stream()
		                              .filter(c -> DE_MARKET_CODE_AFAB.equals(c.getCountryCode()))
		                              .findFirst())
		           .orElseThrow(() -> new EntityNotFoundException("No country found for ISO code: " + isoCountryCode));
		   }
		   return countries.get(0);
		}
}
