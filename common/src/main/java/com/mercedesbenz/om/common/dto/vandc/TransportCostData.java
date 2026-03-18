package com.mercedesbenz.om.common.dto.vandc;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransportCostData {

  @SerializedName("transpNettoCost")
  private String nettoCost;
  @SerializedName("transpNettoCostType")
  private String nettoCostType;
}
