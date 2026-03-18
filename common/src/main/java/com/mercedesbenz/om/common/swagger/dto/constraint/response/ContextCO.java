package com.mercedesbenz.om.common.swagger.dto.constraint.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import static com.mercedesbenz.om.common.util.OmConstants.YYYY_MM_DD;

@Data
public class ContextCO {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Market details")
    private MarketCO market;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Sales level restriction of a configurations. Default value is RETAIL.", defaultValue = "RETAIL", example = "RETAIL")
    private String salesLevel;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = YYYY_MM_DD, format = "date", description = "Date on which a configuration has to be valid.", example = "2023-08-31")
    private String configurationDate;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = YYYY_MM_DD, format = "date", description = "Specific pricing date of the configuration. Pricing date is equal to configuration date.", example = "2023-08-31")
    private String pricingDate;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "MDS Creator", example = "MDS PROD")
    private String mdsCreator;
}
