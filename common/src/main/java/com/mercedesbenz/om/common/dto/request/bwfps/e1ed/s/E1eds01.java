package com.mercedesbenz.om.common.dto.request.bwfps.e1ed.s;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class E1eds01 {
    @JsonProperty("SUMID")
    private String sumid;
    @JsonProperty("SUMME")
    private String summe;
    @JsonProperty("SUNIT")
    private String sunit;
}
