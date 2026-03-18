package com.mercedesbenz.om.common.entity.json;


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
public class TargetCountry {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Name of the market that the vehicle is designed for", example = "Deutschland")
    private String countryName;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "ID of the market that the vehicle is designed for", example = "080")
    private String countryCode;
}
