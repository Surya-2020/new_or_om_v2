package com.mercedesbenz.om.common.dto.ccsconfiguration;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.BrandDto;
import com.mercedesbenz.om.common.dto.base.AuditableDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CcsConfigurationDto extends AuditableDto {
    private Long id;
    private String baumuster;
    private TechnicalConfigurationDto technicalConfiguration; // 1
    private SelectableConfigurationDto selectedConfiguration; // 2
    private SelectableConfigurationDto pricingMbvd; // 3
    private SalesRefConfigurationDto salesReferenceNameMbvd; // 4
    private TechnicalConfigurationDto basePriceConfiguration; // 5
    private TechnicalConfigurationDto basicVehicleConfigurationWithCorrectPrices;
    private Boolean active;
    private BrandDto brand;
    private Double basePrice;
}
