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
public class InvoiceDto {

  @SerializedName("CustomerSalutation")
  private String customerSalutation;
  @SerializedName("CustomerCountryCode")
  private String customerCountryCode;
  @SerializedName("CustomerLocation")
  private String customerLocation;
  @SerializedName("CustomerPostalCode")
  private String customerPostalCode;
  @SerializedName("CustomerStreet")
  private String customerStreet;
  private String invoiceNo;
  private String invoiceStatus;
}
