package com.mercedesbenz.om.common.dto.vandc;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActionArray {

  @SerializedName("ActionItem")
  private String actionItem;
  @SerializedName("ActionCosts")
  private String actionCosts;
}
