package com.mercedesbenz.om.common.dto.ccsconfiguration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TechnicalConfigurationDto {
    private Integer vehicleSortId;
    private String configurationId;
    private String vehicleId;
    private String internalModelSeries;
    private ContextDto context;
    private PriceInformationDto initialPrice;
    private PriceInformationDto basePrice;
    private PriceInformationDto configurationPrice;
    private PriceInformationDto deltaExtraEquipmentPrice;
    private String modelYear;
    private String productGroup;
    private ProductStructureDto productStructure;
    private List<SelectableOptionCodeDto> vehicleComponents;
    private List<ComponentCategoryDto> componentCategories;
    private TechnicalInformationDto technicalInformation;
    private InsuranceDetailsDto insuranceDetails;
    private Boolean wltpConfiguration;
    private String dataSupply;
    private ValidationStatus validationStatus;
}
