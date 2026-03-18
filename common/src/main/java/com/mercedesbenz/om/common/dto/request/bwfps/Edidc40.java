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
@JsonPropertyOrder({"tabnam", "mandt", "code",
        "docNum", "iDocType", "cimType",
        "mesType", "mesCode", "sndprn", "rcvprn"})
public class Edidc40 {

    @JacksonXmlProperty(isAttribute = true, localName = "SEGMENT")
    private final String segment = "1";

    @JsonProperty("RCVPRN")
    private Long rcvprn;
    @JsonProperty("TABNAM")
    private String tabnam;
    @JsonProperty("MANDT")
    private String mandt;
    @JsonProperty("DOCNUM")
    private String docNum;
    @JsonProperty("IDOCTYP")
    private String iDocType;
    @JsonProperty("CIMTYP")
    private String cimType;
    @JsonProperty("MESTYP")
    private String mesType;
    @JsonProperty("MESCOD")
    private String mesCode;
    @JsonProperty("SNDPRN")
    private String sndprn;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("DOCREL")
    private String docrel;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("DIRECT")
    private String direct;
    @JsonProperty("OUTMOD")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String outmod;
    @JsonProperty("SNDPOR")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String sndpor;
    @JsonProperty("SNDPRT")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String sndprt;
    @JsonProperty("RCVPOR")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String rcvpor;
    @JsonProperty("RCVPRT")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String rcvprt;
    @JsonProperty("RCVPFC")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String rcvpfc;
    @JsonProperty("CREDAT")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String credat;
    @JsonProperty("CRETIM")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String cretim;
    @JsonProperty("SERIAL")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String serial;
    @JsonProperty("STATUS")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String status;
}
