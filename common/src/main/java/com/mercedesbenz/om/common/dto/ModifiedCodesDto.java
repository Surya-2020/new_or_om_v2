package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ModifiedCodesDto {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Code", example = "H1B")
    @NotBlank
    private String code;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Code Type", example = "0")
    @NotBlank
    private String codeType;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Name", example = "Controls for tachograph at front under roof liner")
    private String name;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Price Information")
    @NotNull
    private PriceInformationDto priceInformation;
}
