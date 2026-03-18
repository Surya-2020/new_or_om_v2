package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.DateUtils.doPeriodsOverlap;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.DISABLED;
import static com.mercedesbenz.om.common.util.OmConstants.WILDCARD;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.rpa.ZwangVerbindungPriceDTO;
import com.mercedesbenz.om.common.entity.ZwangsVerbindung;
import com.mercedesbenz.om.common.enumeration.AbhType;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.exception.RegularBadRequestException;
import com.mercedesbenz.om.common.mapper.ZwangsVerbindungMapper;
import com.mercedesbenz.om.common.repository.ZwangsVerbindungRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.ZwangsVerbindungService;
import com.mercedesbenz.om.common.util.BaumusterUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public record ZwangsVerbindungServiceImpl(
    ZwangsVerbindungRepository repository, BrandService brandService)
    implements ZwangsVerbindungService {

  @Override
  public List<ZwangsVerbindung> findAllByAbhCodeIn(Set<String> aCodes) {
    return repository.findAllByAbhCodeIn(aCodes);
  }

  @Override
  public List<String> findAllABHCodes() {
    return repository.findAll()
                     .stream()
                     .map(ZwangsVerbindung::getAbhCode)
                     .toList();
  }

  @Override
  public ZwangsVerbindungDto findByABHCodeAndEmptyMBCode(String abhCode) {
    return ZwangsVerbindungMapper.INSTANCE.toDto(
        repository.findTopByAbhCodeAndMbCodeIsNull(abhCode)
                  .orElse(null));
  }

  @Override
  public List<ZwangsVerbindungDto> all(long brandId, String query) {
    var abhDetailsMatched = repository
        .findAllByActiveEqualsAndBrandIdAndMbCodeIsNullAndQuery(
            ACTIVE, brandId, query);
    var abhDetailsListMatched =
        repository.findAllByActiveEqualsAndBrandIdAndMbCodeIsNull(ACTIVE, brandId)
                  .stream()
                  .filter(
                      zwangsVerbindungDto ->
                          codesContainQuery(
                              zwangsVerbindungDto
                                  .getRelatedCodes()
                                  .getCodes(),
                              query)
                              || codesContainQuery(
                              zwangsVerbindungDto
                                  .getOmittedCodes()
                                  .getCodes(),
                              query))
                  .collect(Collectors.toSet());
    abhDetailsListMatched.addAll(abhDetailsMatched);

    var sortedZwangsVerbindungs =
        new ArrayList<>(abhDetailsListMatched);
    sortedZwangsVerbindungs.sort(
        (abhDetails1, abhDetails2) -> {
          try {
            return Integer.compare(
                Integer.parseInt(abhDetails2.getAbhCode()),
                Integer.parseInt(abhDetails1.getAbhCode()));
          } catch (NumberFormatException numberFormatException) {
            return abhDetails2.getAbhCode()
                              .compareTo(abhDetails1.getAbhCode());
          }
        });
    return sortedZwangsVerbindungs.stream()
                                  .map(ZwangsVerbindungMapper.INSTANCE::toDto)
                                  .toList();
  }

  @Override
  public ZwangsVerbindungDto findById(long id) {
    return repository
        .findById(id)
        .map(ZwangsVerbindungMapper.INSTANCE::toDto)
        .orElseThrow(() -> new EntityNotFoundException(id));
  }

  @Override
  public void deleteByIds(List<Long> ids) {
    var zwangsVerbindungs = repository.findAllById(ids);
    zwangsVerbindungs.forEach(zw -> zw.setActive(DISABLED));
    repository.saveAll(zwangsVerbindungs);
  }

  @Override
  public ZwangsVerbindungDto create(ZwangsVerbindungDto dto) {
    var model = ZwangsVerbindungMapper.INSTANCE.toModel(dto);
    model.setBrand(brandService.findById(dto.getBrand()
                                            .getId()));
    return ZwangsVerbindungMapper.INSTANCE.toDto(repository.save(model));
  }

  @Override
  public ZwangsVerbindungDto update(long id, ZwangsVerbindungDto dto) {
    Optional<ZwangsVerbindung> optionalZwangsVerbindung = repository.findById(id);
    if (optionalZwangsVerbindung.isPresent()) {
      validateUniqueness(List.of(dto), repository.findAllByActiveAndIdNot(ACTIVE, dto.getId()));
      ZwangsVerbindung zwangsVerbindung = optionalZwangsVerbindung.get();
      zwangsVerbindung.setAbhCode(dto.getAbhCode());
      zwangsVerbindung.setAbhType(dto.getAbhType());
      zwangsVerbindung.setAbhPartner(dto.getAbhPartner());
      zwangsVerbindung.setAbhPrice(dto.getAbhPrice());
      zwangsVerbindung.setAbhPriceExc(dto.getAbhPriceExc());
      zwangsVerbindung.setRegieprice(dto.getRegieprice());
      zwangsVerbindung.setBwCode(dto.getBwCode());
      zwangsVerbindung.setBwfpsCodeDescription(dto.getBwfpsCodeDescription());
      zwangsVerbindung.setAbhCodeLF(dto.getAbhCodeLF());
      zwangsVerbindung.setOfferNumber(dto.getOfferNumber());
      zwangsVerbindung.setOfferValidFrom(dto.getOfferValidFrom());
      zwangsVerbindung.setOfferValidTo(dto.getOfferValidTo());
      zwangsVerbindung.setAddress(dto.getAddress());
      zwangsVerbindung.setPurchaseNumber(dto.getPurchaseNumber());
      zwangsVerbindung.setBaumuster(dto.getBaumuster());
      zwangsVerbindung.setRelatedCodes(dto.getRelatedCodes());
      zwangsVerbindung.setOmittedCodes(dto.getOmittedCodes());
      zwangsVerbindung.setAbhId(dto.getBodybuilderId());
      zwangsVerbindung.setOfferDate(dto.getOfferDate());

      zwangsVerbindung.setBrand(brandService.findById(dto.getBrand()
                                                         .getId()));
      return ZwangsVerbindungMapper.INSTANCE.toDto(repository.save(zwangsVerbindung));
    }
    return null;
  }

  @Override
  public List<ZwangsVerbindungDto> create(List<ZwangsVerbindungDto> dtos) {
    validateUniqueness(dtos, repository.findAllByActive(ACTIVE));
    var zwangsVerbindungs = dtos.stream()
                                .map(ZwangsVerbindungMapper.INSTANCE::toModel)
                                .toList();
    zwangsVerbindungs.forEach(p -> p.setBrand(
        brandService.findById(p.getBrand()
                               .getId())));
    return repository.saveAll(zwangsVerbindungs)
                     .stream()
                     .map(ZwangsVerbindungMapper.INSTANCE::toDto)
                     .toList();
  }

  @Override
  public List<ZwangsVerbindungDto> findAll() {
    return repository.findAll()
                     .stream()
                     .map(ZwangsVerbindungMapper.INSTANCE::toDto)
                     .toList();
  }

  @Override
  public List<ZwangsVerbindungDto> findAllThatMatchBaumuster(String baumuster,
      LocalDate referenceDate) {
    var prefixes = BaumusterUtil.getAllPrefixes(baumuster);
    var zwangsverbindungs = repository.findAllByBaumusterInAndActive(prefixes, ACTIVE)
                                      .stream()
                                      .filter(e -> isValid(e, referenceDate))
                                      .toList();
    log.info(
        "Found matched zwangsverbindungs abh codes: ["
            + getFoundCodesJoinedWithComma(zwangsverbindungs)
            + "]");
    return checkDuplicatedAbhCodes(zwangsverbindungs)
        ? Collections.emptyList()
        : zwangsverbindungs.stream()
                           .map(ZwangsVerbindungMapper.INSTANCE::toDto)
                           .toList();
  }

  @Override
  public List<ZwangsVerbindungDto> findAllThatMatchBaumusterAndAbhOrderAvailable(
      String baumuster) {
    var prefixes = BaumusterUtil.getAllPrefixes(baumuster);
    var zwangsverbindungs =
        repository.findAllByBaumusterInAndActiveAndOrderAvailable(prefixes, ACTIVE, ACTIVE);
    log.info(
        "Found matched zwangsverbindungs abh codes: ["
            + getFoundCodesJoinedWithComma(zwangsverbindungs)
            + "]");
    return checkDuplicatedAbhCodes(zwangsverbindungs)
        ? Collections.emptyList()
        : zwangsverbindungs.stream()
                           .map(ZwangsVerbindungMapper.INSTANCE::toDto)
                           .toList();
  }

  @Override
  public Optional<ZwangsVerbindung> findByAbhCodeAndMbCodeIsNullThatMatchBaumuster(
      String abhCode, String baumuster) {
    var prefixes = BaumusterUtil.getAllPrefixes(baumuster);
    return repository.findTopByAbhCodeAndMbCodeIsNullAndBaumusterInAndActive(
        abhCode, prefixes, ACTIVE);
  }

  @Override
  public List<String> findAllABHCodesByAbhType(AbhType abhType) {
    return repository.findAllByAbhTypeAndActive(abhType, ACTIVE)
                     .stream()
                     .map(ZwangsVerbindung::getAbhCode)
                     .toList();
  }

  @Override
  public Map<String, Double> findAllByBodyBuilderCriteria(List<String> abhLegacyCodeCodes,
      AbhType abhType, String baumuster,
      LocalDate requestedDeliveryDate) {
    log.info("Entering findAllByBodyBuilderCriteria...");
    return repository.findAllByBodyBuilderCriteria(
                         abhLegacyCodeCodes,
                         ACTIVE,
                         abhType,
                         baumuster,
                         requestedDeliveryDate)
                     .stream()
                     .collect(Collectors.toMap(ZwangsVerbindung::getAbhCode,
                         ZwangsVerbindung::getAbhPrice));
  }


  @Override
  public List<String> findMatchedAbhCodes(Set<String> codes, String baumuster) {
    var baumusterPrefixes = BaumusterUtil.getAllPrefixes(baumuster);
    return repository
        .findAllByAbhCodeInAndActiveAndOfferValidFromNotNullAndOfferValidToNotNullAndMbCodeIsNullAndBaumusterIn(
            codes, ACTIVE, baumusterPrefixes)
        .stream()
        .filter(e -> isValid(e, LocalDate.now()))
        .map(ZwangsVerbindung::getAbhCode)
        .toList();
  }

  @Override
  public boolean isAbhCode(String code) {
    return repository.existsByAbhCode(code);
  }

  @Override
  public boolean isAbhCodeAndOrderNotAvailable(String option, boolean orderAvailable) {
    return repository.existsByAbhCodeAndOrderAvailable(option, orderAvailable);
  }

  @Override
  public Optional<Double> getN3CodesRelatedPrice(List<VehicleConfigurationEquipmentDto> options,
      LocalDate orderDate, String baumuster) {
    List<String> prefixes = getAllPrefixes(baumuster);
    List<String> searchedAbhCodes = getSearchedAbhCodes(options);
    List<ZwangsVerbindungDto> n3Codes = getMappedVerbindungList(searchedAbhCodes, prefixes,
        orderDate);
    log.info(
        n3Codes.isEmpty()
            ? "No n3 codes found"
            : "Found n3 codes: " + getAbhCodesForLog(n3Codes));
    return n3Codes.isEmpty() ? Optional.empty() : Optional.of(getAbhSum(n3Codes));
  }

  @Override
  public List<ZwangVerbindungPriceDTO> getN3CodesRelatedPrices(List<VehicleConfigurationEquipmentDto> options,
      LocalDate orderDate, String baumuster) {
    List<String> prefixes = getAllPrefixes(baumuster);
    List<String> searchedAbhCodes = getSearchedAbhCodes(options);
    List<ZwangsVerbindungDto> n3Codes = getMappedVerbindungList(searchedAbhCodes, prefixes,
        orderDate);
    log.info(
        n3Codes.isEmpty()
            ? "No n3 codes found"
            : "Found n3 codes: " + getAbhCodesForLog(n3Codes));
    return n3Codes.stream()
                  .map(ZwangVerbindungPriceDTO::createOf)
                  .toList();
  }

  private static String getAbhCodesForLog(List<ZwangsVerbindungDto> n3Codes) {
    return String.join(", ", n3Codes.stream()
                                    .map(ZwangsVerbindungDto::getAbhCode)
                                    .toList());
  }

  private static double getAbhSum(List<ZwangsVerbindungDto> zwangsVerbindungList) {
    return zwangsVerbindungList.stream()
                               .mapToDouble(ZwangsVerbindungDto::getAbhPrice)
                               .sum();
  }

  private List<ZwangsVerbindungDto> getMappedVerbindungList(List<String> searchedAbhCodes,
      List<String> prefixes, LocalDate orderDate) {
    log.info("Searched abh codes: {} and prefixes: {}", searchedAbhCodes, prefixes);
    List<ZwangsVerbindung> result = repository
        .findAllByAbhTypeIsAndAbhCodeInAndActiveIsTrueAndBaumusterIn(AbhType.N3, searchedAbhCodes,
            prefixes);
    log.info("Found matched zwangsverbindungs abh codes: [{}]", result);
    List<ZwangsVerbindungDto> validAndMapped = result
        .stream()
        .filter(zv -> isValid(zv, orderDate))
        .map(ZwangsVerbindungMapper.INSTANCE::toDto)
        .toList();
    log.info("Found matched and valid zwangsverbindungs abh codes: {}", validAndMapped);
    return validAndMapped;
  }

  private static List<String> getSearchedAbhCodes(
      List<VehicleConfigurationEquipmentDto> options) {
    return options.stream()
                  .map(VehicleConfigurationEquipmentDto::getCode)
                  .toList();
  }

  @Override
  public List<ZwangsVerbindungDto> findAllByAbhCodeInValidForOrder(
      Set<String> codes, LocalDate orderDate, String baumuster) {
    var prefixes = getAllPrefixes(baumuster);
    log.info("Searched abh codes: {}; searched prefixes: {}", codes, prefixes);
    List<ZwangsVerbindung> result = getZwangsVerbindungListFor(codes, prefixes)
        .stream()
        .filter(zv -> isValid(zv, orderDate))
        .toList();
    log.info("Found matched zwangsverbindungs abh codes: [{}]",
        getFoundCodesJoinedWithComma(result));
    validateSearchedByAbhCodesAndPrefixes(codes, result);
    return result.stream()
                 .map(ZwangsVerbindungMapper.INSTANCE::toDto)
                 .toList();
  }

  @Override
  public List<ZwangsVerbindung> findMatchedEntities(Set<String> codes, String baumuster) {
    var baumusterPrefixes = BaumusterUtil.getAllPrefixes(baumuster);
    return repository.findAllByAbhCodeInAndActiveAndOfferValidFromNotNullAndOfferValidToNotNullAndMbCodeIsNullAndBaumusterIn(
                         codes, ACTIVE, baumusterPrefixes)
                     .stream()
                     .filter(zw -> Objects.isNull(zw.getMbCode()))
                     .filter(zw -> isValid(zw, LocalDate.now()))
                     .filter(e -> Optional.ofNullable(e.getOrderAvailable())
                                          .orElse(false))
                     .toList();
  }

  @Override
  public List<ZwangsVerbindungDto> toggle(List<ZwangsVerbindungDto> dtos) {
    return dtos.stream()
               .map(dto -> {
                 var abhDetail = ZwangsVerbindungMapper.INSTANCE.toModel(dto);
                 abhDetail.setBrand(brandService.findById(dto.getBrand()
                                                             .getId()));
                 abhDetail.setOrderAvailable(!abhDetail.getOrderAvailable());
                 return ZwangsVerbindungMapper.INSTANCE.toDto(repository.save(abhDetail));
               })
               .toList();
  }

  @Override
  public List<ZwangsVerbindung> findAllByAbhId(@Param("abhId") String abhId) {
    return repository.findByAbhId(abhId);
  }

  private List<ZwangsVerbindung> getZwangsVerbindungListFor(
      Set<String> codes, List<String> prefixes) {
    return repository
        .findAllByMbCodeIsNullAndAbhCodeInAndActiveTrueAndOfferValidFromNotNullAndOfferValidToNotNullAndBaumusterIn(
            codes, prefixes);
  }

  private static String getFoundCodesJoinedWithComma(List<ZwangsVerbindung> result) {
    return result.stream()
                 .map(ZwangsVerbindung::getAbhCode)
                 .collect(Collectors.joining(", "));
  }

  private void validateSearchedByAbhCodesAndPrefixes(
      Set<String> codes, List<ZwangsVerbindung> zws) {
    if (checkDuplicatedAbhCodes(zws)) {
      throw new IllegalStateException(
          "Matched duplicated abh codes in zwangsverbindung table");
    }
    if (zws.size() != codes.size()) {
      var zwsCodes = zws.stream()
                        .map(ZwangsVerbindung::getAbhCode)
                        .toList();
      throw new IllegalStateException(
          "ABH codes were match the following abh codes in zwangsverbindung table: ["
              + codes.stream()
                     .filter(e -> !zwsCodes.contains(e))
                     .collect(Collectors.joining(", "))
              + "]");
    }
  }

  private List<String> getAllPrefixes(String source) {
    List<String> prefixes = new ArrayList<>();
    for (int i = 1; i <= source.length(); i++) {
      prefixes.add(source.substring(0, i));
    }
    prefixes.add("*");
    return prefixes;
  }

  private boolean isValid(ZwangsVerbindung zw, LocalDate orderDate) {
    return zw.getOfferValidFrom()
             .minusDays(1)
             .isBefore(orderDate)
        && orderDate.isBefore(zw.getOfferValidTo()
                                .plusDays(1));
  }

  private boolean checkDuplicatedAbhCodes(List<ZwangsVerbindung> zwangsVerbindungs) {
    long count = zwangsVerbindungs.stream()
                                  .map(
                                      zwangsVerbindung ->
                                          zwangsVerbindung.getAbhCode()
                                              + zwangsVerbindung.getOfferValidFrom()
                                              + zwangsVerbindung.getOfferValidTo())
                                  .distinct()
                                  .count();
    if (count != zwangsVerbindungs.size()) {
      log.error(
          "Zwangsverbindung table is configured incorrectly - found duplicate ABH codes for the same baumuster");
      return true;
    }
    return false;
  }

  private boolean codesContainQuery(List<String> codes, String query) {
    if (query == null) {
      return false;
    }
    for (String code : codes) {
      if (code.toLowerCase()
              .startsWith(query.toLowerCase())) {
        return true;
      }
    }
    return false;
  }

  private void validateUniqueness(List<ZwangsVerbindungDto> dtos, List<ZwangsVerbindung> existing) {
    dtos.forEach(requestElem -> {
      var requestValidFrom = requestElem.getOfferValidFrom();
      var requestValidTo = requestElem.getOfferValidTo();
      if (requestValidFrom.isAfter(requestValidTo)) {
        throw new RegularBadRequestException("The start date must not be later than the end date.");
      }

      var requestBaumuster = requestElem.getBaumuster();
      var requestAbhCode = requestElem.getAbhCode();

      existing.stream()
              .filter(existingElem -> existingElem.getAbhCode()
                                                  .equals(requestAbhCode))
              .filter(existingElem -> {
                var isExtensionOrTruncation =
                    existingElem.getBaumuster()
                                .startsWith(WILDCARD) ||
                        requestBaumuster.startsWith(WILDCARD) ||
                        existingElem.getBaumuster()
                                    .startsWith(requestBaumuster) ||
                        requestBaumuster.startsWith(existingElem.getBaumuster());

                return isExtensionOrTruncation && doPeriodsOverlap(requestValidFrom, requestValidTo,
                    existingElem.getOfferValidFrom(), existingElem.getOfferValidTo());
              })
              .findFirst()
              .ifPresent(e -> {
                throw new RegularBadRequestException(
                    "Duplicate entries exist. Check combination of ABH Code, Baumuster, Validity period.");
              });
    });
  }
}
