package com.mercedesbenz.om.common.dto;

import static com.mercedesbenz.om.common.entity.enumerated.StatusState.CONFIG_CHANGED;
import static com.mercedesbenz.om.common.entity.enumerated.StatusState.TRANSMISSION_FAILED;
import static com.mercedesbenz.om.common.entity.enumerated.StatusState.VERSION_MISMATCH;
import static com.mercedesbenz.om.common.order.option.OptionPicker.filterVisibleCodes;
import static com.mercedesbenz.om.common.util.OmConstants.AMENDMENT_REQUEST_SENT;
import static com.mercedesbenz.om.common.util.OmConstants.PRICE_CHANGED_ERROR;
import static com.mercedesbenz.om.common.util.OmConstants.YES;

import static com.mercedesbenz.om.common.util.SalesOrderUtils.concatConfiguredCodes;
import static com.mercedesbenz.om.common.util.SalesOrderUtils.hasConfigChanged;
import static com.mercedesbenz.om.common.util.SalesOrderUtils.hasPriceChanged;
import static java.lang.String.format;
import static java.util.Objects.nonNull;
import static java.util.Objects.isNull;
import static java.util.Optional.ofNullable;
import static org.apache.commons.lang3.BooleanUtils.NO;
import static org.apache.commons.lang3.StringUtils.EMPTY;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.entity.enumerated.Color;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.service.OrderAmendmentSettingsService;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.mercedesbenz.om.common.util.SalesOrderUtils;
import com.mercedesbenz.om.common.util.ValidationUtils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.apache.commons.lang3.StringUtils;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SalesOrderOverviewDto {

  private Long id;
  private String commissionNumber;
  private String baumuster;
  private String nst;
  private String customerModelName;
  private String salesReferenceName;
  private String calculatedCompletion;
  private String orderDate;
  private String invoiceDate;
  private String changeabilityDate;
  private String cancellationDate;
  private String configurationDate;
  private String lastModificationDate;
  private String requestedDeliveryDateFrom;
  private String requestedDeliveryDateTo;
  private String externalOrderId;
  private Color statusColor;
  private Long afabProcessCount;
  private String description;
  private String detailedDescription;
  private String internalComment;
  private boolean active;
  private boolean visible;
  private String templateName;
  private Long portfolioId;
  private Boolean isLeasing;
  private String ibisNumber;
  private Boolean pkw;
  private String abhRelevant;
  private Boolean typeChange;
  private Boolean custInfoChange;
  private Boolean editConfig;
  private Boolean targetCountryChange;
  private Boolean canRestore;
  private String typeChangeFreezingDate;
  private String configChangeFreezingDate;
  private String targetCountry;
  private Boolean isCheckBoxEnable;
  private String orderConfirmationStatus;
  

  public static SalesOrderOverviewDto fromOrder(Order source, boolean isExternalApp,OrderAmendmentSettingsService orderAmendmentSettingsService) {
    var status = source.getStatus();
    var description = isExternalApp ? (StatusState.WORKBOX.equals(status.getState()) && nonNull(source.getAmendmentTimestamp())
			? AMENDMENT_REQUEST_SENT : status.getExternalDescription()) : status.getDescription();
    String detailedDescription = EMPTY;
    if (hasConfigChanged(status, source.getAddedOptions(), source.getRemovedOptions())) {
      String changedCodes = concatConfiguredCodes(filterVisibleCodes(source.getAddedOptions()),filterVisibleCodes(source.getRemovedOptions()));
      description = CONFIG_CHANGED.equals(status.getState())
          ? format("%s: %s", status.getDescription(), changedCodes)
          : description;

      detailedDescription = CONFIG_CHANGED.equals(status.getState())
          ? description
          : format("Configuration changed: %s", changedCodes);

    }
    if (StringUtils.isEmpty(detailedDescription) && hasPriceChanged(source, status)) {
      detailedDescription = PRICE_CHANGED_ERROR;
    }

    Long brandId = Optional.ofNullable(source.getBrand()).map(Brand::getId).orElse(null);
    OrderAmendmentSettings orderAmendmentSettings = orderAmendmentSettingsService.getOrderAmendmentSettings(brandId);
    var orderConfirmationStatus = !isExternalApp ? source.getOrderConfirmationStatus() == null ? null :
		source.getOrderConfirmationStatus().getConfirmationStatus() :null;
    return builder()
        .id(source.getId())
        .portfolioId(source.getPortfolioId())
        .commissionNumber(mapNullableString(source.getNumber()))
        .orderDate(ofNullable(source.getCreatedDate())
            .map(ZonedDateTime::toOffsetDateTime)
            .map(OffsetDateTime::toString)
            .orElse(EMPTY))
        .baumuster(mapNullableString(source.getBaumuster()))
        .nst(mapNullableString(source.getNst()))
        .customerModelName(mapNullableString(source.getCustomerModelName()))
        .salesReferenceName(mapNullableString(source.getSalesReferenceName()))
        .calculatedCompletion(mapNullableDate(source.getCalculatedProductionDateTo()))
        .invoiceDate(mapNullableDate(source.getInvoiceDate()))
        .changeabilityDate(mapNullableDate(source.getChangeabilityDate()))
        .cancellationDate(mapNullableDate(source.getCancellationDate()))
        .lastModificationDate(ofNullable(source.getLastModifiedDate())
            .map(ZonedDateTime::toString)
            .orElse(EMPTY))
        .requestedDeliveryDateFrom(mapNullableDate(source.getRequestedDeliveryDateFrom()))
        .requestedDeliveryDateTo(mapNullableDate(source.getRequestedDeliveryDateTo()))
        .externalOrderId(mapNullableString(source.getExternalOrderId()))
        .statusColor(isExternalApp ? status.getExternalColor() : status.getColor())
        .afabProcessCount(getAfabProcessCount(source))
        .description(description)
        .detailedDescription(detailedDescription)
        .internalComment(mapNullableString(source.getInternalComment()))
        .active(source.isActive())
        .visible(source.isVisible())
        .templateName(source.getTemplateName())
        .isLeasing(source.getIsLeasing())
        .ibisNumber(source.getIbisNumber())
        .pkw(source.getPkw())
        .abhRelevant(ofNullable(source.getAbhRelevant())
            .map(SalesOrderOverviewDto::mapBoolean)
            .orElse(EMPTY)
        )
        .typeChange(SalesOrderUtils.isTypeChangeApplicable(source, orderAmendmentSettings))
        .editConfig(SalesOrderUtils.isConfigChangeApplicable(source, orderAmendmentSettings))
        .targetCountryChange(SalesOrderUtils.isTargetCountryChangeApplicable(source, orderAmendmentSettings))
        .custInfoChange(SalesOrderUtils.isCustomerInfoChangeApplicable(source, orderAmendmentSettings))
        .configChangeFreezingDate(mapNullableDate(SalesOrderUtils.getConfigChangeFreezingDate(orderAmendmentSettings, source.getChangeabilityDate())))
        .typeChangeFreezingDate(mapNullableDate(SalesOrderUtils.getTypeChangeFreezingDate(orderAmendmentSettings, source.getChangeabilityDate())))
        .canRestore(SalesOrderUtils.canRestoreOrder(source))
        .targetCountry(source.getOrderingMarket())//to use ordering market as consuming market changes during replication.
        .isCheckBoxEnable(!isExternalApp  && source.getBrand().isOrganizationLevelEs() ? isCheckBoxEnable(source):null)
        .orderConfirmationStatus(orderConfirmationStatus)
        .build();
  }




	private static Boolean isCheckBoxEnable(Order source) {
		return StringUtils.isNotBlank(source.getNumber()) && (isNull(source.getTransferRequestTimestamp())
				|| ValidationUtils.checkCommissionNumNotStockVehicle(source));
	}




private static String mapBoolean(Boolean abh) {
    return Boolean.TRUE.equals(abh) ? YES : NO;
  }

  private static String mapNullableDate(LocalDate calculatedProductionDateTo) {
    return ofNullable(calculatedProductionDateTo)
        .map(LocalDate::toString)
        .orElse(EMPTY);
  }

  private static String mapNullableString(String number) {
    return ofNullable(number).orElse(EMPTY);
  }

  private static Long getAfabProcessCount(Order source) {
    StatusState state = source.getStatus()
                              .getState();
    return nonNull(state) && List.of(TRANSMISSION_FAILED, VERSION_MISMATCH)
                                 .contains(state) && isForAmendment(source)
        ? source.getAfabProcessCount()
        : null;
  }

  private static boolean isForAmendment(Order source) {
    return source.getBrand()
                 .isPrebooking();
  }
}
