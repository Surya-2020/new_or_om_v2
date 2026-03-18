package com.mercedesbenz.om.common.dto.contingency;

import static com.mercedesbenz.om.common.util.OmConstants.YYYY_MM_DD;
import static java.util.Optional.ofNullable;
import static org.apache.commons.lang3.StringUtils.EMPTY;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContextDto {

  private MarketDto market;
  private String salesLevel;
  private String configurationDate;
  private String pricingDate;

  @JsonIgnore
  public String getConfigurationDateStr() {
    return ofNullable(this.configurationDate)
        .filter(str -> str.length() >= YYYY_MM_DD.length())
        .map(str -> str.substring(0, 10))
        .orElse(EMPTY);
  }

  @JsonIgnore
  public String getPricingDateStr() {
    return ofNullable(this.pricingDate)
        .filter(str -> str.length() >= YYYY_MM_DD.length())
        .map(str -> str.substring(0, 10))
        .orElse(EMPTY);
  }
}
