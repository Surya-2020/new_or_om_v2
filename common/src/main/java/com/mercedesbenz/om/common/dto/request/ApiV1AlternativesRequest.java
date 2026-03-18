package com.mercedesbenz.om.common.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.swagger.dto.alternatives.request.SelectableOptionCodeDtoAL;
import com.mercedesbenz.om.common.swagger.dto.alternatives.request.VehicleConfigurationAL;
import com.mercedesbenz.om.common.swagger.dto.alternatives.request.VehicleContractsAL;
import com.mercedesbenz.om.common.util.OmConstants;
import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiV1AlternativesRequest {

  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Determines the portfolioId of master data", example = "100360")
  private Long portfolioId;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains data about the sales contract conditions", implementation = VehicleContractsAL.class)
  private VehicleContracts vehicleContracts;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains the characteristics of the ordered vehicle", implementation = VehicleConfigurationAL.class)
  private VehicleConfiguration vehicleConfiguration;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains codes to be added to configuration", implementation = SelectableOptionCodeDtoAL.class)
  private List<SelectableOptionCodeDto> addedCodes;
  @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "Determines the consuming market. Default value is 080.", defaultValue = "080", example = "080", nullable = true)
  private String consumingMarket;

  @Data
  @SuperBuilder
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class VehicleContracts {

    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate requestedDeliveryDateFrom;
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class VehicleConfiguration {

    private List<VehicleConfigurationEquipmentDto> vehicleConfigurationEquipments;
  }
}
