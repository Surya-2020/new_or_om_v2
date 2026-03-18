package com.mercedesbenz.om.common.dto.bdi.reply;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AFABMessage {

  private String messageSystem;
  private String errorWeighting;
  private String errorPrefix;
  private String errorNumber;
  private String errorMessage;
  private String consecutiveNumber;
}
