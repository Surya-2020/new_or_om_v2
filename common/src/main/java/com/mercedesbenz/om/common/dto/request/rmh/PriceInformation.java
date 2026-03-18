package com.mercedesbenz.om.common.dto.request.rmh;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PriceInformation {
    private Price baseVehiclePrice;
    private Price optionsPriceSum;
    private Price additionalOptionPriceSum;
    private Price totalVehiclePrice;
    private Price netPrice;
    private Double discount;
}
