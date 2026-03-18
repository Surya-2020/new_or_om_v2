package com.mercedesbenz.om.common.dto.ccsconfiguration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SalesRefConfigurationDto {
    private Long vehicleSortId;
    private ContextDto context;
    private String modelId;
    private String internalModelSeries;
    private String name;
    private String shortName;
    private String baumuster;
    private String baureihe;
    private String nationalSalesType;
    private ProductStructureDto productStructure;
    private String productGroup;
    private VehicleClassDto vehicleClass;
    private VehicleBodyDto vehicleBody;
    private SizeClassDto sizeClass;
    private CcsBrandDto brand;
    private String modelYear;
    private List<ModelCodes> modelCodes;
    private PriceInformationDto priceInformation;
}
