package com.mercedesbenz.om.common.dto.orderamendment;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderAmendmentPortfolioDto {
    private String baumuster;
    private Long portfolioId;
    private String totalVehiclePrice;
    private String totalVehiclePriceDiscount;
    private String nst;
    private String typeRestriction;
}
