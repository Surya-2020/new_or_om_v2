package com.mercedesbenz.om.common.dto.abh;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AbhInquiry {
    @JsonProperty("url")
    private String url;

    @JsonProperty("processId")
    private String processId;

    @JsonProperty("name")
    private String name;

    @JsonProperty("abhNumber")
    private String abhNumber;

    @JsonProperty("partnerStatus")
    private String partnerStatus;

    @JsonProperty("subject")
    private String subject;

    @JsonProperty("description")
    private String description;

    @JsonProperty("state")
    private String state;

    @JsonProperty("offer")
    private AbhOffer offer;

    @JsonProperty("preRelease")
    private String preRelease;

    @JsonProperty("release")
    private AbhRelease release;
}


