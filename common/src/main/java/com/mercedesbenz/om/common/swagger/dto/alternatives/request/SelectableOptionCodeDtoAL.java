package com.mercedesbenz.om.common.swagger.dto.alternatives.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
public class SelectableOptionCodeDtoAL {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Code associated with the component", example = "JH6")
    private String code;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Code Type of the component", example = "0")
    private String codeType;
}
