package com.mercedesbenz.om.common.dto.rpa;

import org.apache.commons.lang3.StringUtils;

class AfabPriceFormatter {

  private static final String OM_RADIX_POINT = ".";
  private static final String AFAB_RADIX_POINT = ",";

  private AfabPriceFormatter() {
  }

  public static String toAfabPriceFormat(Double price) {
    return StringUtils.replace(price.toString(), OM_RADIX_POINT, AFAB_RADIX_POINT);
  }
}
