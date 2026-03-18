package com.mercedesbenz.om.common.dto;

import static com.mercedesbenz.om.common.util.PriceUtils.formatToGerman;
import static com.mercedesbenz.om.common.util.PriceUtils.formatToUK;
import static com.mercedesbenz.om.common.util.PriceUtils.roundToHundredths;
import static com.mercedesbenz.om.common.util.PriceUtils.roundToUK;
import static java.time.format.DateTimeFormatter.ISO_LOCAL_DATE;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.Optional.of;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.json.TargetCountry;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MasterDataOverviewDto {

  private long id;
  private Long portfolioId;
  private String dealNumber;
  private String name;
  private String range;
  private String baumuster;
  private String nst;
  private String customerModelName;
  private String salesReferenceName;
  private List<String> typeRestrictions;
  private BigDecimal fixedPrice;
  private Double vehicleNetPrice;
  private String vehicleNetPriceFormatted;
  private String validFrom;
  private String validTo;
  private String lastModifiedDate;
  private String buildabilityCheckDate;
  private boolean active;
  private boolean hidden;
  private boolean availableToOrder;
  private boolean optionalCodeUpdate;
  private String configurationDate;
  private Boolean isValid;
  private String basePrice;
  private Double basePriceValue;
  private Double discountBaseVehicle;
  private Double discountEquipment;
  private List<TargetCountry> targetCountry;
  private ParentMasterDataDto parentMasterData;
  private String currency;
  private String lastValidatedOn;
  private Boolean forceHidden;
  private Long plannedVolume;
  private Long consumedVolume;
  private Long remainingVolume;

  public static MasterDataOverviewDto toOverview(MasterData portfolio) {
    if (isNull(portfolio)) {
      return null;
    }

    var configuration = portfolio.getConfiguration();

    var brand = portfolio.getBrand();
    var isUK = brand.isUK();

    var currency = of(configuration)
        .stream()
        .map(Configuration::getOptions)
        .flatMap(Collection::stream)
        .map(SelectableOptionCodeDto::getPriceInformation)
        .filter(Objects::nonNull)
        .map(PriceInformationDto::getCurrency)
        .filter(StringUtils::isNotEmpty)
        .findFirst()
        .orElse(null);

    var contractPrice = priceMapper(configuration.getContractPrice(), isUK);
    var basePrice = priceMapper(configuration.getBasePrice(), isUK);

    var plannedVolume = portfolio.getPlannedVolume() !=null ? portfolio.getPlannedVolume() : 0L;
    var remainingVolume = isUK ? plannedVolume - portfolio.getConsumedVolume() : 0L;

    var builder = MasterDataOverviewDto.builder()
                                       .id(portfolio.getId())
                                       .portfolioId(portfolio.getPortfolioId())
                                       .vehicleNetPrice(configuration.getContractPrice())
                                       .vehicleNetPriceFormatted(
                                           isUK ?
                                               formatToUK(contractPrice) :
                                               formatToGerman(contractPrice))
                                       .basePriceValue(configuration.getBasePrice())
                                       .basePrice(
                                           isUK ?
                                               formatToUK(basePrice) :
                                               formatToGerman(basePrice))
                                       .optionalCodeUpdate(optionalCodeUpdateMapper(portfolio))
                                       .currency(currency)
                                       .dealNumber(portfolio.getDealNumber())
                                       .name(portfolio.getName())
                                       .range(portfolio.getRange())
                                       .baumuster(portfolio.getBaumuster())
                                       .nst(portfolio.getNst())
                                       .customerModelName(portfolio.getCustomerModelName())
                                       .salesReferenceName(portfolio.getSalesReferenceName())
                                       .active(portfolio.isActive())
                                       .hidden(portfolio.isHidden())
                                       .availableToOrder(portfolio.isAvailableToOrder())
                                       .isValid(portfolio.getIsValid())
                                       .discountBaseVehicle(portfolio.getDiscountBaseVehicle())
                                       .discountEquipment(portfolio.getDiscountEquipment())
                                       .fixedPrice(portfolio.getFixedPrice())
                                       .parentMasterData(
                                           masterDataToParentMasterDataDto(
                                               portfolio.getParentMasterData()))
                                       .lastValidatedOn(
                                           mapZonedDateTime(portfolio.getLastValidatedOn()))
                                       .lastModifiedDate(
                                           mapZonedDateTime(portfolio.getLastModifiedDate()))
                                       .typeRestrictions(portfolio.getTypeRestrictions())
                                       .validFrom(ISO_LOCAL_DATE.format(portfolio.getValidFrom()))
                                       .validTo(ISO_LOCAL_DATE.format(portfolio.getValidTo()))
                                       .forceHidden(isUK ? nonNull(portfolio.getForceHidden())
                                           ? portfolio.getForceHidden() : false : false)
                                       .plannedVolume(plannedVolume)
                                       .consumedVolume(portfolio.getConsumedVolume())
                                       .remainingVolume(remainingVolume);

 
    if (nonNull(portfolio.getBuildabilityCheckDate())) {
      builder.buildabilityCheckDate(
          ISO_LOCAL_DATE.format(portfolio.getBuildabilityCheckDate()));
    }
    if (nonNull(portfolio.getConfigurationDate())) {
      builder.configurationDate(ISO_LOCAL_DATE.format(portfolio.getConfigurationDate()));
    }
    var targetCountries = portfolio.getTargetCountry();
    if (nonNull(targetCountries)) {
      builder.targetCountry(new ArrayList<>(targetCountries));
    }

    return builder.build();
  }

  protected static ParentMasterDataDto masterDataToParentMasterDataDto(MasterData masterData) {
    if (isNull(masterData)) {
      return null;
    }

    return ParentMasterDataDto.builder()
                              .createdDate(
                                  mapZonedDateTime(masterData.getCreatedDate()))
                              .lastModifiedDate(mapZonedDateTime(
                                  masterData.getLastModifiedDate()))
                              .createdBy(masterData.getCreatedBy())
                              .lastModifiedBy(masterData.getLastModifiedBy())
                              .id(masterData.getId())
                              .active(masterData.isActive())
                              .hidden(masterData.isHidden())
                              .build();
  }

  public static String mapZonedDateTime(ZonedDateTime zdt) {
    if (nonNull(zdt)) {
      return zdt.toOffsetDateTime()
                .toString();
    }

    return null;
  }

  private static Double priceMapper(Double price, boolean isUK) {
    if (nonNull(price)) {
      if (isUK) {
        return roundToUK(price);
      }
      return roundToHundredths(price);
    }
    return null;
  }

  private static boolean optionalCodeUpdateMapper(MasterData masterData) {
    return nonNull(masterData.getIsValid()) && masterData.getIsValid()
           && masterData.isOptionalCodeUpdate();
  }
}
