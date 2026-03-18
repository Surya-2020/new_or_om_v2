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
public class TranspSecData193 {

  @SerializedName("TransportationSectionID")
  private String transportationSectionID;
  @SerializedName("ReleaseDateFlag")
  private String releaseDateFlag;
  @SerializedName("ReleaseDate")
  private String releaseDate;
  @SerializedName("TransportStartLocation")
  private String transportStartLocation;
  @SerializedName("TransportDestination")
  private String transportDestination;
  @SerializedName("DispositionDurationWorkingDays")
  private String dispositionDurationWorkingDays;
  @SerializedName("TransportationDurationWorkingDays")
  private String transportationDurationWorkingDays;
  @SerializedName("QAReleaseFlag")
  private String qAReleaseFlag;
  private String tkzDeliveryId;
}
