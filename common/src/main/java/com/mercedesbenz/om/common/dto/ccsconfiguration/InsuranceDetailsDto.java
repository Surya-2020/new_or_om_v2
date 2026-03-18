package com.mercedesbenz.om.common.dto.ccsconfiguration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceDetailsDto {
    private Integer manufacturerKeyNumber;
    private Integer liabilityInsurance;
    private Integer partiallyComprehensiveInsurance;
    private String typeKeyNumber;
    private Integer comprehensiveInsurance;
}
