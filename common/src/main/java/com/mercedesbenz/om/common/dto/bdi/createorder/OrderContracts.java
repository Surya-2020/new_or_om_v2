package com.mercedesbenz.om.common.dto.bdi.createorder;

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
}
