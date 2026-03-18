package com.mercedesbenz.om.common.swagger.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class GetAlternatives400 extends GenericErrorResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED,
            description = "Missing parameter: Portfolio Id(portfolio id is mandatory), " +
            "Missing parameter: requested delivery date(requested delivery date is mandatory), " +
            "Missing parameter: configuration(vehicleConfigurationEquipments must not be empty), " +
            "Missing parameter: added codes(added codes must not be empty), " +
            "Provided Portfolio id is not authorized for the calling client(customer brand doesn't match portfolio brand), " +
            "Portfolio model currently archived. Please contact KAM(Buildability check not available for archived portfolio models), " +
            "Portfolio model currently deactivated. Please contact KAM(Buildability check not available for deactivated portfolio models), " +
            "CCS Response is empty. No alternatives found.(CCS returns no response during fetch alternatives), " +
            "Alternative(s) are not compatible with portfolio. Please contact your key account manager(Though CCS returns alternatives, there are no valid ones to be applied to portfolio), " +
            "This portfolio model is not available on %s(CCS throws Configuration Not Found Exception), " +
            "Missing mandatory codes: [ABC](Equipment code ABC is mandatory code for this configuration and needs to be added), " +
            "The action is not possible due to invalid codes: [ABC](Equipment code ABC is not a valid option for this configuration and needs to be removed or replaced).",
            example = "Missing parameter: Portfolio Id")
    public String message;
}
