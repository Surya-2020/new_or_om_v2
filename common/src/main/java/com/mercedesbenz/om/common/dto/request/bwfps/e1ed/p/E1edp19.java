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
public class E1edp19 {
    @JsonProperty("QUALF")
    private String qualf;
    @JsonProperty("IDTNR")
    private String idtnr;
    @JsonProperty("KTEXT")
    private String ktext;
    @JsonProperty("IDTNR_EXTERNAL")
    private String idtnrExternal;
    @JsonProperty("IDTNR_GUID")
    private String idtnrGuid;
}
