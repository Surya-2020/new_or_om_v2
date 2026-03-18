package com.mercedesbenz.om.common.swagger.dto.alternatives.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class VehicleConfigurationEquipmentDtoAL {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Code associated with the equipment", example = "9147")
    private String code;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Code Type of the equipment.", example = "2")
    private String codeType;
}
