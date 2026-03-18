package com.mercedesbenz.om.common.dto.request.bwfps.e1ed.k;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class E1edk17 {
    @JsonProperty("QUALF")
    private String qualf;
    @JsonProperty("LKOND")
    private String lkond;
}
