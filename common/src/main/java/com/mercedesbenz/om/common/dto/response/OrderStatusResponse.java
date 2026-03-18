package com.mercedesbenz.om.common.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.entity.enumerated.Color;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderStatusResponse {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Indicates the code of the status of order", example = "1000")
    private String code;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Indicates the status description of order", example = "Order request received")
    private String description;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Indicates the status of order", example = "ORANGE")
    private Color color;
}
