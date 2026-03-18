package com.mercedesbenz.om.common.swagger.dto.buildability.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class VehicleConfigurationBU {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "List of all options that are part of this vehicle")
    private List<VehicleConfigurationEquipmentDtoBU> vehicleConfigurationEquipments;
}


