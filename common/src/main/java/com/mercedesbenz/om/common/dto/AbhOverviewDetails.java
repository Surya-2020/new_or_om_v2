package com.mercedesbenz.om.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class AbhOverviewDetails {
    private String abhCode;
    private String name;
    private Double customerPrice;
    private String bwfpsCode;
    private String bwfpsCodeDescription;
    private String abhCodeLf;
    private String leasingFactor;
    private String mbCode;
    private String abhPartner;
    private String offerNumber;
    private String offerValidFrom;
    private String offerValidTo;
}
