package com.mercedesbenz.om.common.dto.bbc;

import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HealingComponentDto {
    private String id;
    private String codeType;
    private String code;
    private String name;
    private PriceInformationDto priceInformation;
}
