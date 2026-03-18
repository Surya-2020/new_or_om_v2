package com.mercedesbenz.om.common.enumeration;

import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SessionOrigin {
  MY_SALE_TYPES(1),
  MY_TEMPLATES(2),
  SALES_ORDER_DASHBOARD(3),
  BULK_ORDER(4);

  private final int id;

  public static SessionOrigin valueOf(int id) {
    return Arrays.stream(SessionOrigin.values())
                 .filter(sessionOrigin -> id == sessionOrigin.getId())
                 .findFirst()
                 .orElse(null);
  }
}
