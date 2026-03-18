package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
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
public class DeliveryLocationPublicApiDto {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255,description = "Identifier of the delivery location", example = "AHK35T")
    private String tosKey;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255,description = "Name of the delivery location", example = "Jandelsbrunn")
    private String locationName;
}
