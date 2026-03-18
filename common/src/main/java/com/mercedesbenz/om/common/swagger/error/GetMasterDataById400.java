package com.mercedesbenz.om.common.swagger.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class GetMasterDataById400 extends GenericErrorResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED,
            description = "More than one portfolio model (parent) found for ID: (portfolioId) and brandId: (brandId)(multiple portfolio returned while querying), " +
            "Portfolio model currently archived. Please contact KAM(Buildability check not available for archived portfolio models), " +
            "Portfolio model currently deactivated. Please contact KAM(Buildability check not available for deactivated portfolio models).",
            example = "More than one portfolio model (parent) found for ID: (portfolioId) and brandId: (brandId)")
    public String message;
}
