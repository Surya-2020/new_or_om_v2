package com.mercedesbenz.om.rpa.service.afab;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;


@lombok.Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AfabRequest {

  @JsonProperty("cAn")
  String cAn;
  String webClientId;
  String windowNo;
  String language = "de";
  String applicationMode = "";
}
