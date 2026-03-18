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
public class AxlesDto {
    private Integer axleNumber;
    private MeasureDto permissibleWeightTotal;
    private MeasureDto permissibleWeightAxleFront;
    private MeasureDto permissibleWeightAxleBack;
    private MeasureDto permissibleWeightSolo;
    private MeasureDto axleLoadDistributionFront;
    private MeasureDto axleLoadDistributionBack;
    private MeasureDto axialDistanceToFrontAxleBasis;
}
