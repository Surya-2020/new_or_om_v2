package com.mercedesbenz.om.common.swagger.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class GetAlternatives404 extends GenericErrorResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED,
            description = "XY country entity not found(The country doesn't exist for the consuming market), " +
            "Brand entity not found(The brand not exists for the customer number).",
            example = "Brand entity not found")
    public String message;
}
