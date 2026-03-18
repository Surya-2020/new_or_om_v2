package com.mercedesbenz.om.common.swagger.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class GetOrderByExtRefNum404 extends GenericErrorResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED,
            description = "Brand entity not found(The brand not exists for the customer number).",
            example = "Brand entity not found")
    public String message;
}
