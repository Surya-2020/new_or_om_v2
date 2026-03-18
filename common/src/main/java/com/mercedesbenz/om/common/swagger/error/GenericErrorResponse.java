package com.mercedesbenz.om.common.swagger.error;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class GenericErrorResponse {
    @NotNull
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Double timestamp;
    @NotNull
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String status;
}
