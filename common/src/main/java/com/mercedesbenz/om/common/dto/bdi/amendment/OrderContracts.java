package com.mercedesbenz.om.common.dto.bdi.amendment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderContracts {

  private String requestedProductionDateFrom;
  private String requestedProductionDateTo;
  private String calculatedProductionDateFrom;
  private String calculatedProductionDateTo;
  private Price price;
}
