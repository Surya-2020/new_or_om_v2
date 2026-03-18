package com.mercedesbenz.om.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequestValidationDto {
    private Long id;
    private String range;
    private Long requestedDeliveryLeadTime;
    private Long buildabilityCheckLeadTime;
    private Boolean active;
    private BrandIdDto brand;
}
