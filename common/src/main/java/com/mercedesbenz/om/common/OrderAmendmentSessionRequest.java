package com.mercedesbenz.om.common;

import com.mercedesbenz.om.common.enumeration.AmendmentSessionOrigin;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderAmendmentSessionRequest {

    @NotEmpty
    private Long masterDataId;
    @NotEmpty
    private Long orderId;
    @NotEmpty
    private String language;
    @NotNull
    private AmendmentSessionOrigin origin;
    private String newTargetCountry;
}
