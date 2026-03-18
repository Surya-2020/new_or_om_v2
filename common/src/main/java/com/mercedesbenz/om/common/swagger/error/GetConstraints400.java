package com.mercedesbenz.om.common.swagger.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class GetConstraints400 extends GenericErrorResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED,
            description = "No master data record has been found for your request(master data entry not found for combination of baumuster, nst, validity period, brand and active).",
            example = "No master data record has been found for your request")
    public String message;
}
