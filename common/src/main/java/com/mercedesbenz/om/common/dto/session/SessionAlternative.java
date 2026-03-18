package com.mercedesbenz.om.common.dto.session;

import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionAlternative {
    private List<SelectableOptionCodeDto> addedComponents;
    private List<SelectableOptionCodeDto> removedComponents;
    private List<SelectableOptionCodeDto> updatedComponents;
}
