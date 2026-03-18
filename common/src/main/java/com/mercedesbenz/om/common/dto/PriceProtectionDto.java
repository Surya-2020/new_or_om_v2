package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PriceProtectionDto {
    private Long id;
    private String priceProtectionStart;
    private String priceProtectionEnd;
    private Integer priceProtectionPeriod;
    private String referenceDate;
    private Boolean active;
    private BrandIdDto brand;
}
