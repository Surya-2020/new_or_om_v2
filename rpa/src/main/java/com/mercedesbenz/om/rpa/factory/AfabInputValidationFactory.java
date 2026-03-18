package com.mercedesbenz.om.rpa.factory;

import static java.util.Objects.isNull;

import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.dto.rpa.ZwangsVerbindungCreationDto;
import com.mercedesbenz.om.common.exception.DataValidationException;
import com.mercedesbenz.om.common.util.OmConstants;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Function;
import org.apache.commons.lang3.StringUtils;

public class AfabInputValidationFactory {

  private static final Map<String, Function<AbhOrderCreationDto, Boolean>> ABH_ORDER_CREATION_VALIDATION_RULES = new HashMap<>();

  static {
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.PRIME_CONTRACTORSHIP_TYPE,
        (AbhOrderCreationDto input) -> StringUtils.isBlank(input.getPrimeContractorShipType()));
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.VEHICLE_BODY_TYPE_KEY,
        (AbhOrderCreationDto input) -> StringUtils.isBlank(input.getVehicleBodyTypeKey()));
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.VEHICLE_BODY_TYPE_NAME,
        (AbhOrderCreationDto input) -> StringUtils.isBlank(input.getVehicleBodyTypeName()));
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.RELEASE_NUMBER,
        (AbhOrderCreationDto input) -> StringUtils.isBlank(input.getReleaseNumber()));
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.RELEASE_DATE,
        (AbhOrderCreationDto input) -> isNull(input.getReleaseDate()));
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.MODDING_CENTER_OF_GR,
        (AbhOrderCreationDto input) -> isNull(input.getModdingCenterOfGravity()));
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.ABH_NAME,
        (AbhOrderCreationDto input) -> StringUtils.isBlank(input.getAbhName()));
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.PARTNER_STATUS,
        (AbhOrderCreationDto input) -> StringUtils.isBlank(input.getPartnerStatus()));
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.ABH_NUMBER,
        (AbhOrderCreationDto input) -> StringUtils.isBlank(input.getAbhNumber()));
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.PROCESS_ID,
        (AbhOrderCreationDto input) -> StringUtils.isBlank(input.getProcessId()));
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.MODDING_TIME,
        (AbhOrderCreationDto input) -> isNull(input.getModdingTime()));
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.SUBJECT,
        (AbhOrderCreationDto input) -> StringUtils.isBlank(input.getSubject()));
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.OFFER_DATE,
        (AbhOrderCreationDto input) -> isNull(input.getOfferDate()));
    ABH_ORDER_CREATION_VALIDATION_RULES.put(OmConstants.WARRANTY_TR,
        (AbhOrderCreationDto input) -> isNull(input.getWarranty()));
  }

  private AfabInputValidationFactory() {
  }

  public static Consumer<AbhOrderCreationDto> createAbhOrderCreationValidator() {
    return input -> {
      List<String> mandatoryFields = ABH_ORDER_CREATION_VALIDATION_RULES
          .entrySet()
          .stream()
          .filter(nameByValidationRule -> isInvalid(input, nameByValidationRule))
          .map(Entry::getKey)
          .toList();
      if (!mandatoryFields.isEmpty()) {
        throw new DataValidationException(String.join(OmConstants.COMMA, mandatoryFields));
      }
    };
  }

  public static Consumer<ZwangsVerbindungCreationDto> createZwangsVerbindungCreationValidator() {
    return input -> {

      if (!input.isOfferDetailsValid()) {
        throw new DataValidationException(
            "Offer details must be shorter than 101 characters. OfferDetails: "
            + input.getOfferDetails());
      }
    };
  }

  private static Boolean isInvalid(AbhOrderCreationDto input,
      Entry<String, Function<AbhOrderCreationDto, Boolean>> nameByValidationRule) {
    return nameByValidationRule.getValue()
                               .apply(input);
  }
}
