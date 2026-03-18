package com.mercedesbenz.om.common.dto.error;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorDto {
    @NotNull
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Double timestamp;
    @NotNull
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String status;
    @NotNull
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String message;
}
