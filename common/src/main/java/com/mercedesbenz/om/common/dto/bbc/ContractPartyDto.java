package com.mercedesbenz.om.common.dto.bbc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
public class ContractPartyDto {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "The Mercedes-Benz customer number", example = "507109")
    @NotBlank
    private String contractPartyId;
    @Hidden
    private String contractPartyRole;
}
