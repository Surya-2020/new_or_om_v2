package com.mercedesbenz.om.common.dto.bbc;

import com.fasterxml.jackson.annotation.*;
import com.mercedesbenz.om.common.dto.ConfigurationStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class VehicleConfiguration {
    private String configurationId;
    private Boolean isValid;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate validatedOn;
    private String productGroup;
    private String brand;
    private String vehicleBody;
    private String vehicleClass;
    private String modelYear;
    private String modelName;
    private String baureihe;
    private String changeYear;
    private String totalBodyMountingWeightType;
    private Integer totalBodyMountingWeight;
    @Valid
    @NotEmpty
    private List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments;
    private ConfigurationStatus configurationStatus;
    @JsonProperty("VIN")
    private String vin;

    @JsonProperty("TBBAssemblyFinished")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String tbbaAssemplyFinished;

    @JsonProperty("TBBAssemblyStart")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String tbbaAssemplyStart;

    @JsonProperty("TBBAssemblyFinalOk")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String tbbaAssemplyFinalOk;
}

