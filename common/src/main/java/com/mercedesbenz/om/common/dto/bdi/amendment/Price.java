package com.mercedesbenz.om.common.dto.bdi.amendment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Price {

  private String grossPrice;
  private String taxAmount;
}
