package com.mercedesbenz.om.common.swagger.dto.constraint.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class MarketCO {
    @Schema(description = "ISO country string", example = "DE")
    private String country;
    @Schema(description = "ISO 3166 country code - combination of language and country", example = "de_DE")
    private String marketId;
    @Schema(description = "ISO language string", example = "de")
    private String language;
}
