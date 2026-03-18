package com.mercedesbenz.om.common.dto.bbc;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BasePriceDto {
    private double price;
    private double netPrice;
    private String currency;
}
