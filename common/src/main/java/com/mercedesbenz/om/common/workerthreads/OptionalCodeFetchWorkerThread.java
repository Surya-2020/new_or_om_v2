package com.mercedesbenz.om.common.workerthreads;

import static com.mercedesbenz.om.common.util.MarketUtils.getMarket;
import static com.mercedesbenz.om.common.util.MasterDataPortfolioUtils.updateAuditFieldsForOptionalCodeJob;

import com.mercedesbenz.om.common.dto.PortfolioOptionalCodesDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.property.OptionalCodesProperty;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import com.mercedesbenz.om.common.util.ModelUtils;
import com.mercedesbenz.om.common.util.OmConstants;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

@Slf4j
@RequiredArgsConstructor
public class OptionalCodeFetchWorkerThread implements Runnable {

  private final CcsService ccsService;
  private final SteeringCodeService steeringCodeService;
  private final MasterData masterData;
  private final Long buildabilityCheckLeadTime;
  private final List<PortfolioOptionalCodesDto> optionalCodes;
  private final OptionalCodesProperty optionalCodesProperty;
  private final CountDownLatch latch;

  @Override
  public void run() {
    try {
      var now = LocalDate.now();
      var buildabilityCheckDate = now.plusDays(buildabilityCheckLeadTime);
      var brand = masterData.getBrand();
      var isUk = brand.isUK();

      log.info("Retrieving optional codes for portfolio id: {}", masterData.getId());
      var model = ModelUtils.getModels(masterData.getBaumuster(),
          masterData.getNst());
      var market = !brand.isOrganizationLevelDE() ? brand.getTargetMarket() :
          getMarket(OmConstants.DEFAULT_LANGUAGE,
              masterData.getCountry()
                        .getIsoCountryCode(),
              masterData.getBrand()
                        .getParsedTargetMarket());
      var ccsOptions = ccsService.getOptionsFromTechnicalConfig(
          model,
          market,
          buildabilityCheckDate.toString());
      log.info("Get Options From Technical Config CCS Call Successful");
      var options = masterData.getConfiguration()
                              .getOptions();

      var optionalCodesCcs = ccsOptions.stream()
                                       .filter(ccsOpt -> !ccsOpt.getSelected())
                                       .collect(Collectors.toList());
      var optionalCodesConfigs = options.stream()
                                        .filter(opt -> !opt.getSelected())
                                        .toList();

      var partitions = optionalCodesCcs.stream()
                                       .collect(
                                           Collectors.partitioningBy(
                                               n -> StringUtils.isNotBlank(n.getLegacyCodeType())
                                                    && optionalCodesProperty.legacyCodeTypes()
                                                                            .contains(
                                                                                n.getLegacyCodeType())
                                                    && n.getCode()
                                                        .length() == 4));

      var legacyOptions = partitions.get(true)
                                    .stream()
                                    .filter(f -> f.getCode()
                                                  .startsWith(brand.getNameFirstTypeChar()))
                                    .toList();

      optionalCodesCcs = partitions.get(false);
      optionalCodesCcs.addAll(legacyOptions);

      var addedOptionalCodes = filterHiddenAndStreeingCodes(difference(optionalCodesCcs, options));
      var removedOptionalCodes = filterHiddenAndStreeingCodes(
          difference(optionalCodesConfigs, ccsOptions));

      boolean oldOptionalCodeUpdateFlag = masterData.isOptionalCodeUpdate();
      if (CollectionUtils.isNotEmpty(addedOptionalCodes) || CollectionUtils.isNotEmpty(
          removedOptionalCodes)) {
        log.info("Added/Removed optional codes are present");
        masterData.setOptionalCodeUpdate(true);
        optionalCodes.add(populate(addedOptionalCodes, removedOptionalCodes));
        log.info("Populated Added & Removed optional codes");
      } else {
        log.info("Added/Removed optional codes are not present");
        masterData.setOptionalCodeUpdate(false);
      }
      updateAuditFieldsForOptionalCodeJob(oldOptionalCodeUpdateFlag, masterData);
    } catch (Exception ex) {
      log.error("Error in optional code fetch for Baumuster:" + masterData.getBaumuster());
    }
    latch.countDown();
  }

  private List<SelectableOptionCodeDto> filterHiddenAndStreeingCodes(
      List<SelectableOptionCodeDto> list) {
    list = list.stream()
               .filter(e -> !steeringCodeService.isSteeringCode(e.getCode()))
               .filter(f -> !f.getHidden())
               .toList();
    return list;
  }

  private PortfolioOptionalCodesDto populate(List<SelectableOptionCodeDto> addedOptionalCodes,
      List<SelectableOptionCodeDto> removedOptionalCodes) {
    var portfolioOptionalCodesDto = new PortfolioOptionalCodesDto();
    portfolioOptionalCodesDto.setId(masterData.getId());
    portfolioOptionalCodesDto.setBaumuster(masterData.getBaumuster());
    portfolioOptionalCodesDto.setTypeRestrictions(masterData.getTypeRestrictions());
    portfolioOptionalCodesDto.setTypeRestrictionsString(
        String.join("+", masterData.getTypeRestrictions()));
    portfolioOptionalCodesDto.setPortfolioModelName(masterData.getCustomerModelName());
    portfolioOptionalCodesDto.setAdded(addedOptionalCodes.stream()
                                                         .map(SelectableOptionCodeDto::getCode)
                                                         .toList());
    portfolioOptionalCodesDto.setRemoved(removedOptionalCodes.stream()
                                                             .map(SelectableOptionCodeDto::getCode)
                                                             .toList());

    if (masterData.getValidFrom() != null) {
      portfolioOptionalCodesDto.setValidFrom(
          DateTimeFormatter.ISO_LOCAL_DATE.format(masterData.getValidFrom()));
    }
    if (masterData.getValidTo() != null) {
      portfolioOptionalCodesDto.setValidTo(
          DateTimeFormatter.ISO_LOCAL_DATE.format(masterData.getValidTo()));
    }

    portfolioOptionalCodesDto.setAddedCodesObjects(addedOptionalCodes);
    portfolioOptionalCodesDto.setRemovedCodesObjects(removedOptionalCodes);
    return portfolioOptionalCodesDto;
  }

  private List<SelectableOptionCodeDto> difference(List<SelectableOptionCodeDto> list1,
      List<SelectableOptionCodeDto> list2) {
    return list1.stream()
                .filter(code1 ->
                    list2.stream()
                         .map(SelectableOptionCodeDto::getCode)
                         .noneMatch(code2 -> code1.getCode()
                                                  .equals(code2)))
                .toList();
  }
}
