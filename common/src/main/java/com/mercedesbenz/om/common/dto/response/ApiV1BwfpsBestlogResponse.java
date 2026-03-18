package com.mercedesbenz.om.common.dto.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.mercedesbenz.om.common.dto.request.bwfps.StatusCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JacksonXmlRootElement(localName = "RESPONSE")
public class ApiV1BwfpsBestlogResponse {
    @JsonProperty("MESTYP")
    @Builder.Default
    private String mestyp = "RESPONSE";

    @JsonProperty("SNDPRN")
    private String sndprn;

    @JsonProperty("RCVPRN")
    @Builder.Default
    private String rcvprn = "BWFPS";

    @JsonProperty("STATUS")
    @Builder.Default
    private StatusCode statusCode = new StatusCode();

    @JsonProperty("ERROR")
    @Builder.Default
    private String error = "";

    @JsonProperty("CUSTOMER_REF_NO")
    private Long customerRefNo;
}
