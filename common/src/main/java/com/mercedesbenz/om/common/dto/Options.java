package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.UpperCamelCaseStrategy.class)
public class Options {

  @JsonProperty(value = "Optioncode")
  private String optionCode;
  private String optionDescription;
  @JsonProperty(value = "Optioncodetype")
  private String optionCodeType;
  @JsonProperty(value = "Optioncodeprice")
  private Double optionCodePrice;
  private String optionPackageFlag;
  private String optionPackSource;
  private String optionSeries;
  private String optionLineRim;

}
