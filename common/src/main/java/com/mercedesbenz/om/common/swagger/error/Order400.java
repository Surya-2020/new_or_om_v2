package com.mercedesbenz.om.common.swagger.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Order400 extends GenericErrorResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED,
            description = "This portfolio model is not available on DD.MM.YYYY(Due to CCS Configuration Not Found Exception), " +
                    "Delivery location not valid(Valid delivery location (TOS Key) should be provided), " +
                    "Please provide a valid delta weight.(Either delta weight parameter is missing or invalid in the buildability check request), " +
                    "ExternalReferenceNumber `ext0602201` already exists(The order number already exists in the order dashboard. Unique order number should be provided), " +
                    "More than one portfolio model (parent) found for ID: (portfolioId) and brandId: (brandId)(multiple portfolio returned while querying), " +
                    "Portfolio model currently archived. Please contact KAM(Buildability check not available for archived portfolio models), " +
                    "Portfolio model currently deactivated. Please contact KAM(Buildability check not available for deactivated portfolio models), " +
                    "Price Protection is missing mandatory fields(Price Protection table is not populated properly), " +
                    "Missing mandatory codes: [ABC](Equipment code ABC is mandatory code for this configuration and needs to be added), " +
                    "The action is not possible due to invalid codes: [ABC](Equipment code ABC is not a valid option for this configuration and needs to be removed or replaced), " +
                    "Check Failure: Request is missing a color code(No valid color code included in the buildability check request), " +
                    "Check Failure: Invalid code format for code: AB*(Equipment code AB* has invalid code format), " +
                    "Check Failure: Following codes aren't unique: ABC(Equipment code ABC was included more than once in the buildability check request), " +
                    "Check Failure: Unknown element in vehicleConfigurationEquipment list(The buildability check request contains an unknown element), " +
                    "Check Failure: [ABC, BCD] not compatible with portfolio. Contact KAM.(Equipment codes ABC, BCD are not available for the requested portfolio), " +
                    "Buildability Check Failure: +ABC (123,45 EUR), -XYZ(Equipment code ABC needs to be added where the undiscounted price is stated in brackets and Equipment code XYZ needs to be removed), " +
                    "Price incorrect: Base Price (40000,00)(Base vehicle price of the checked vehicle is incorrect), " +
                    "Price incorrect: Total Price (48882,00)(Total vehicle price of the checked vehicle configuration is incorrect), " +
                    "Price incorrect: Total Price disc (29817,24)(Total vehicle price disc. (Contract price) of the checked vehicle configuration is incorrect), " +
                    "Price incorrect: XYZ (40,00)(Price of 'XYZ' is incorrect with undiscounted equipment price in brackets and elements will be concatenated using comma as separator in case several prices are incorrect), " +
                    "Requested Deliv. Date should be within dd.MM.yyyy - dd.MM.yyyy(either delivery date is outside of the validity period of the portfolio or it is not possible to place an order with the sent requested delivery date where the earliest date is suggested in the response).",
            example = "This portfolio model is not available on DD.MM.YYYY")
    public String message;
}
