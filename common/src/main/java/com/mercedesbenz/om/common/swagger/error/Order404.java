package com.mercedesbenz.om.common.swagger.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Order404 extends GenericErrorResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED,
            description = "Brand entity not found(The brand not exists for the customer number), " +
            "XY country entity not found(The country doesn't exist for the consuming market in request), " +
            "Portfolio with id: (portfolio id) not found(The master data with requested portfolio id does not exist).",
            example = "Brand entity not found")
    public String message;
}
