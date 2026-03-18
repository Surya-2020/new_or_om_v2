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
public class E1edp20 {
    @JsonProperty("WMENG")
    private String wmeng;
    @JsonProperty("AMENG")
    private String ameng;
    @JsonProperty("EDATU")
    private String edatu;
}
