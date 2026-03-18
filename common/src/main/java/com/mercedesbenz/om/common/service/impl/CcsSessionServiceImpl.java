package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.dto.session.SessionChangeOptions;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.exception.BuildabilityCheckException;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.CcsSessionService;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.util.SessionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.mercedesbenz.om.common.dto.session.SessionOptionType.ADDED;
import static java.util.Optional.ofNullable;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

@Slf4j
@Service
@RequiredArgsConstructor
public class CcsSessionServiceImpl implements CcsSessionService {

  private final CcsService ccsService;

  private final ApplicationContextUtil applicationContextUtil;

  @Override
  public SessionAlternatives buildabilityCheck(Brand brand,
                                               String vehicleId, LocalDate configurationDate, LocalDate pricingDate,
                                               Set<String> existingCodes, Set<String> mandatoryCodes, Set<String> invalidCodes,
                                               List<SelectableOptionCodeDto> sessionOptions) {
    var isUkBrand = brand.isUK();
    log.info("Making validation CCS call");
    var config = ccsService.getVehicleConfig(vehicleId, configurationDate.toString(), pricingDate.toString());

    if (!config.hasHealingInfo()) {
      return SessionAlternatives.builder()
              .alternatives(Collections.emptyList())
              .build();
    }

    var healingInfo = config.getHealingInformation();
    var currency = config.getBasePrice() != null ? config.getBasePrice()
            .getCurrency() : null;

    var hiddenCodes = config.getVehicleComponents()
            .stream()
            .filter(SelectableOptionCodeDto::getHidden)
            .map(SelectableOptionCodeDto::getCode)
            .toList();

    var addedComponents = healingInfo.getAddedComponents()
            .stream()
            .filter(e -> !hiddenCodes.contains(e.getCode()))
            .map(e -> SessionUtils.healingToSelectable(
                    e, existingCodes,
                    mandatoryCodes, invalidCodes, currency
            ))
            .toList();
    var removedComponents = healingInfo.getRemovedComponents()
            .stream()
            .filter(e -> !hiddenCodes.contains(e.getCode()))
            .map(e -> SessionUtils.healingToSelectable(
                    e, existingCodes,
                    mandatoryCodes, invalidCodes, currency
            ))
            .toList();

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

    if (!isUkBrand && SessionUtils.hasConflicts(alternatives, mandatoryCodes, invalidCodes)) {
      handleConflicts(alternatives, mandatoryCodes, invalidCodes, configurationDate, true);
    }

    return SessionAlternatives.builder()
            .alternatives(updateComponentName(alternatives, sessionOptions))
            .build();
  }

  private List<SessionAlternative> updateComponentName(List<SessionAlternative> alternatives, List<SelectableOptionCodeDto> options) {
    alternatives.forEach(alterNative -> alterNative.getRemovedComponents().stream()
            .filter(removedComponent -> removedComponent.getName() == null || removedComponent.getName().isBlank())
            .forEach(removedComponent -> options.stream()
                    .filter(option -> option.getCode().equals(removedComponent.getCode())
                            && option.getCodeType().equals(removedComponent.getCodeType()))
                    .findFirst()
                    .ifPresent(option -> removedComponent.setName(option.getName())))
    );
    return alternatives;
  }

  private void handleConflicts(List<SessionAlternative> alternatives, Set<String> mandatoryCodes,
                               Set<String> invalidCodes, LocalDate requestDeliveryDate, boolean isBuildability) {
    Set<String> conflictedMandatoryCodes = new HashSet<>();
    Set<String> conflictedInvalidCodes = new HashSet<>();

    alternatives.forEach(alternative -> {
      SessionUtils.addConflictedCodes(alternative.getAddedComponents(), invalidCodes, conflictedInvalidCodes);
      SessionUtils.addConflictedCodes(alternative.getRemovedComponents(), mandatoryCodes,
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

  @Override
  public SessionAlternatives getAlternatives(String model, String configurationId, LocalDate configurationDate,
                                             LocalDate pricingDate, String market, SessionChangeOptions options,
                                             Set<String> mandatoryCodes, Set<String> invalidCodes) {
    log.info("Fetching alternatives for session, configuration id: {}, options: {}", configurationId, options);
    var alternativeConfiguration = ccsService.getAlternatives(model,
            configurationId, configurationDate.toString(), pricingDate.toString(),
            market, options.getComponentList());
    log.info("Retrieved alternatives from CCS: {}", alternativeConfiguration);

    var alternatives = alternativeConfiguration.stream()
            .filter(alternative -> options.getOptions()
                    .stream()
                    .anyMatch(
                            option -> SessionUtils.filterAlternatives(
                                    ADDED
                                            == option.getType()
                                            ?
                                            alternative.getAddedComponents()
                                            :
                                            alternative.getRemovedComponents(),
                                    option))
            )
            .collect(Collectors.toList());

    if (SessionUtils.hasConflicts(alternatives, mandatoryCodes, invalidCodes)) {
      handleConflicts(alternatives, mandatoryCodes, invalidCodes, configurationDate, false);
    }

    return SessionAlternatives.builder()
            .alternatives(alternatives)
            .build();
  }

  @Override
  public void applyAlternatives(Set<String> codes, SessionAlternative alternative, String model,
                                String market, LocalDate configurationDate, LocalDate pricingDate,
                                List<SelectableOptionCodeDto> options) {
    List<SelectableOptionCodeDto> vehicleComponents = new ArrayList<>();
    if (SessionUtils.hasMissingOptions(codes, alternative.getAddedComponents(), alternative.getRemovedComponents())) {
      var initialConfiguration = ccsService.getTechnicalConfig(model, configurationDate.toString(), pricingDate.toString(), market);
      var selectablesConfigLongDescription = ccsService.getSelectablesConfigLongDescription(market, initialConfiguration.getConfigurationId(),
              configurationDate.toString(), pricingDate.toString(), model);
      vehicleComponents = new ArrayList<SelectableOptionCodeDto>(selectablesConfigLongDescription.getVehicleComponents().values());

    }
    setOptionsSelected(true, options, ofNullable(alternative.getAddedComponents()).orElse(Collections.emptyList()), vehicleComponents);
    setOptionsSelected(false, options, ofNullable(alternative.getRemovedComponents()).orElse(Collections.emptyList()), vehicleComponents);
  }

  public void setOptionsSelected(boolean selected, List<SelectableOptionCodeDto> options, List<SelectableOptionCodeDto> optionsToChange,
                                 List<SelectableOptionCodeDto> selectablesConfig) {
    optionsToChange.forEach(optionToChange ->
            options.stream()
                    .filter(secondOption -> optionToChange.getCode()
                            .equals(secondOption.getCode()))
                    .findFirst()
                    .ifPresentOrElse(matchingOption -> {
                              matchingOption.setSelected(selected);
                            },
                            () -> {
                              selectablesConfig.stream()
                                      .filter(selectable -> optionToChange.getCode()
                                              .equals(
                                                      selectable.getCode()))
                                      .findFirst()
                                      .ifPresent(matchingOption -> {
                                        matchingOption.setSelected(selected);
                                        options.add(matchingOption);
                                      });
                            })
    );
  }
}

