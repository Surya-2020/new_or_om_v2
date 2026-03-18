package com.mercedesbenz.om.common.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.entity.json.MonthlyPlannedVolume;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class VehicleRequestDto {

  private String baumuster;
  private String nst;
  private String customerModelName;
  private String salesReferenceName;
  private int holdingPeriod = 0;
  private Double netPrice;
  private String color;
  private int annualPlannedVolumes = 0;
  private String vehicleClass;
  private String vehicleBody;
  private long masterDataId;
  private List<MonthlyPlannedVolume> monthlyPlannedVolumes;
  private String currency;
}
