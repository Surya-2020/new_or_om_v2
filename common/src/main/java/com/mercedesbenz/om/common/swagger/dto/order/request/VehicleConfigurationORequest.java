package com.mercedesbenz.om.common.swagger.dto.order.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class VehicleConfigurationORequest {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "List of all options that are part of this vehicle")
    private List<VehicleConfigurationEquipmentDtoORequest> vehicleConfigurationEquipments;
}


