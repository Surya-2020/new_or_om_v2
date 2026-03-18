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
public class DealerFittedOptionsDto {

  private String partNumber;
  private String productName;
  private String componentType;
  private Double discount;
  private Double quantity;
  private PriceInformationDto priceInformation;
  private String rebatable;
}
