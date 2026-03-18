package com.mercedesbenz.om.common.dto.request.bwfps.e1ed.p;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class E1edpt1 {
    @JsonProperty("TDID")
    private String tdid;
    @JsonProperty("TSSPRAS")
    private String tsspras;
    @JsonProperty("TSSPRAS_ISO")
    private String tssprasIso;
    @JsonProperty("E1EDPT2")
    private E1edpt2 e1Edpt2;
}
