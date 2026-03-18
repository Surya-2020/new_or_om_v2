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
public class TriganoConfigurationDto extends AuditableDto {
    private Long id;
    private TechnicalConfigurationDto technicalConfiguration;
    private SelectableConfigurationDto selectedConfiguration;
    private SelectableConfigurationDto pricingMbvd;
    private SalesRefConfigurationDto salesReferenceNameMbvd;
    private Boolean active;
    private BrandDto brand;
}
