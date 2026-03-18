package com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TyresDto {
    private MeasureDto tyreLoadSingleTyres;
    private MeasureDto topSpeed;
    private Integer tyreNumber;
    private Integer tyreNumberFrontAxle;
    private Integer tyreNumberBackAxle;
    private MeasureDto radius;
}
