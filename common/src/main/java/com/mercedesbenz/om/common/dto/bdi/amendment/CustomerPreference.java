package com.mercedesbenz.om.common.dto.bdi.amendment;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerPreference {

  @SerializedName("KWCode")
  private String kwcode;
}
