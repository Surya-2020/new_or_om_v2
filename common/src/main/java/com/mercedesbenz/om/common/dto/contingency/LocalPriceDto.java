package com.mercedesbenz.om.common.dto.contingency;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LocalPriceDto {

  @JsonProperty("total_vehicle_cost_without_discount")
  private Double totalVehicleCostWithoutDiscount;
  @JsonProperty("total_options_cost")
  private Double totalOptionsCost;
  @JsonProperty("total_dealer_fitted_options_cost")
  private Double totalDealerFittedOptionsCost;
  @JsonProperty("total_gcApprovalNumbers_cost")
  private Double totalGcApprovalNumbersCost;
  @JsonProperty("total_vehicle_cost_with_discount")
  private Double totalVehicleCostWithDiscount;
  @JsonProperty("total_vehicle_cost_with_discount_with_fitted_options")
  private Double totalVehicleCostWithDiscountWithFittedOptions;
  private String currency;
  private Double discount;
}
