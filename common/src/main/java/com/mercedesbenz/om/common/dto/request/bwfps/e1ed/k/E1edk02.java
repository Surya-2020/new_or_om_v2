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
public class E1edk02 {
    @JsonProperty("QUALF")
    private String qualf;
    @JsonProperty("BELNR")
    private String belnr;
    @JsonProperty("DATUM")
    private String datum;
    @JsonProperty("UZEIT")
    private String uzeit;
}
