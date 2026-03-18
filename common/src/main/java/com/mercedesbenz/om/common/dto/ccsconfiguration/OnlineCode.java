package com.mercedesbenz.om.common.dto.ccsconfiguration;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OnlineCode {

  @JsonProperty("onlineCode")
  private String value;
}
