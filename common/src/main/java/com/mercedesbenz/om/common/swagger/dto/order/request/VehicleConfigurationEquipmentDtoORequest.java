package com.mercedesbenz.om.common.swagger.dto.order.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class VehicleConfigurationEquipmentDtoORequest {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Code of the configuration item", example = "A50")
    private String code;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Code Type of the configuration item", example = "0")
    private String codeType;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Price Information of the configuration item")
    private PriceInformationDtoORequest priceInformation;
}
