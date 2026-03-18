package com.mercedesbenz.om.common.dto.bbc;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HealingInformationDto {
    private boolean healed;
    private List<HealingComponentDto> addedComponents;
    private List<HealingComponentDto> removedComponents;
}
