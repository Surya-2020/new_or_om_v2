package com.mercedesbenz.om.rpa.service.creation;

import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;
import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.dto.rpa.AfabBwfpsOrderCreationDto;
import com.mercedesbenz.om.common.dto.rpa.ZwangVerbindungPriceDTO;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.exception.DataValidationException;
import com.mercedesbenz.om.common.service.AbhScopeService;
import com.mercedesbenz.om.common.service.ZwangsVerbindungService;
import com.mercedesbenz.om.rpa.factory.AfabInputValidationFactory;
import com.mercedesbenz.om.rpa.factory.ConverterFactory;
import com.mercedesbenz.om.rpa.service.AfabInput;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.mercedesbenz.om.rpa.service.AfabInputService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BwfpsInputCreator {

  private static final String COLOR_TYPE = "C";
  private static final String ABH_LEGACY_CODE_TYPE = "5";
  private static final String RETROFITTING_LEGACY_CODE = "6";
  private static final int MAXIMAL_ABH_SCOPE_NUMBER = 3;
  private static final int MAXIMAL_ABH_SCOPE_AND_N3_RELATED_PRICE_NUMBER = 5;

  private final AbhScopeService abhScopeService;
  private final ZwangsVerbindungService zwangsVerbindungService;
  private final AfabInputService afabInputService;

  public AfabInput createInput(Order order) {
    AfabBwfpsOrderCreationDto rpaOrder = mapToOrderCreationInput(order);
    List<AbhOrderCreationDto> abhScopes = getAbhOrderCreation(order);
    List<ZwangsVerbindungDto> zwangsVerbindung = getZwangsVerbindung(order);
    List<ZwangVerbindungPriceDTO> n3CodeRelatedPrice = getN3CodeRelatedPrice(order);
    validate(n3CodeRelatedPrice, abhScopes);
    Map<String, Object> afabInput = new HashMap<>(
        rpaOrder.convert(ConverterFactory.getConverter()));
    List<Map<String, Object>> invoiceTextList = InvoiceTextCreator
        .create(abhScopes, zwangsVerbindung);
    invoiceTextList.forEach(afabInput::putAll);
    int invoiceTextCount = invoiceTextList.size();
    afabInput.put("abhRelevantCount", invoiceTextCount);
    afabInput.putAll(N3RelevantInputCreator.create(n3CodeRelatedPrice, invoiceTextCount));
    afabInputService.addBrandData(order, afabInput);
    return AfabInput.builder()
                    .inputData(afabInput)
                    .leasing(rpaOrder.isLeasing())
                    .n3Relevant(isNotEmpty(n3CodeRelatedPrice))
                    .commissionNumber(rpaOrder.getCommissionNumber())
                    .abhRelevant(isAbhRelevant(order))
                    .build();
  }

  private static void validate(List<ZwangVerbindungPriceDTO> n3CodeRelatedPrices,
      List<AbhOrderCreationDto> abhScopes) {
    int n3CodeRelatedPriceSize = emptyIfNull(n3CodeRelatedPrices).size();
    int abhScopesSize = emptyIfNull(abhScopes).size();
    if (n3CodeRelatedPriceSize > MAXIMAL_ABH_SCOPE_NUMBER) {
      throw new DataValidationException("Only three N3 data per order are allowed");
    }
    if (abhScopesSize > MAXIMAL_ABH_SCOPE_NUMBER) {
      throw new DataValidationException("Only three abh scopes per order are allowed");
    }
    if ((n3CodeRelatedPriceSize + abhScopesSize) > MAXIMAL_ABH_SCOPE_AND_N3_RELATED_PRICE_NUMBER) {
      throw new DataValidationException(
          "Only 5 in total n3 data and abh scopes per order are allowed");
    }
    abhScopes.forEach(BwfpsInputCreator::validate);
  }

  private static void validate(AbhOrderCreationDto scope) {
    scope.validate(AfabInputValidationFactory.createAbhOrderCreationValidator());
  }

  private static boolean isAbhRelevant(Order order) {
    return Boolean.TRUE.equals(order.getAbhRelevant());
  }

  private AfabBwfpsOrderCreationDto mapToOrderCreationInput(Order order) {
    return AfabBwfpsOrderCreationDto.mapFrom(order)
                                    // FIXME validation
                                    //.validate(order.getOptions(), frameContracts)
                                    .setValidFrom(DD_MM_YYYY_DTF.format(order.getCreatedDate()));
  }

  private List<AbhOrderCreationDto> getAbhOrderCreation(Order order) {
    return abhScopeService.getGuAbhScopesByOrderId(order.getId());
  }

  private List<ZwangsVerbindungDto> getZwangsVerbindung(Order order) {
    Set<String> codes = getSearchedAbhCodes(order);
    ZonedDateTime orderCreatedDate = order.getCreatedDate();
    String baumuster = order.getBaumuster();
    return zwangsVerbindungService
        .findAllByAbhCodeInValidForOrder(codes, orderCreatedDate.toLocalDate(), baumuster);
  }

  private List<ZwangVerbindungPriceDTO> getN3CodeRelatedPrice(Order order) {
    return zwangsVerbindungService
        .getN3CodesRelatedPrices(getN3Codes(order),
            order.getCreatedDate()
                 .toLocalDate(),
            order.getBaumuster());
  }

  private static List<VehicleConfigurationEquipmentDto> getN3Codes(Order order) {
    return order.getOptions()
                .stream()
                .filter(o -> !isRetrofittingLegacyCode(o))
                .toList();
  }

  private static boolean isRetrofittingLegacyCode(VehicleConfigurationEquipmentDto o) {
    return Optional.ofNullable(o.getLegacyCodeType())
                   .orElse(BLANK)
                   .equals(RETROFITTING_LEGACY_CODE);
  }

  private static Set<String> getSearchedAbhCodes(Order order) {
    return order.getOptions()
                .stream()
                .filter(BwfpsInputCreator::isAbhLegacyCodeType)
                .filter(code -> !COLOR_TYPE.equals(code.getCodeType()))
                .map(VehicleConfigurationEquipmentDto::getCode)
                .collect(Collectors.toSet());
  }

  private static boolean isAbhLegacyCodeType(VehicleConfigurationEquipmentDto code) {
    return ABH_LEGACY_CODE_TYPE.equals(code.getLegacyCodeType());
  }
}
