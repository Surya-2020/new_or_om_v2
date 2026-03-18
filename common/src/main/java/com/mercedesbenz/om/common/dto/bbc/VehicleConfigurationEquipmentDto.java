package com.mercedesbenz.om.common.dto.bbc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.ConfigurationStatus;
import com.mercedesbenz.om.common.dto.base.AuditableDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

@Data
@Slf4j
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@EqualsAndHashCode(callSuper = true)
public class VehicleConfigurationEquipmentDto extends AuditableDto implements Cloneable {
    @NotBlank
    private String code;
    @NotBlank
    private String codeType;
    private String source;
    private String serialType;
    private String packageInformation;
    private String categoryName;
    private String subCategoryStr;
    private String name;
    private String bodyMountingWeightType;
    private Double bodyMountingWeight;
    @NotNull
    private PriceInformationDto priceInformation;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String secondLevelCategoryName;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer secondLevelCategorySortId;
    private Boolean standard;
    private Boolean selected;
    private Boolean fixed;
    private Boolean hidden;
    private Boolean pseudoCode;
    private Boolean rebatable;
    private String legacyCodeType;
    private ConfigurationStatus configurationStatus;
    private String componentType;

    @Override
    public VehicleConfigurationEquipmentDto clone() throws CloneNotSupportedException {
        try {
            return (VehicleConfigurationEquipmentDto) super.clone();
        } catch (CloneNotSupportedException e) {
            log.error(e.getMessage(), e);
            throw e;
        }
    }

    public int compareTo(VehicleConfigurationEquipmentDto o) {
        return this.code.compareToIgnoreCase(o.getCode());
    }
}

