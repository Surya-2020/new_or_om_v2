package com.mercedesbenz.om.common.swagger.dto.masterdata.response;

import com.mercedesbenz.om.common.dto.ccsconfiguration.TaxDto;
import com.mercedesbenz.om.common.dto.response.ApiV1MasterDataResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class PriceInformationMD {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Gross price of the equipment", example = "138.04")
    private Double price;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Net price of the equipment", example = "116.0")
    private Double netPrice;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Currency of the prices", example = "EUR")
    private String currency;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Array containing any applicable taxes and information")
    private List<TaxDto> taxes;
}
