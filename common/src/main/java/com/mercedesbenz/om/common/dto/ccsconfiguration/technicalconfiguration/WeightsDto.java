package com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WeightsDto {
    private MeasureDto unloadedWeight;
    private MeasureDto maximumWeight;
    private MeasureDto maximumTrailingLoadWithoutBrakes;
    private MeasureDto referenceMass;
    private MeasureDto referenceMassMin;
    private MeasureDto referenceMassMax;
}
