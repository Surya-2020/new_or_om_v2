package com.mercedesbenz.om.common.swagger.dto.masterdata.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class VehicleConfigurationEquipmentMD {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "true/false", description = "Indicates if the configuration item is mandatory or optional equipment", example = "false")
    private Boolean mandatory;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Code of the configuration item", example = "Z3K")
    private String code;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Code Type of the configuration item", example = "0")
    private String codeType;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Name of the configuration item", example = "PR0")
    private String name;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "Unit for the bodyMountingWeight", example = "kg")
    private String bodyMountingWeightType;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "Additional weight that this configuration item adds to the base vehicle", example = "68.0")
    private Double bodyMountingWeight;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Price information of the configuration item")
    private PriceInformationMD priceInformation;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "true/false", description = "Indicates if the configuration item is rebatable", example = "false")
    private Boolean rebatable;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "true/false", description = "Indicates if the configuration item is a standard item of the base vehicle", example = "false")
    private Boolean standard;
}
