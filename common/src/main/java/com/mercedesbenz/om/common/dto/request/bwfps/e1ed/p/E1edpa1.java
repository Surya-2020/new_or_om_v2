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
public class E1edpa1 {
    @JsonProperty("PARVW")
    private String parvw;
    @JsonProperty("NAME1")
    private String name1;
    @JsonProperty("NAME2")
    private String name2;
    @JsonProperty("STRAS")
    private String stras;
    @JsonProperty("ORT01")
    private String ort01;
    @JsonProperty("PSTLZ")
    private String pstlz;
    @JsonProperty("LAND1")
    private String land1;
    @JsonProperty("HAUSN")
    private String hausn;
}
