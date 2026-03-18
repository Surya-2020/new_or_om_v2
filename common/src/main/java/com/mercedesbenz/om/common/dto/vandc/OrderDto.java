package com.mercedesbenz.om.common.dto.vandc;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDto {

  @SerializedName("CustomerCountryCode")
  private String customerCountryCode;
  @SerializedName("CustomerName1")
  private String customerName1;
  @SerializedName("CustomerLocation")
  private String customerLocation;
  @SerializedName("CustomerPostalCode")
  private String customerPostalCode;
  @SerializedName("CustomerStreet")
  private String customerStreet;
}
