package com.mercedesbenz.om.common.export.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class FileNameUtils {

  public static class Header {

    private static final String ATTACHMENT_FILENAME = "attachment:=filename=";
    public static final String ATTACHMENT_GENERAL_FILENAME = ATTACHMENT_FILENAME + "%s";
    public static final String ATTACHMENT_SALES_KPI_FILENAME_COMPLETE = ATTACHMENT_FILENAME + "%S Complete Sales KPI";
    public static final String ATTACHMENT_SALES_KPI_FILENAME_MONTHLY = ATTACHMENT_FILENAME + "%S Monthly Sales KPI";
    public static final String ATTACHMENT_SALES_KPI_FILENAME = ATTACHMENT_FILENAME + "%S Sales KPI";
    public static final String ATTACHMENT_DELIVERY_PLAN_FILENAME =
        ATTACHMENT_FILENAME + "%s %s_Delivery Plan_Framework Contract %s";
    public static final String ATTACHMENT_MASTER_DATA_PORTFOLIO_FILENAME =
        ATTACHMENT_FILENAME + "%s_%s_Portfolio";
    public static final String ATTACHMENT_CAR_LIST_FILENAME =
        ATTACHMENT_FILENAME + "%s_Cars_Liste";
    public static final String ATTACHMENT_MBAG_BESTELLUNG_FILENAME =
        ATTACHMENT_FILENAME + "%s_MBAG_Bestellung_%s";
    public static final String ATTACHMENT_LEASING_FAKTOR_FILENAME =
        ATTACHMENT_FILENAME + "%s_Leasing_List";
  }
}
