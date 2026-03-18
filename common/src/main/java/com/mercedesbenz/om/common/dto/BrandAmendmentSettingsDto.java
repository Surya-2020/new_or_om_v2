package com.mercedesbenz.om.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class BrandAmendmentSettingsDto {
    private Boolean configChangeEnabled;
    private Boolean customerInfoChangeEnabled;
    private Boolean typeChangeEnabled;
    private Boolean amendmentEnabled;
}
