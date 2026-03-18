package com.mercedesbenz.om.common.dto.rpa;

import static com.mercedesbenz.om.common.util.OmConstants.NO_PURCHASE_NUMBER;
import static com.mercedesbenz.om.common.util.OmConstants.ZNB_BANF_PURCHASE_NUMBER;
import static java.util.Objects.nonNull;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.enumeration.AbhType;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
@AllArgsConstructor
public class ZwangsVerbindungListDto {

  private static final String FORWARD_SLASH_CHARACTER = "/";
  private static final String COMMA_DELIMITER = ",";
  private static final int FIRST_CHAR_INDEX = 0;
  private static final int NUMBER_OF_ACCEPTED_PURCHASE_NUMBERS = 1;
  private static final int INDEX_OF_PURCHASE_NUMBER = 0;
  private static final String PURCHASE_NUMBER_AFAB_PREFIX = "Einkaufsabschluss ";
  private List<ZwangsVerbindungDto> list;

  private static Collector<OfferDto, ?, Map<String, OfferDto>> getOffersCollector() {
    return Collectors
        .toMap(OfferDto::getOfferNumber, o -> o, ZwangsVerbindungListDto::merge);
  }

  private static OfferDto merge(OfferDto o1, OfferDto o2) {
    o1.addPackageNumbers(o2.getPackageNumbers());
    return o1;
  }

  private static OfferDto map(ZwangsVerbindungDto input) {
    String offerNumber = input.getOfferNumber();
    String offerDate = getOfferDate(input);
    OfferDto offerDto;
    if (hasForwardSlash(offerNumber)) {
      int forwardSlashIndex = getForwardSlashIndex(offerNumber);
      String packageNumber = extractPackageNumberFrom(offerNumber, forwardSlashIndex);
      offerNumber = extractOfferNumber(offerNumber, forwardSlashIndex);
      offerDto = getOfferFor(offerNumber, offerDate, List.of(packageNumber));
    } else {
      offerDto = getOfferFor(offerNumber, offerDate, new ArrayList<>());
    }
    return offerDto;
  }

  private static String getOfferDate(ZwangsVerbindungDto input) {
    LocalDate offerDate = input.getOfferDate();
    return nonNull(offerDate)
        ? offerDate.toString()
        : null;
  }

  private static boolean isNotN3Type(ZwangsVerbindungDto zwangsVerbindungDto) {
    return zwangsVerbindungDto.getAbhType() != AbhType.N3;
  }

  private static String extractOfferNumber(String offerNumber, int forwardSlashIndex) {
    return offerNumber.substring(FIRST_CHAR_INDEX, forwardSlashIndex);
  }

  private static String extractPackageNumberFrom(String offerNumber, int forwardSlashIndex) {
    return offerNumber.substring(getPackageNumberBeginIndex(forwardSlashIndex));
  }

  private static int getPackageNumberBeginIndex(int forwardSlashIndex) {
    return forwardSlashIndex + 1;
  }

  private static int getForwardSlashIndex(String offerNumber) {
    return offerNumber.indexOf(FORWARD_SLASH_CHARACTER);
  }

  private static boolean hasForwardSlash(String offerNumber) {
    return offerNumber.contains(FORWARD_SLASH_CHARACTER);
  }

  private static OfferDto getOfferFor(
      String offerNumber, String offerDate, List<String> packageNumbers) {
    return OfferDto.builder()
                   .offerNumber(offerNumber)
                   .packageNumbers(new ArrayList<>(packageNumbers))
                   .offerDate(offerDate)
                   .build();
  }

  private static String mapToOfferDetailsString(Map<String, OfferDto> map) {
    return map.values()
              .stream()
              .map(OfferDto::getPattern)
              .collect(Collectors.joining(COMMA_DELIMITER));
  }

  public ZwangsVerbindungCreationDto extract(String abhId) {
    List<ZwangsVerbindungDto> matchingWith = findMatchingWith(abhId);
    return new ZwangsVerbindungListDto(matchingWith).extract();
  }

  private List<ZwangsVerbindungDto> findMatchingWith(String abhId) {
    return list.stream()
               .filter(zv -> isAbhIdMatch(abhId, zv))
               .toList();
  }

  public ZwangsVerbindungCreationDto extract() {
    return ZwangsVerbindungCreationDto
        .builder()
        .offerDetails(getOfferDetails())
        .preisAufbauten(getFormattedAbhPriceExcSum())
        .regieKosten(getFormattedRegiePriceSum())
        .purchaseNumber(getPurchaseNumber())
        .build();
  }

  private String getPurchaseNumber() {
    List<String> purchaseNumberList = list
        .stream()
        .map(ZwangsVerbindungDto::getPurchaseNumber)
        .filter(pn -> !pn.equalsIgnoreCase(NO_PURCHASE_NUMBER))
        .filter(pn -> !pn.equalsIgnoreCase(ZNB_BANF_PURCHASE_NUMBER))
        .distinct()
        .toList();
    if (purchaseNumberList.size() > NUMBER_OF_ACCEPTED_PURCHASE_NUMBERS) {
      throw new IllegalStateException("There must be one purchase number");
    }
    return purchaseNumberList.size() == NUMBER_OF_ACCEPTED_PURCHASE_NUMBERS
        ? PURCHASE_NUMBER_AFAB_PREFIX + purchaseNumberList.get(INDEX_OF_PURCHASE_NUMBER)
        : StringUtils.EMPTY;
  }

  private String getOfferDetails() {
    Map<String, OfferDto> offersMap =
        Stream.ofNullable(list)
              .flatMap(Collection::stream)
              .filter(ZwangsVerbindungListDto::isNotN3Type)
              .map(ZwangsVerbindungListDto::map)
              .collect(getOffersCollector());
    return mapToOfferDetailsString(offersMap);
  }

  private String getFormattedAbhPriceExcSum() {
    return AfabPriceFormatter
        .toAfabPriceFormat(list.stream()
                               .filter(ZwangsVerbindungListDto::isNotN3Type)
                               .mapToDouble(ZwangsVerbindungDto::getAbhPriceExc)
                               .sum());
  }

  private String getFormattedRegiePriceSum() {
    return AfabPriceFormatter
        .toAfabPriceFormat(list.stream()
                               .filter(ZwangsVerbindungListDto::isNotN3Type)
                               .mapToDouble(ZwangsVerbindungDto::getRegieprice)
                               .sum());
  }

  public boolean hasGuTypeMatchFor(String abhId) {
    return list.stream()
               .filter(ZwangsVerbindungListDto::isNotN3Type)
               .anyMatch(zv -> isAbhIdMatch(abhId, zv));
  }

  private static boolean isAbhIdMatch(String abhId, ZwangsVerbindungDto zv) {
    return StringUtils.equals(abhId, zv.getAbhId());
  }
}
