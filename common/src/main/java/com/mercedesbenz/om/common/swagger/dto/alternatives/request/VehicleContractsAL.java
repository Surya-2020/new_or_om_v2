package com.mercedesbenz.om.common.swagger.dto.alternatives.request;

import com.mercedesbenz.om.common.util.OmConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
public class VehicleContractsAL {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = OmConstants.YYYY_MM_DD, format = "date", description = "Start of the requested delivery period", example = "2024-11-27")
    private LocalDate requestedDeliveryDateFrom;
}
