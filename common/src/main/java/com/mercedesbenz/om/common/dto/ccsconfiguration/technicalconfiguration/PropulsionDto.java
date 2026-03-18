package com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropulsionDto {
    private String type;
    private String name;
    private String description;
}
