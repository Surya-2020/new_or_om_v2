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
public class DimensionsDto {
    private MeasureDto length;
    private MeasureDto width;
    private MeasureDto widthWithoutMirrors;
    private MeasureDto widthWithRetractedMirrors;
    private MeasureDto height;
    private MeasureDto luggageSpaceClosed;
    private MeasureDto bootCapacityMax;
    private MeasureDto bootCapacityMin;
    private MeasureDto wheelBase;
}
