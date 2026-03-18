package com.mercedesbenz.om.dc.service.impl;

import static com.mercedesbenz.om.common.enumeration.MasterDataType.SALES_TYPES;
import static com.mercedesbenz.om.common.util.ModelUtils.getModels;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.AVD_CODE_TYPES;
import static com.mercedesbenz.om.common.util.OmConstants.COMMA_SPACE;
import static com.mercedesbenz.om.common.util.OmConstants.DASH;
import static com.mercedesbenz.om.common.util.OmConstants.DEALER_FITTED_OPTIONS;
import static com.mercedesbenz.om.common.util.OmConstants.GB_MARKET_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.PRICE_CHANGED_ERROR;
import static com.mercedesbenz.om.common.util.OmConstants.UNKNOWN_OPTION_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.YYYY_MM_DD_DTF;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO_CODE_TYPE;
import static com.mercedesbenz.om.common.util.PriceUtils.roundToHundredths;
import static java.time.LocalDate.parse;
import static java.util.Objects.isNull;
import static java.util.Optional.ofNullable;
import static java.util.function.Predicate.not;
import static java.util.function.UnaryOperator.identity;
import static java.util.stream.Collectors.toMap;
import static org.apache.commons.collections4.CollectionUtils.disjunction;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;
import static org.apache.commons.collections4.ListUtils.union;

import com.mercedesbenz.om.common.dto.bbc.HealingComponentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.contingency.AllocationsDto;
import com.mercedesbenz.om.common.dto.contingency.ContingencyDto;
import com.mercedesbenz.om.common.dto.contingency.ContingencyReplyDto;
import com.mercedesbenz.om.common.dto.contingency.DealerFittedOptionsDto;
import com.mercedesbenz.om.common.dto.contingency.ErrorDto;
import com.mercedesbenz.om.common.dto.contingency.LocalPriceDto;
import com.mercedesbenz.om.common.dto.contingency.OptionsDto;
import com.mercedesbenz.om.common.dto.contingency.SuccessDto;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.entity.ContingencyData;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.kafka.producer.BaseKafkaProducer;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty;
import com.mercedesbenz.om.common.mapper.ContingencyMapper;
import com.mercedesbenz.om.common.repository.BrandRepository;
import com.mercedesbenz.om.common.repository.ContingencyDataRepository;
import com.mercedesbenz.om.common.repository.MasterDataRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.ModelService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.validator.ContingencyDtoValidator;
import com.mercedesbenz.om.dc.service.ContingencyDCService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.stereotype.Service;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContingencyDCServiceImpl implements ContingencyDCService {

  private final KafkaProperty kafkaProperty;
  private final BaseKafkaProducer producer;
  private final OrderRepository orderRepository;
  private final OrderService orderService;
  private final MasterDataRepository masterDataRepository;
  private final BrandRepository brandRepository;
  private final ContingencyDataRepository contingencyDataRepository;
  private final ModelService modelService;
  private final CcsService ccsService;
  private final CountryService countryService;
  private final ContingencyDtoValidator contingencyDtoValidator;

  @Override
  public List<ContingencyDto> process(List<ContingencyDto> contingencies) {
    return contingencies.stream()
                        .map(this::process)
                        .toList();
  }

  @Override
  public ContingencyDto process(ContingencyDto contingencyDto) {
    try {
      var validationResult = getValidationResult(contingencyDto);
      contingencyDtoValidator.validate(contingencyDto, validationResult);

      if (validationResult.hasErrors()) {
        reply(contingencyDto,
            validationResult.getFieldErrors()
                            .stream()
                            .map(error -> ErrorDto.builder()
                                                  .message(
                                                      error.getDefaultMessage())
                                                  .build())
                            .toList(),
            null);

        log.error("Validation error: {}", validationResult.getAllErrors()
                                                          .stream()
                                                          .map(
                                                              DefaultMessageSourceResolvable::getDefaultMessage)
                                                          .collect(
                                                              Collectors.joining(COMMA_SPACE)));

        var saved = contingencyDataRepository.save(
            ContingencyMapper.INSTANCE.toModel(contingencyDto));
        log.error(OmConstants.CONTINGENCY_DATA_SAVED + saved.getId());

        return contingencyDto;
      }

      final var matrixFleetCode = contingencyDto.getCustomerInfo()
                                                .getFleetAccountNo();

      var brand = brandRepository.findByMatrixFleetCode(matrixFleetCode)
                                 .orElse(null);

      if (isNull(brand)) {
        log.error("Matrix fleet code is unknown: {}.", matrixFleetCode);
        reply(contingencyDto,
            List.of(ErrorDto.builder()
                            .message("Matrix fleet code is unknown.")
                            .build()), null);

        return contingencyDto;
      }

      final var dealNumber = contingencyDto.getDealNumber();
      if (masterDataRepository.existsByDealNumberAndActive(dealNumber,
          ACTIVE)) {
        log.error("Duplicate Deal Number detected and ignored. Deal ID: {}",
            dealNumber);
        reply(contingencyDto,
            List.of(ErrorDto.builder()
                            .message(
                                "Duplicate Deal Number detected and ignored. Deal ID: %S".formatted(
                                    dealNumber))
                            .build()),
            null);

        var saved = contingencyDataRepository.save(
            ContingencyMapper.INSTANCE.toModel(contingencyDto));
        log.error(OmConstants.CONTINGENCY_DATA_SAVED + saved.getId());

        return contingencyDto;
      }

      final var commissionNumbers = ofNullable(contingencyDto.getAllocations())
          .orElse(Collections.emptyList())
          .stream()
          .map(AllocationsDto::getCommsnumber)
          .toList();

      if (isNotEmpty(commissionNumbers)) {
        var orders = orderRepository.findAllByNumberInAndActiveAndBrandId(commissionNumbers, ACTIVE,
            brand.getId());

        if (isEmpty(orders)) {
          reply(contingencyDto,
              List.of(ErrorDto.builder()
                              .message(
                                  "No commission number(s) assigned to the deal exist(s) in OR. Please verify the deal.")
                              .build()),
              null);

          return contingencyDto;
        }

        if (isNotEmpty(disjunction(orders.stream()
                                         .map(Order::getNumber)
                                         .toList(), commissionNumbers))) {
          reply(contingencyDto,
              List.of(ErrorDto.builder()
                              .message(
                                  "Not all commission number(s) assigned to the deal exist(s) in OR. Please verify the deal.")
                              .build()),
              null);
          return contingencyDto;
        }
        orders.forEach(order -> approveOrder(order, dealNumber));
        orderService.setStatusAndSave(orders);
      }

      var options = contingencyDto.getOptions();
      var dealerFittedOptions = contingencyDto.getDealerFittedOptions();
      var marketId = contingencyDto.getContext()
                                   .getMarket()
                                   .getMarketId();

      var selectableDealerFittedOptionCode = dealerFittedOptions.stream()
                                                                .map(
                                                                    this::getSelectableOptionCodeDto)
                                                                .toList();

      var contingencyOptions = options.stream()
                                      .map(this::getSelectableOptionCodeDto)
                                      .toList();

      var ccsOptions = this.loadOptionsFromCcs(contingencyDto.getBaumuster(),
          contingencyDto.getNst(),
          parse(contingencyDto.getContext()
                              .getConfigurationDateStr(), YYYY_MM_DD_DTF).toString(),
          parse(contingencyDto.getContext()
                              .getPricingDateStr(), YYYY_MM_DD_DTF).toString(),
          marketId);

      var discrepancyCodes = disjunction(
          contingencyOptions.stream()
                            .map(SelectableOptionCodeDto::getCode)
                            .toList(),
          ccsOptions.stream()
                    .map(SelectableOptionCodeDto::getCode)
                    .toList());
      var containsDiscrepancyCodes = isNotEmpty(discrepancyCodes);

      if (containsDiscrepancyCodes) {
        reply(contingencyDto,
            discrepancyCodes.stream()
                            .map(code ->
                                ErrorDto.builder()
                                        .message(
                                            "Configuration discrepancy identified between Contingency and CCS: %S".formatted(
                                                code))
                                        .build())
                            .toList(),
            null);

        var saved = contingencyDataRepository.save(
            ContingencyMapper.INSTANCE.toModel(contingencyDto));
        log.error(OmConstants.CONTINGENCY_DATA_SAVED + saved.getId());
      }

      log.info("Deal successfully validated and processed.");

      var updatedSelectableOptions = updateContingencyOptionsWithCcsData(
          contingencyOptions, ccsOptions);

      var contractPrice = ofNullable(contingencyDto.getLocalPrice())
          .map(LocalPriceDto::getTotalVehicleCostWithDiscount)
          .orElse(ZERO);

      var expectedNoVehicles = ofNullable(contingencyDto.getExpectedNoVehicles())
          .orElse(0D);

      var country = countryService.findByCountryCode(GB_MARKET_CODE);
      log.info("Portfolio save for brand with id: {}, country id: {}", brand.getId(),
          country.getId());

      var portfolio = MasterData.builder()
                                .validTo(parse(contingencyDto.getValidToDateStr(), YYYY_MM_DD_DTF))
                                .configurationDate(parse(contingencyDto.getContext()
                                                                       .getConfigurationDateStr(),
                                    YYYY_MM_DD_DTF))
                                .plannedVolume(expectedNoVehicles.longValue())
                                .dealNumber(dealNumber)
                                .validFrom(
                                    parse(contingencyDto.getValidFromDateStr(), YYYY_MM_DD_DTF))
                                .customerModelName(contingencyDto.getModel())
                                .fixedPrice(BigDecimal.valueOf(contractPrice))
                                .discountBaseVehicle(roundToHundredths(contingencyDto.getLocalPrice()
                                                                   .getDiscount()))
                                .discountEquipment(roundToHundredths(contingencyDto.getLocalPrice()
                                                                 .getDiscount()))
                                .baumuster(contingencyDto.getBaumuster())
                                .nst(contingencyDto.getNst())
                                .configuration(Configuration.builder()
                                                            .options(union(
                                                                selectableDealerFittedOptionCode,
                                                                updatedSelectableOptions))
                                                            .active(true)
                                                            .contractPrice(contractPrice)
                                                            .basePrice(ofNullable(
                                                                contingencyDto.getBasePrice()
                                                                              .getNetPrice())
                                                                .orElse(
                                                                    ZERO))
                                                            .build())
                                .localPrice(contingencyDto.getLocalPrice())
                                .brand(brand)
                                .active(ACTIVE)
                                .availableToOrder(true)
                              //  .hidden(containsDiscrepancyCodes)
                                .hidden(false)
//                               .targetCountry(List.of(TargetCountry.builder()
//                                  .countryCode("537")
//                                  .countryName("Great Britain")
//                               .build()))
//                               .optionalCodeUpdate(false)
                                .country(country)
                                .type(SALES_TYPES.getTypeId())
                                .pricingDate(parse(contingencyDto.getContext()
                                        .getPricingDate(), YYYY_MM_DD_DTF))
                                .build();

      /*ccs call to fetch the range and typeRestrictions*/
      modelService.loadModelByBaumusterAndNst(brand.getId(), marketId, LocalDate.now(),
                      portfolio.getBaumuster(), portfolio.getNst())
                  .ifPresent(model -> {
                    portfolio.setSalesReferenceName(model.salesReferenceName());
                    portfolio.setRange(model.range());
                    portfolio.setTypeRestrictions(model.typeRestrictions());
                  });

      log.info("Healing Info Check for the portfolio");
   
      var healingInfo = buildabilityCheck(portfolio.getConfiguration()
                       								.getVehicleId(getModels(portfolio.getBaumuster(), portfolio.getNst()), marketId),
                       					 portfolio.getConfigurationDate(), portfolio.getConfiguration());

      log.info("Saving portfolio: {}", portfolio);
      portfolio.setForceHidden(healingInfo);
      var masterDataSaved = masterDataRepository.save(portfolio);
      log.info("Portfolio with id: {}  is created", masterDataSaved.getId());

      var contingencyData = ContingencyData.builder()
                                           .masterDataId(masterDataSaved.getId())
                                           .dealNumber(dealNumber)
                                           .fleetAccountNo(matrixFleetCode)
                                           .baumuster(contingencyDto.getBaumuster())
                                           .nst(contingencyDto.getNst())
                                           .validFrom(
                                               parse(contingencyDto.getValidFromDateStr(),
                                                   YYYY_MM_DD_DTF).toString())
                                           .validTo(
                                               parse(contingencyDto.getValidToDateStr(),
                                                   YYYY_MM_DD_DTF).toString())
                                           .model(contingencyDto.getModel())
                                           .expectedNoVehicles(
                                               contingencyDto.getExpectedNoVehicles())
                                           .context(contingencyDto.getContext())
                                           .basePrice(contingencyDto.getBasePrice())
                                           .localPrice(contingencyDto.getLocalPrice())
                                           .options(contingencyDto.getOptions())
                                           .dealerFittedOptions(
                                               contingencyDto.getDealerFittedOptions())
                                           .gcApprovalNumbers(contingencyDto.getGcApprovalNumbers())
                                           .customerInfo(contingencyDto.getCustomerInfo())
                                           .allocations(contingencyDto.getAllocations())
                                           .build();

      var contingencyDataSaved = contingencyDataRepository.save(contingencyData);
      log.info("Contingency data is saved with id: " + contingencyDataSaved.getId());

      reply(contingencyDto,
          null,
          SuccessDto.builder()
                    .message(
                        "Deal successfully validated and processed.")
                    .build());

      return contingencyDto;
    } catch (RuntimeException ex) {
      log.error("An unspecified error occurred: {} message: {}", ex, ex.getMessage());
      contingencyDataRepository.save(
          ContingencyMapper.INSTANCE.toModel(contingencyDto));

      reply(contingencyDto,
          List.of(ErrorDto.builder()
                          .message("An unspecified error occurred.")
                          .build()),
          null);

      return contingencyDto;
    }
  }

  protected Errors getValidationResult(ContingencyDto contingencyDto) {
    return new BeanPropertyBindingResult(contingencyDto,
            ContingencyDto.class.getSimpleName());
  }

  private void approveOrder(Order order, String dealNumber) {
    order.setDealNumber(dealNumber);
    order.setApprovedConfig(order.getVehicleConfiguration());
    order.setAddedOptions(null);
    order.setRemovedOptions(null);
    String errorReason = order.getErrorReason();
    order.setErrorReason(isNull(errorReason)
        ? null
        : errorReason.replace(PRICE_CHANGED_ERROR, StringUtils.EMPTY));
  }

  private void reply(ContingencyDto contingencyDto, List<ErrorDto> errors, SuccessDto success) {
    producer.produce(
        ContingencyReplyDto.builder()
                           .payload(contingencyDto)
                           .errors(errors)
                           .success(success)
                           .build(),
        kafkaProperty.produce()
                     .contingency()
                     .topic(),
        null,
        Map.of());
  }


  private List<SelectableOptionCodeDto> loadOptionsFromCcs(String baumuster, String nst,
      String configurationDate, String pricingDate, String marketId) {
    /* ccs call to fetch the Optional values */
    var model = getModels(baumuster, nst);
    var technicalInitialConfiguration = ccsService.getTechnicalConfig(model, configurationDate,
        pricingDate, marketId);//ccs call to fetch technical details
    var targetMarketSelectableConfiguration = ccsService.getSelectablesConfigLongDescription(
        marketId,
        technicalInitialConfiguration.getConfigurationId(), configurationDate, pricingDate,
        model); // ccs call to fetch selectable options details
    return ccsService.getOptionsWithSecondLevelAttr(targetMarketSelectableConfiguration);
  }

  private List<SelectableOptionCodeDto> updateContingencyOptionsWithCcsData(
      List<SelectableOptionCodeDto> contingencyOptions,
      List<SelectableOptionCodeDto> ccsOptions) {
    /*Updating the contingency options data with ccs response options data */
    var ccsOptionMap = ccsOptions.stream()
                                 .collect(toMap(option ->
                                     getKey(option.getCode(), option.getCodeType()), identity()));

    return contingencyOptions.stream()
                             .peek(option -> {
                                   var key = getKey(option.getCode(),
                                       option.getCodeType());

                                   ofNullable(ccsOptionMap.get(key))
                                       .ifPresentOrElse(
                                           matchingOption -> {
                                             option.setComponentType(
                                                 matchingOption.getComponentType());
                                             option.setName(matchingOption.getName());
                                             option.setRebatable(
                                                 matchingOption.getRebatable());
                                             option.setId(matchingOption.getId());
                                             option.setSecondLevelCategoryName(
                                                 matchingOption.getSecondLevelCategoryName());
                                             option.setSecondLevelCategorySortId(
                                                 matchingOption.getSecondLevelCategorySortId());
                                           },
                                           () -> {
                                             option.setComponentType(
                                                 UNKNOWN_OPTION_CODE);
                                             log.error(
                                                 "Configuration discrepancy identified between Contingency and CCS: {}",
                                                 option.getCode());
                                           });
                                 }
                             )
                             .toList();
  }


	private boolean buildabilityCheck(String vehicleId, LocalDate configurationDate, Configuration configuration) {
		var vehicleConfig = ccsService.getVehicleConfig(
										vehicleId,
										configurationDate.toString(),
										configurationDate.toString());
		log.info("Contingency Options buildability check done. Healing info: {}",vehicleConfig.getHealingInformation());
		var result = vehicleConfig.hasHealingInfo() &&
						(validateHealingComponent(vehicleConfig.getHealingInformation().getAddedComponents(), vehicleConfig.getVehicleComponents())
						|| validateHealingComponent(vehicleConfig.getHealingInformation().getRemovedComponents(), configuration.getOptions()));
		log.info("Contingency Options buildability check done. healing info available {}",result);
		return result;
	}

	private boolean validateHealingComponent(List<HealingComponentDto> healingComponent,
			List<SelectableOptionCodeDto> options) {
		return healingComponent.stream()
				.anyMatch(addedComponent -> options.stream()
						.filter(option -> option.getCode().equals(addedComponent.getCode()))
						.anyMatch(option -> !option.getHidden()));
	}


  private String getKey(String code, String codeType) {
    return code + DASH + codeType;
  }

  private SelectableOptionCodeDto getSelectableOptionCodeDto(
      DealerFittedOptionsDto dealerFittedOption) {
    return SelectableOptionCodeDto.builder()
                                  .name(dealerFittedOption.getProductName())
                                  .code(dealerFittedOption.getPartNumber())
                                  .codeType("")
                                  .componentType(DEALER_FITTED_OPTIONS)
                                  .secondLevelCategoryName(DEALER_FITTED_OPTIONS)
                                  .priceInformation(dealerFittedOption.getPriceInformation())
                                  .standard(true)
                                  .selected(true)
                                  .fixed(true)
                                  .locked(true)
                                  .valid(true)
                                  .hidden(false)
                                  .pseudoCode(false)
                                  .rebatable(false)
                                  .build();
  }

  private SelectableOptionCodeDto getSelectableOptionCodeDto(OptionsDto option) {
    return SelectableOptionCodeDto.builder()
                                  .name(option.getName())
                                  .code(option.getCode())
                                  .codeType(ofNullable(option.getCodeType())
                                      .filter(not(AVD_CODE_TYPES::contains))
                                      .orElse(ZERO_CODE_TYPE))
                                  //.legacyCodeType(option.getLegacyCodeType())
                                  .legacyCodeType(ofNullable(option.getCodeType())
                                          .filter(AVD_CODE_TYPES::contains)
                                          .orElse(""))
                                  .componentType(option.getComponentType())
                                  .priceInformation(option.getPriceInformation())
                                  .standard(true)
                                  .selected(true)
                                  .fixed(true)
                                  .locked(true)
                                  .valid(true)
                                  .hidden(false)
                                  .pseudoCode(false)
                                  .rebatable(false)
                                  .build();
  }
}
