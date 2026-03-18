package com.mercedesbenz.om.common.swagger.dto.buildability.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mercedesbenz.om.common.dto.bbc.ContractPartyDto;
import com.mercedesbenz.om.common.util.OmConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class VehicleContractsBU {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = OmConstants.YYYY_MM_DD, format = "date", description = "Start of the requested delivery period", example = "2023-01-21")
    @NotNull
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate requestedDeliveryDateFrom;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = OmConstants.YYYY_MM_DD, format = "date", description = "End of the requested delivery period", example = "2023-01-21")
    @NotNull
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate requestedDeliveryDateTo;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains the information related to the contract partner")
    @NotNull
    @Valid
    private ContractPartyDto contractParty;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Final price of the vehicle, with discounts applied", example = "29673.91")
    @NotNull
    private Double contractPrice;
}
