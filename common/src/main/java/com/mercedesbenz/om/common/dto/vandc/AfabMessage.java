package com.mercedesbenz.om.common.dto.vandc;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AfabMessage {

  private String messageSystem;
  private String errorWeighting;
  private String errorPrefix;
  private String errorNumber;
  private String errorMessage;
  private String consecutiveNumber;
}
