package com.mercedesbenz.om.common.client;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

class VanBdiHeaderFactory {

  private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter
      .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");

  private static final Map<String, Object> COMMON_HEADERS = Map.of(
      "ce_specversion", "1.0",
      "ce_datacontenttype", "application/json",
      "ce_source", "OR"
  );

  private VanBdiHeaderFactory() {
  }

  static Map<String, Object> getCreationHeadersFor(String messageKey) {
    Map<String, Object> headers = new HashMap<>(COMMON_HEADERS);
    headers.put("ce_id", UUID.randomUUID());
    headers.put("ce_type", "VanDC.order.created/v1.0");
    headers.put("ce_subject", messageKey);
    headers.put("ce_time", DATE_TIME_FORMATTER.format(LocalDateTime.now()));
    headers.put("ce_dataschema", "VanDC.order.created_SCHEMA_v1.0.json");
    return headers;
  }

  static Map<String, Object> getAmendmentHeadersFor(String messageKey) {
    Map<String, Object> headers = new HashMap<>(COMMON_HEADERS);
    headers.put("ce_id", UUID.randomUUID());
    headers.put("ce_type", "VanDC.order.amended/v1.0");
    headers.put("ce_subject", messageKey);
    headers.put("ce_time", DATE_TIME_FORMATTER.format(LocalDateTime.now()));
    headers.put("ce_dataschema", "VanDC.order.amended_SCHEMA_v1.0.json");
    return headers;
  }
}
