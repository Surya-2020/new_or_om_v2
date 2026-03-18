package com.mercedesbenz.om.common.swagger.dto.order.response;

import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class VehicleConfigurationEquipmentOResponse {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Option Code", example = "9147")
    private String code;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Option Code Type", example = "2")
    private String codeType;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Description of the code", example = "Base Duplicate Code 0")
    private String name;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Unit in which the Body Mounting Weight is given.", example = "kg")
    private String bodyMountingWeightType;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Additional weight of the equipment belonging to this code", example = "354.34")
    private Double bodyMountingWeight;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Price Information of the Option")
    private PriceInformationDto priceInformation;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Indicates if the code belongs to the standard equipment of the vehicle", example = "true")
    private Boolean standard;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Indicates if the code is rebatable", example = "true")
    private Boolean rebatable;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Indicates the legacy code type of the code", example = "D")
    private String legacyCodeType;
}
