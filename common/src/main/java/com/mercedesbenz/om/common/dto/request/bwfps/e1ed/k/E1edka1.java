package com.mercedesbenz.om.common.dto.request.bwfps.e1ed.k;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mercedesbenz.om.common.util.OmConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class E1edka1 {
    @JsonProperty("PARVW")
    private String parvw;
    @JsonProperty("PARTN")
    private String partn;
    @JsonProperty("TELFX")
    private String telfx;
    @JsonProperty("BNAME")
    private String bname;
    @JsonProperty("PAORG")
    private String paorg;
    @JsonProperty("ORGTX")
    private String orgtx;
    @JsonProperty("PAGRU")
    private String pagru;
    @JsonProperty("SPRAS")
    private String spras;
    @JsonProperty("SPRAS_ISO")
    private String spras_iso;
    @JsonProperty("LIFNR")
    private String lifnr;
    @JsonProperty("NAME1")
    private String name1;
    @JsonProperty("NAME2")
    private String name2;
    @JsonProperty("NAME3")
    private String name3;
    @JsonProperty("NAME4")
    private String name4;
    @JsonProperty("STRAS")
    private String stras;
    @JsonProperty("STRAS2")
    private String stras2;
    @JsonProperty("ORT01")
    private String ort01;
    @JsonProperty("PSTLZ")
    private String pstlz;
    @JsonProperty("LAND1")
    private String land1;
    @JsonProperty("TELF1")
    private String telf1;
    @JsonProperty("TELF2")
    private String telf2;
    @JsonProperty("REGIO")
    private String regio;


    @JsonIgnore
    public void cleanPersonalData() {
        bname = OmConstants.BLANK;
        telfx = OmConstants.BLANK;
    }
}
