package com.mercedesbenz.om.common.swagger.dto.buildability.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class PriceInformationDtoBU {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Net price of the code, before discounts", example = "333.00")
    private Double netPrice;
}
