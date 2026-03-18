package com.mercedesbenz.om.common.dto.ccsconfiguration;

import static com.mercedesbenz.om.common.util.OmConstants.OPTION_CODE_TO_IGNORE;
import static java.util.Objects.isNull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SelectableOptionCodeDto {

  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Unique identifier for the component.", example = "0-JH6")
  private String id;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Sort order of the component within the list.", example = "0")
  private Integer componentSortId;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Code Type of the component", example = "0")
  private String codeType;
  @Hidden
  private String legacyCodeType;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Code associated with the component", example = "JH6")
  private String code;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Name of the component", example = "Pre-install. com. module for dig. services (LTE)")
  private String name;
  @Hidden
  private String description;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Type of the component", example = "SPECIAL_EQUIPMENT")
  private String componentType;
  @Hidden
  private WeightDto weight;
  @Hidden
  private String secondLevelCategoryName;
  @Hidden
  private Integer secondLevelCategorySortId;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Pricing information including price, net price, and currency.")
  private PriceInformationDto priceInformation;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "true/false", description = "Indicates whether the component is a standard feature.", example = "false")
  private Boolean standard;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "true/false", description = "Indicates whether the component is selected in this configuration", example = "true")
  private Boolean selected;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "true/false", description = "Indicates whether the component is fixed or not.", example = "false")
  private Boolean fixed;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "true/false", description = "Indicates whether the component is hidden or not.", example = "false")
  private Boolean hidden;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "true/false", description = "Indicates if the component is a pseudo code.", example = "false")
  private Boolean pseudoCode;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "true/false", description = "Indicates if the component is rebatable", example = "false")
  private Boolean rebatable;
  @Hidden
  private String ralColorCode;
  @Hidden
  private String salesReference;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "true/false", defaultValue = "false", description = "Indicates if the component is locked. Default value is false.", example = "false")
  private Boolean locked = false;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "true/false", defaultValue = "true", description = "Indicates if the component is valid. Default value is true.", example = "true")
  private Boolean valid = true;
  @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "true/false", defaultValue = "true", description = "Indicates if the component is existing. Default value is true.", example = "true")
  private Boolean existing = true;

  @JsonIgnore
  public boolean isHealing() {
    return (isNull(this.hidden) || !this.hidden) &&
           !OPTION_CODE_TO_IGNORE.equals(codeType);
  }
}
