package com.mercedesbenz.om.common.dto.session;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioCreateOrEditRequest {
    @NotEmpty
    private String portfolioModelName;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDate validFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDate validTo;

    @Min(0)
    @Max(100)
    private Double baseVehicleDiscount;

    @Min(0)
    @Max(100)
    private Double specialEquipmentDiscount;

    @Min(0)
    private BigDecimal fixedPrice;
}
