package com.mercedesbenz.om.common.dto.abh;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AbhData {

    @JsonProperty("rolling-resistance-front-axle")
    private Double rollingResistanceFrontAxle;

    @JsonProperty("rolling-resistance-rear-axle")
    private Double rollingResistanceRearAxle;

    @JsonProperty("weight")
    private Double weight;

    @JsonProperty("weight-front-axle")
    private Double weightFrontAxle;

    @JsonProperty("weight-rear-axle")
    private Double weightRearAxle;

    @JsonProperty("weight-component")
    private Double weightComponent;

    @JsonProperty("front-surface")
    private Double frontSurface;

    @JsonProperty("delta-weight")
    private Double deltaWeight;

    @JsonProperty("delta-weight-front-axle")
    private Double deltaWeightFrontAxle;

    @JsonProperty("delta-weight-rear-axle")
    private Double deltaWeightRearAxle;

    @JsonProperty("delta-front-surface")
    private Double deltaFrontSurface;

    @JsonProperty("delta-rolling-resistance-front-axle")
    private Double deltaRollingResistanceFrontAxle;

    @JsonProperty("delta-rolling-resistance-rear-axle")
    private Double deltaRollingResistanceRearAxle;

    @JsonProperty("wltp-exception")
    private Boolean wltpException;
}
