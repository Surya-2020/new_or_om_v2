package com.mercedesbenz.om.common.dto.ccsconfiguration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleComponentSelectableDto {
    private String id;
    private Integer componentSortId;
    private String codeType;
    private String legacyCodeType;
    private String code;
    private String name;
    private String componentType;
    private PriceInformationDto priceInformation;
    private Boolean standard;
    private Boolean selected;
    private Boolean fixed;
    private Boolean hidden;
    private Boolean pseudoCode;
}
