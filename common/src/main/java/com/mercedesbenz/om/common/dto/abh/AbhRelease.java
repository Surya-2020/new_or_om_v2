package com.mercedesbenz.om.common.dto.abh;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.ZonedDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class AbhRelease {

    @JsonProperty("date")
    private ZonedDateTime date;

    @JsonProperty("number")
    private String number;

    @JsonProperty("reasonForRefusal")
    private String reasonForRefusal;

    @JsonProperty("state")
    private String state;

    @JsonProperty("vehicleCheckNecessary")
    private boolean vehicleCheckNecessary;
}
