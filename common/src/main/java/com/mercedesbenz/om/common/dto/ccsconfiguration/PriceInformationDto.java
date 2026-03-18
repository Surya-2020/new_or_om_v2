package com.mercedesbenz.om.common.dto.ccsconfiguration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;

import static com.mercedesbenz.om.common.util.OmConstants.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Slf4j
public class PriceInformationDto implements Serializable {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Gross price of the equipment", example = "579.0")
    private Double price;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Net price of the equipment", example = "579.0")
    @NotNull
    private Double netPrice;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Currency of the prices", example = "EUR")
    private String currency;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Array containing any applicable taxes and information")
    private List<TaxDto> taxes;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Formatted price of the equipment", example = "579,00 €")
    public String getFormattedPrice() {
        if (netPrice == null) {
            return null;
        }
        return String.format(PRICE_PATTERN, netPrice)
                .replace(POINT,DASH)
                .replace(COMMA,POINT)
                .replace(DASH,COMMA);
    }
}
