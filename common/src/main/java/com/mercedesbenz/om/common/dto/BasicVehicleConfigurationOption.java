package com.mercedesbenz.om.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class BasicVehicleConfigurationOption {
    private String componentType;
    private String secondLevelCategoryName;
    private Integer secondLevelCategorySortId;
    private String vehicleCode;
    private String vehicleCodeDescription;
    private String optionPrice;
    private Boolean discountable;
    private Boolean selected;
}
