package com.mercedesbenz.om.common.swagger.dto.masterdata.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class VehicleConfigurationMD {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "yyyy-MM-ddTHH:mm:ss.fffffffffZ", format = "date-time", description = "Date when the configuration was created", example = "2024-09-10T07:36:14.912094Z")
    private String createdDate;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "yyyy-MM-ddTHH:mm:ss.fffffffffZ", format = "date-time", description = "Date when the configuration was last modified", example = "2024-10-10T07:36:14.912094Z")
    private String lastModifiedDate;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Baumuster of the base vehicle", example = "90714313")
    private String baumuster;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Defines the variant of the base vehicle", example = "R6B")
    private String nationalSalesType;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Base price of the vehicle", example = "58569.0")
    private Double vehicleBasePrice;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Vehicle Body", example = "Fahrgestell")
    private String vehicleBody;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Vehicle Class", example = "Sprinter")
    private String vehicleClass;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "MB sales reference name of the base vehicle", example = "Sprinter Fahrgestell PRO 419 CDI standard")
    private String vehicleModelName;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "List of the configuration items included in this configuration")
    private List<VehicleConfigurationEquipmentMD> vehicleConfigurationEquipments;
}
