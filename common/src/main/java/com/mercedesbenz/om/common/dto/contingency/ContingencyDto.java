package com.mercedesbenz.om.common.dto.contingency;

import static com.mercedesbenz.om.common.util.OmConstants.YYYY_MM_DD;
import static java.util.Optional.ofNullable;
import static org.apache.commons.lang3.StringUtils.EMPTY;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContingencyDto {

  @JsonProperty("deal_number")
  private String dealNumber;
  private String model;
  private String baumuster;
  private String nst;
  @JsonProperty("valid_from")
  private String validFrom;
  @JsonProperty("valid_to")
  private String validTo;
  @JsonProperty("expected_no_vehicles")
  private Double expectedNoVehicles;
  private ContextDto context;
  private BasePriceDto basePrice;
  private LocalPriceDto localPrice;
  private List<OptionsDto> options;
  private List<DealerFittedOptionsDto> dealerFittedOptions;
  private List<GCApprovalNumberDto> gcApprovalNumbers;
  private CustomerInfoDto customerInfo;
  private List<AllocationsDto> allocations;

  @JsonIgnore
  public String getValidFromDateStr() {
    return ofNullable(this.validFrom)
        .filter(str -> str.length() >= YYYY_MM_DD.length())
        .map(str -> str.substring(0, 10))
        .orElse(EMPTY);
  }

  @JsonIgnore
  public String getValidToDateStr() {
    return ofNullable(this.validTo)
        .filter(str -> str.length() >= YYYY_MM_DD.length())
        .map(str -> str.substring(0, 10))
        .orElse(EMPTY);
  }
}
