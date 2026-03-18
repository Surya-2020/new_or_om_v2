package com.mercedesbenz.om.common.dto.ccsconfiguration;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WeightDto {
    @Schema(description = "Amount of weight associated with the component", example = "0")
    private Double amount;
    @Schema(description = "Unit of weight associated with the component", example = "kg")
    private String unit;
}
