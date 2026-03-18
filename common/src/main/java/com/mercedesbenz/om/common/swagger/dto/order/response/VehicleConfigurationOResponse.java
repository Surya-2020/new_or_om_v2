package com.mercedesbenz.om.common.swagger.dto.order.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class VehicleConfigurationOResponse {
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "Product Group", example = "VAN")
    private String productGroup;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "brand", example = "Mercedes-Benz")
    private String brand;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "Vehicle Body", example = "Cab Chassis")
    private String vehicleBody;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "Vehicle Class", example = "Sprinter")
    private String vehicleClass;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "Model Year", example = "XZ1")
    private String modelYear;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "Model Name", example = "Sprinter Chassis PRO 415 CDI standard")
    private String modelName;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "Baureihe", example = "907")
    private String baureihe;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "List of all options that are part of this vehicle")
    private List<VehicleConfigurationEquipmentOResponse> vehicleConfigurationEquipments;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "Vehicle Identification Number", example = "W1V91000324343543245")
    private String vin;
}
