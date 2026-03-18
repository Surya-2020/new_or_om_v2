package com.mercedesbenz.om.common.util;

import com.mercedesbenz.om.common.dto.page.PageableRequest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import org.apache.commons.collections4.CollectionUtils;

public class PageableRequestUtil {

  private static final Map<String, String> MAPPING_INT = Map.of(
      "comissionNumber", "number",
      "orderDate", "createdDate",
      "extOrderNumber", "externalReferenceNumber",
      "calculatedCompletion", "calculatedProductionDateTo",
      "lastModificationDate", "lastModifiedDate",
      "status", "color",
      "requestedDeliveryPeriod", "requestedDeliveryDateFrom",
      "typeChangeFreezingDate", "changeabilityDate",
      "configChangeFreezingDate", "changeabilityDate",
      "orderConfirmationStatus", "confirmationStatus"
  );
  private static final Map<String, String> MAPPING_EXT = Map.of(
      "comissionNumber", "number",
      "orderDate", "createdDate",
      "extOrderNumber", "externalReferenceNumber",
      "calculatedCompletion", "calculatedProductionDateTo",
      "lastModificationDate", "lastModifiedDate",
      "status", "externalColor",
      "description", "externalDescription",
      "requestedDeliveryPeriod", "requestedDeliveryDateFrom",
      "typeChangeFreezingDate", "changeabilityDate",
      "configChangeFreezingDate", "changeabilityDate"
  );

  public static PageableRequest mapSalesOrderData(PageableRequest pageableRequest, OrderAmendmentSettings orderAmendmentSettings,
      boolean isExternal) {
    var applicableMap = isExternal ? MAPPING_EXT : MAPPING_INT;

    var incomingSort = pageableRequest.getSorting();
    if (Objects.nonNull(incomingSort) && applicableMap.containsKey(incomingSort.getField())) {
      incomingSort.setField(applicableMap.get(incomingSort.getField()));
    }
    adjustChangeabilityDate(pageableRequest, orderAmendmentSettings);
    var incomingFilters = pageableRequest.getFiltering();
    if (CollectionUtils.isNotEmpty(incomingFilters)) {
      incomingFilters.forEach(filter -> {
        var mappedColumn = applicableMap.getOrDefault(filter.getColumn(), filter.getColumn());
        filter.setColumn(mappedColumn);
      });
    }
    return pageableRequest;
  }

  public static String mapColumnName(String columnName, boolean isExternal) {
    return (isExternal ? MAPPING_EXT : MAPPING_INT).getOrDefault(columnName, columnName);
  }

  private static void adjustChangeabilityDate(PageableRequest pageableRequest, OrderAmendmentSettings orderAmendmentSettings) {
    if(Objects.isNull(orderAmendmentSettings))
      return;
    var formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    if (CollectionUtils.isNotEmpty(pageableRequest.getFiltering())) {
      pageableRequest.getFiltering().forEach(filter -> {
        filter.getValues().forEach(value -> {
          if("configChangeFreezingDate".equals(filter.getColumn())) {
            var fromDate = LocalDate.parse(value.substring(0, 10), formatter).plusDays(Math.abs(orderAmendmentSettings.getConfigurationFreezePoint()));
            var toDate = LocalDate.parse(value.substring(13, 23), formatter).plusDays(Math.abs(orderAmendmentSettings.getConfigurationFreezePoint()));
            filter.getValues().set(0, fromDate + " - " + toDate);
          }
          if("typeChangeFreezingDate".equals(filter.getColumn())){
            var fromDate = LocalDate.parse(value.substring(0, 10), formatter).plusDays(Math.abs(orderAmendmentSettings.getTypeFreezePoint()));
            var toDate = LocalDate.parse(value.substring(13, 23), formatter).plusDays(Math.abs(orderAmendmentSettings.getTypeFreezePoint()));
            filter.getValues().set(0, fromDate + " - " + toDate);
          }
        });
      });
    }
  }
}
