package com.mercedesbenz.om.common.dto.bbc;

import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.swagger.dto.buildability.request.VehicleConfigurationBU;
import com.mercedesbenz.om.common.swagger.dto.buildability.request.VehicleContractsBU;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_LANGUAGE;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuildabilityRequestDto {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Id of the portfolio item that the buildability check refers to", example = "100011")
    @NotNull
    private Long portfolioId;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, defaultValue = "en", description = "Language of the market. Default value is en", example = "en")
    @Builder.Default
    private String language = DEFAULT_LANGUAGE;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains all contractual information", implementation = VehicleContractsBU.class)
    @NotNull
    @Valid
    private VehicleContracts vehicleContracts;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Details of the vehicle configuration", implementation = VehicleConfigurationBU.class)
    @NotNull
    @Valid
    private VehicleConfiguration vehicleConfiguration;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Base price of the vehicle, excluding optional codes, before discounts", example = "36400.00")
    @NotNull
    private double baseVehiclePrice;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Total price of the vehicle, including optional codes, before discounts", example = "58700.00")
    @NotNull
    private double totalVehiclePrice;

    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, defaultValue = "080", description = "ISO country code for configurational CCS calls. Default value is 080.", example = "080")
    private String consumingMarket;
}
