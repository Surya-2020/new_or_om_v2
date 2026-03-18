package com.mercedesbenz.om.common.dto.contingency;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BasePriceDto {
    private Double price;
    private Double netPrice;
    private String currency;
    private List<TaxDto> taxes;
}
