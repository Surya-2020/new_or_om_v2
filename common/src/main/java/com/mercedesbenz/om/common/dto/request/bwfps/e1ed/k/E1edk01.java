package com.mercedesbenz.om.common.dto.request.bwfps.e1ed.k;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"action"})
public class E1edk01 {

    @JacksonXmlProperty(isAttribute = true, localName = "SEGMENT")
    private final String segment = "1";

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("ACTION")
    private String action;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("BELNR")
    private Long belnr;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("CURCY")
    private String curcy;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("HWAER")
    private String hwaer;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("WKURS")
    private String wkurs;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("ZTERM")
    private String zterm;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("BSART")
    private String bsart;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("RECIPNT_NO")
    private Long recipntNo;
}
