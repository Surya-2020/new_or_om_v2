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
public class E1edk03 {
    @JsonProperty("IDDAT")
    private String iddat;
    @JsonProperty("DATUM")
    private String datum;
}
