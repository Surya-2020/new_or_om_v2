package com.mercedesbenz.om.common.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.mercedesbenz.om.common.util.OmConstants.YYYY_MM_DD;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class ApiV1AlternativesResponseElem {

  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Unique identifier for the vehicle configuration.", example = "en_DE-RM__42083313_R6A__0-502-804-B25-BA3-BB0-BB3-C0Z-C6L-CK4-CL1-CM0-E07-E1D-E3O-E4S-EC5-ES1-EW6-EY2-EY5-EY6-F2U-F4W-F61-F68-F73-FE3-FG1-FG5-FI9-FK3-FQ3-FR8-FX7-GK6-H00-H06-H20-H22-HZ0-I2G-I44-I5A-I5D-IC3-IG4-IK0-IK3-IL5-IM1-IU1-J10-J66-JA5-JB4-JH3-JK5-JP7-JQ1-JQ2-KA1-KL5-L12-LL1-MJ8-MS1-MT8-MW6-P2F-R2E-RD9-RM7-RY2-S34-SA4-SD1-SI1-SK5-SL1-SL3-T06-T17-T20-T70-T78-U77-V23-V55-V56-V57-VF9-VH4-W29-W46-W65-W78-X0R-X30-X5C-XC8-XC9-XD0-XE5-XE8-XF8-XQ1-XU1-XW9-XZ0-Y10-Y44-Z10-Z1M-Z3T-Z5B-ZZ7_2-1743_D-DUP0")
  private String vehicleId;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Identifier for the vehicle configuration, reflecting its components.", example = "0-502-804-B25-BA3-BB0-BB3-C0Z-C6L-CK4-CL1-CM0-E07-E1D-E3O-E4S-EC5-ES1-EW6-EY2-EY5-EY6-F2U-F4W-F61-F68-F73-FE3-FG1-FG5-FI9-FK3-FQ3-FR8-FX7-GK6-H00-H06-H20-H22-HZ0-I2G-I44-I5A-I5D-IC3-IG4-IK0-IK3-IL5-IM1-IU1-J10-J66-JA5-JB4-JH3-JK5-JP7-JQ1-JQ2-KA1-KL5-L12-LL1-MJ8-MS1-MT8-MW6-P2F-R2E-RD9-RM7-RY2-S34-SA4-SD1-SI1-SK5-SL1-SL3-T06-T17-T20-T70-T78-U77-V23-V55-V56-V57-VF9-VH4-W29-W46-W65-W78-X0R-X30-X5C-XC8-XC9-XD0-XE5-XE8-XF8-XQ1-XU1-XW9-XZ0-Y10-Y44-Z10-Z1M-Z3T-Z5B-ZZ7_2-1743_D-DUP0")
  private String configurationId;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contextual details about the configuration.")
  private Context context;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "List of additional components added to the configuration.")
  private List<SelectableOptionCodeDto> addedComponents;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "List of components removed from the configuration.")
  private List<SelectableOptionCodeDto> removedComponents;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "List of components updated in the configuration.")
  private List<SelectableOptionCodeDto> updatedComponents;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class Context {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = YYYY_MM_DD, format="date", description = "Date on which the configuration is valid, treated as UTC.", example = "2024-04-01")
    private String configurationDate;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = YYYY_MM_DD, format="date", description = "Date on which pricing is valid, treated as UTC.", example = "2024-04-01")
    private String pricingDate;
  }
}
