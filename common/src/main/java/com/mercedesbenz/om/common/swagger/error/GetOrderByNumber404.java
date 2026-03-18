package com.mercedesbenz.om.common.swagger.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class GetOrderByNumber404 extends GenericErrorResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED,
            description = "Brand entity not found(The brand not exists for the customer number), " +
            "No order found for number: XY(No order matched for the brand and commission number with visible flag as true).",
            example = "Brand entity not found")
    public String message;
}
