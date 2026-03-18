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
public class EngineDto {
    private String fuelType;
    private String alternativeFuelType;
    private String engineConcept;
    private String driveConcept;
    private MeasureDto powerHp;
    private MeasureDto powerKw;
    private String cylinder;
    private MeasureDto capacity;
    private String emissionStandard;
    private MeasureDto engineTorque;
    private String typeOfPropulsion;
    private PropulsionDto propulsion;
    private MeasureDto cylinderArrangement;
    private MeasureDto engineSpeedMax;
    private MeasureDto engineSpeedTorqueMax;
}
