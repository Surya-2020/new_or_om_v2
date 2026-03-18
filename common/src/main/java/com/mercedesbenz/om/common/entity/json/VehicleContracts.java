package com.mercedesbenz.om.common.entity.json;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.bbc.ContractPartyDto;
import com.mercedesbenz.om.common.util.OmConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class VehicleContracts {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = OmConstants.YYYY_MM_DD, format = "date", description = "Start of the requested delivery period", example = "2023-01-21")
    @NotNull
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate requestedDeliveryDateFrom;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = OmConstants.YYYY_MM_DD, format = "date", description = "Start of the requested delivery period", example = "2023-01-21")
    @NotNull
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate requestedDeliveryDateTo;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains the information related to the contract partner")
    @NotNull
    @Valid
    private ContractPartyDto contractParty;
    @Schema(description = "Final price of the vehicle, with discounts applied", example = "29673.91")
    @NotNull
    private Double contractPrice;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "true/false", defaultValue = "false", description = "Indicates if the vehicle is to be leased or not. Default value is false.", example = "false")
    private Boolean isLeasing;
}
