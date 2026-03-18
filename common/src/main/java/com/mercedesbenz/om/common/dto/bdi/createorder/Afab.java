package com.mercedesbenz.om.common.dto.bdi.createorder;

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
  private String commissionNumber;
  private String customerNumber;
  private String dealerLeadTime;
  private String totalBodymountingWeightType;
  private String totalBodymountingWeight;
  @SerializedName("TOSKey")
  private String tOSKey;
  private String consumingMarket;
  private String extRefNumber;
  private String customerModelName;
  private String incoTerm;
  private String stockVehicleFlag;
  private String registrationCertificateRecipient;
  private String registrationFlag;
  private Boolean priorScheduleFlag;
  private String customerStreet;
  private String customerZipCode;
  private String customerCity;
  private String customerCountry;
  private String customerCountryCode;
}
