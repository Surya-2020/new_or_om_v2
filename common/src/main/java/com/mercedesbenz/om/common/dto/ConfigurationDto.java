package com.mercedesbenz.om.common.dto;

import com.mercedesbenz.om.common.dto.base.AuditableDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ConfigurationDto extends AuditableDto {
    private Long id;
    private String baumuster;
    private String nst;
    private String customerModelName;
    private String salesReferenceName;
    private String vehicleModelName;
    private String productStructure;
    private List<SelectableOptionCodeDto> options;
    private Double basePrice;
    private BigDecimal contractPrice;
    private Boolean active;
}
