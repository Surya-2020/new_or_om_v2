package com.mercedesbenz.om.common.dto.email;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EmailType {
    NEW_IBIS_NUMBER_REQUIRED("email/new_ibis_number_required",
            "New Ibis number required", EmailGroup.BWFPS),
    WARNING_NEW_IBIS_NUMBER_REQUIRED("email/warning_new_ibis_number_required",
            "Warning - New Ibis number required", EmailGroup.BWFPS),
    TENDER_FRAMEWORK_CONTRACT("email/tender_framework_contract",
    	   "Rahmenvertrag zur Ausschreibung ${subjectCN} - CSV Datensätze der Mercedes-Benz Group", EmailGroup.BWFPS),
    SALES_KPI_MONTHLY_REPORT("email/sales_kpi_monthly_report", "Monthly OR Sales KPI Report", EmailGroup.ALL);
    private final String templateName;
    private final String subject;
    private final EmailGroup emailGroup;
}
