package com.mercedesbenz.om.common.dto.ccsconfiguration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TaxDto {
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "id of the tax", example = "id")
    private String id;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "amount of the tax", example = "0.0")
    private Double amount;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "base amount of the tax", example = "0.0")
    private Double baseAmount;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "charge of the tax", example = "0.0")
    private Double charge;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "rate of the tax", example = "0.0")
    private Double rate;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "tax code of the tax", example = "code")
    private String taxCode;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "tax flag of the tax", example = "flag")
    private String taxFlag;
}
