package com.mercedesbenz.om.common.util;

import static com.mercedesbenz.om.common.util.OmConstants.LOG_END;
import static com.mercedesbenz.om.common.util.OmConstants.LOG_START;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;

import java.util.Map;

@Slf4j
public class LogUtil {

  public static final String PHASE = "phase";

  public static void initializeTags(
      String internalId,
      String externalId,
      Long brandId,
      String process,
      String subProcess,
      String type
  ) {
    MDC.clear();
    MDC.put("internalId", internalId);
    MDC.put("externalId", externalId);
    MDC.put("brandId", String.valueOf(brandId));
    MDC.put("process", process);
    MDC.put("subProcess", subProcess);
    MDC.put("type", type);
    setPhaseTagStart();
    log.info(StringUtils.EMPTY);
    MDC.put(PHASE, StringUtils.EMPTY);
  }

  public static void logStartWithTags(String process, Map<String, String> tags)
  {
    clearTags();
    setProcessTag(process);
    setPhaseTagStart();
    tags.forEach(LogUtil::setTag);
    logDetails();
    setPhaseTagBlank();
  }

  public static void logStart(String process) {
    clearTags();
    setProcessTag(process);
    setPhaseTagStart();
    logDetails();
    setPhaseTagBlank();
  }

  public static void logEndNested(String process) {
    setProcessTag(process);
    logEnd();
  }

  public static void logEndNestedWithBrandId(String process, Long brandId) {
    setProcessTag(process);
    setBrandIdTag(brandId);
    logEnd();
  }

  public static void logStartWithBrandId(String process, Long brandId) {
    clearTags();
    setProcessTag(process);
    setBrandIdTag(brandId);
    setPhaseTagStart();
    logDetails();
    setPhaseTagBlank();
  }

  public static void setInternalIdTag(String internalId) {
    MDC.put("internalId", internalId);
  }

  public static void setExternalIdTag(String externalId) {
    MDC.put("externalId", externalId);
  }

  public static void setBrandIdTag(Long brandId) {
    MDC.put("brandId", String.valueOf(brandId));
  }

  public static void setProcessTag(String process) {
    MDC.put("process", process);
  }
  public static void setMasterDataIdTag(Long id) {
    MDC.put("masterDataId", String.valueOf(id));
  }

  public static void setTag(String tagName, String tagValue) {
    MDC.put(tagName, tagValue);
  }

  public static void setPhaseTagStart() {
    MDC.put(PHASE, LOG_START);
  }

  public static void setPhaseTagEnd() {
    MDC.put(PHASE, LOG_END);
  }

  public static void setPhaseTagBlank() {
    MDC.put(PHASE, StringUtils.EMPTY);
  }

  public static void logDetails() {
    log.info(StringUtils.EMPTY);
  }

  public static void logEnd() {
    setPhaseTagEnd();
    logDetails();
    clearTags();
  }

  public static void logEnd(String message) {
    setPhaseTagEnd();
    log.info(message);
    clearTags();
  }

  public static void clearTags() {
    MDC.clear();
  }
}
