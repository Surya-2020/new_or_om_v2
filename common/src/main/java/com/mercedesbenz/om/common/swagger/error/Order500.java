package com.mercedesbenz.om.common.swagger.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Order500 extends GenericErrorResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED,
            description = "contract party id is missing(request must contain contract party id).",
            example = "contract party id is missing")
    public String message;
}
