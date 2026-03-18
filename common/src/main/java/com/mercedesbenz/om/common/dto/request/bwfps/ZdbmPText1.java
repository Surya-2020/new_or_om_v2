package com.mercedesbenz.om.common.dto.request.bwfps;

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
@JsonPropertyOrder({"bedarfNr", "saId", "zdbmpText2"})
public class ZdbmPText1 {

    @JacksonXmlProperty(isAttribute = true, localName = "SEGMENT")
    private final String segment = "1";

    @JsonProperty("BEDARF_NR")
    private Long bedarfNr;

    @JsonProperty("SAID")
    private String saId;

    @JsonProperty("ZDBM_P_TEXT_2")
    private ZdbmText2 zdbmpText2;
}
