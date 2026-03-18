package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDeliveryLocation {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Identifier of the delivery location", example = "04290")
    @NotBlank
    private String tosKey;
    @Hidden
    private String locationName;
}
