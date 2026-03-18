package com.mercedesbenz.om.common.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AbhDetailsRequest {

  private Long orderId;
  private String gcApprovalNumber;
}
