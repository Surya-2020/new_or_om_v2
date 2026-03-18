package com.mercedesbenz.om.common.dto.request.bwfps;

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
@JsonPropertyOrder({"herstBestCode"})
public class Zdbmekpod {

    @JacksonXmlProperty(isAttribute = true, localName = "SEGMENT")
    private final String segment = "1";

    @JsonProperty("HERST_BEST_CODE")
    private String herstBestCode;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("TXZ01")
    private String txz01;
}
