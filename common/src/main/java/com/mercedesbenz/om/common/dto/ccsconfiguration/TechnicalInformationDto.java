package com.mercedesbenz.om.common.dto.ccsconfiguration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.AxlesDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.DimensionsDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.EngineDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.LoadingSpaceDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.LuggageSpaceDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.MeasureDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.SubDivisionDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.TransmissionDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.TyresDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.WeightsDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TechnicalInformationDto {
    private EngineDto engine;
    private DimensionsDto dimensions;
    private TransmissionDto transmission;
    private MeasureDto topSpeed;
    private Integer doors;
    private Integer seatsInstalled;
    private MeasureDto payload;
    private MeasureDto reserveTankCapacity;
    private MeasureDto capacityWithReserve;
    private MeasureDto kerbWeight;
    private String activeDriveCycle;
    private LuggageSpaceDto luggageSpace;
    private WeightsDto weights;
    private TyresDto tyres;
    private LoadingSpaceDto loadingSpace;
    private AxlesDto axles;
    private SubDivisionDto subDivision;
}
