package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.dto.AbhScopeDto;
import com.mercedesbenz.om.common.dto.abh.AbhInquiry;
import com.mercedesbenz.om.common.dto.abh.AbhOffer;
import com.mercedesbenz.om.common.dto.abh.AbhRelease;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.request.AbhDetailsRequest;
import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.entity.AbhScope;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.ZwangsVerbindung;
import com.mercedesbenz.om.common.enumeration.AbhType;
import com.mercedesbenz.om.common.exception.ContactYourAdministratorException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.AbhScopeRepository;
import com.mercedesbenz.om.common.service.AbhScopeService;
import com.mercedesbenz.om.common.service.AbhService;
import com.mercedesbenz.om.common.service.ZwangsVerbindungService;
import com.mercedesbenz.om.common.util.OmConstants;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AbhScopeServiceImpl implements AbhScopeService {

  private final AbhService abhService;
  private final AbhScopeRepository scopeRepository;
  private final ZwangsVerbindungService zwangsVerbindungService;

  @Override
  public void saveABhDetails(AbhDetailsRequest abhDetailsRequest) {
//                Bodybuilder ID to be set
    AbhScope abhScope = scopeRepository.findByGcApprovalNumber(abhDetailsRequest.getGcApprovalNumber())
                   .orElseGet(() -> AbhScope.builder()
                                                                 .orderId(
                                                                     abhDetailsRequest.getOrderId())
                                                                 .gcApprovalNumber(
                                                                     abhDetailsRequest.getGcApprovalNumber())
                                                                 .abhId(StringUtils.EMPTY)
                                                                 .inquiry(
                                                                     abhService.fetch(
                                                                         abhDetailsRequest.getGcApprovalNumber()))
                                                                 .build());
    scopeRepository.save(abhScope);
  }

  public List<AbhScope> getScopesByID(Long orderId) {
    return scopeRepository.findByOrderId(orderId);
  }
  @Override
  public boolean update(AbhScopeDto dto) {
    var scope = scopeRepository.findById(dto.getId())
                               .orElseThrow(EntityNotFoundException::new);
    if(scope.getAbhType().equals(AbhType.N3)) {
      return true;
    }
    var gcApprovalNumber = dto.getGcApprovalNumber();
    if (Objects.nonNull(gcApprovalNumber)) {
      scope.setGcApprovalNumber(gcApprovalNumber);
      try {
        scope.setInquiry(abhService.fetch(gcApprovalNumber));
      } catch (Exception ex) {
        log.error("ABH inquiry fetch call failed for Approval Number: {}", gcApprovalNumber);
        return false;
      }
    }
    scopeRepository.save(scope);
    return true;
  }

  @Override
  public List<AbhOrderCreationDto> getGuAbhScopesByOrderId(Long orderId) {
    return scopeRepository.findByOrderId(orderId)
                          .stream()
                          .filter(abhScope -> AbhType.GU.equals(abhScope.getAbhType()))
                          .map(this::map)
                          .toList();
  }

  @Override
  @Transactional
  public boolean create(Order order, List<VehicleConfigurationEquipmentDto> vehicleEquipments) {
    var configCodes = vehicleEquipments.stream()
            .map(VehicleConfigurationEquipmentDto::getCode)
            .collect(Collectors.toSet());

    var zws = zwangsVerbindungService.findMatchedEntities(configCodes, order.getBaumuster());

    if (CollectionUtils.isEmpty(zws)) {
      return false;
    }

    validate(order, zws);
    var abhScopes = zws.stream()
            .map(z -> AbhScope.builder()
                    .orderId(order.getId())
                    .abhId(z.getAbhId())
                    .abhName(z.getAbhPartner())
                    .abhType(z.getAbhType())
                    .build())
            .peek(this::copyGcApprovalAndInquiry)
            .filter(abhScope -> abhScope.getAbhId() != null)
            .filter(distinctByKey(p -> p.getAbhId()))
            .toList();
    scopeRepository.deleteByOrderId(order.getId());
    scopeRepository.saveAll(abhScopes);
    return true;
  }

  private <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
    Map<Object, Boolean> seen = new ConcurrentHashMap<>();
    return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
  }

  private void validate(Order order, List<ZwangsVerbindung> zws) {
    var abhCodes = zws.stream()
                      .map(ZwangsVerbindung::getAbhCode)
                      .toList();

    if (abhCodes.stream()
                .distinct()
                .count() != zws.size()) {
      log.error(
          "Zwangsverbindung Table not configured correctly: Order {} has abh codes with duplicate definition {}",
          order.getId()
               .toString(), abhCodes);
      throw new ContactYourAdministratorException();
    }

    var bodybuilderIds = zws.stream()
                            .map(ZwangsVerbindung::getAbhId)
                            .distinct()
                            .toList();
    if (bodybuilderIds.stream()
                      .distinct()
                      .count() > 5) {
      log.error("Too many abh's were mapped: Order {} has the following abh id's: {}",
          order.getId()
               .toString(), bodybuilderIds);
      throw new ContactYourAdministratorException();
    }
  }

  private void copyGcApprovalAndInquiry(AbhScope abhScope) {
    if (abhScope.getOrderId() != null && abhScope.getAbhId() != null) {
      scopeRepository.findByOrderIdAndAbhId(abhScope.getOrderId(), abhScope.getAbhId())
              .ifPresent(scopes -> {
                scopes.forEach(scope -> {
                  if (scope.getGcApprovalNumber() != null && scope.getInquiry() != null) {
                    abhScope.setGcApprovalNumber(scope.getGcApprovalNumber());
                    abhScope.setInquiry(scope.getInquiry());
                  }
                });
              });
    }
  }

  private AbhOrderCreationDto map(AbhScope abhScope) {
    AbhInquiry inquiry = abhScope.getInquiry();
    AbhOffer offer = inquiry.getOffer();
    AbhRelease release = inquiry.getRelease();
    return AbhOrderCreationDto.builder()
                              .vehicleBodyTypeKey(offer.getVehiclebodyTypeKey())
                              .vehicleBodyTypeName(offer.getVehiclebodyTypeName())
                              .releaseDate(release.getDate())
                              .releaseNumber(release.getNumber())
                              .abhNumber(inquiry.getAbhNumber()
                                                .replace(OmConstants.DASH, StringUtils.EMPTY))
                              .abhName(inquiry.getName())
                              .processId(inquiry.getProcessId())
                              .offerDate(offer.getDate())
                              .validityTime(offer.getValidityTime())
                              .moddingCenterOfGravity(offer.getModdingCenterOfGravity())
                              .primeContractorShipType(offer.getPrimeContractorshipType())
                              .partnerStatus(inquiry.getPartnerStatus())
                              .moddingTime(offer.getModdingTime())
                              .warranty(offer.getWarrantyTransfer())
                              .subject(inquiry.getSubject())
                              .abhId(abhScope.getAbhId())
                              .build();
  }
}
