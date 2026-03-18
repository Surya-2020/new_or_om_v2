package com.mercedesbenz.om.common.dto.bbc;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mercedesbenz.om.common.dto.ccsconfiguration.ComponentCategoryDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.ContextDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.ProductStructureDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class VehicleConfigDto {
    private String vehicleId;
    private ContextDto context;
    private BasePriceDto basePrice;
    private String name;
    private ProductStructureDto productStructure;
    private List<SelectableOptionCodeDto> vehicleComponents;
    private List<ComponentCategoryDto> componentCategories;
    private HealingInformationDto healingInformation;

    @JsonIgnore
    public boolean hasHealingInfo() {
        return Objects.nonNull(healingInformation);
    }
}


