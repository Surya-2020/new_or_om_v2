package com.mercedesbenz.om.common.dto.contingency;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OptionsDto {

  private String code;
  private String name;
  private String codeType;
  private String legacyCodeType;
  private String componentType;
  private PriceInformationDto priceInformation;
  private Double discount;
  private Boolean standard;
  private Boolean selected;
  private Boolean fixed;
  private Boolean hidden;
  private Boolean pseudoCode;
  private Boolean rebatable;
  private Boolean healing;
}
