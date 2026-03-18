package com.mercedesbenz.om.common.dto.request.bwfps;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZdbmText2 {
    @JacksonXmlProperty(isAttribute = true, localName = "SEGMENT")
    private final String segment = "1";

    @JsonProperty("TDLINE")
    private String tdLine;
}
