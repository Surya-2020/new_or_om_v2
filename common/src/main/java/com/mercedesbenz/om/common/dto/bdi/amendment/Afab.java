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
public class Afab {

  private String orderCreationDate;
  private String versionNumber;
  private String commissionNumber;
  private String orderIntakeDateProductive;
  private String orderConfirmationFlag;
  @SerializedName("TOSKey")
  private String tOSKey;
  private String customerNumber;
  private String consumingMarket;
  private String totalBodymountingWeightType;
  private String totalBodymountingWeight;
  private String dealerLeadtime;
  private String stockVehicleFlag;
  private String customerModelName;
}
