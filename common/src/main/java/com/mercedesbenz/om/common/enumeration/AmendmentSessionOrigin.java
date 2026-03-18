package com.mercedesbenz.om.common.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum AmendmentSessionOrigin {
  CONFIG_CHANGE(1),
  TYPE_CHANGE_WITH_CONFIG(2),
  TYPE_CHANGE_WITHOUT_CONFIG(3),
  AMEND_EXT_ORD_ID(4),
  TARGET_COUNTRY_CHANGE(5);
  private final int id;

  public static AmendmentSessionOrigin valueOf(int id) {
    return Arrays.stream(AmendmentSessionOrigin.values())
                 .filter(sessionOrigin -> id == sessionOrigin.getId())
                 .findFirst()
                 .orElse(null);
  }
}
