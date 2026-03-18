package com.mercedesbenz.om.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class ValidatedPrices {
    private Double basePrice;
    private Double totalVehiclePrice;
    private Double contractPrice;
}
