package com.mercedesbenz.om.common.dto;

import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class BwfpsBuildabilityCheckResult {
    private boolean isBuildable;
    private StatusState state;
    private ValidatedPrices validatedPrices;
}
