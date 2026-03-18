package com.mercedesbenz.om.common.dto.base;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class AuditableDto {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "yyyy-MM-ddTHH:mm:ss.fffffffffZ", format = "date-time", description = "Timestamp when the order was created", example = "2024-11-15T05:02:00.540860580Z", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String createdDate;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "yyyy-MM-ddTHH:mm:ss.fffffffffZ", format = "date-time", description = "Timestamp when the order was last modified", example = "2024-11-15T05:02:00.540860580Z", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String lastModifiedDate;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "User that created the order", example = "SYSTEM", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String createdBy;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "User that last modified the order", example = "SYSTEM", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String lastModifiedBy;
}
