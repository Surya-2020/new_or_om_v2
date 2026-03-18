package com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransmissionDto {
    private String name;
    private String code;
    private String codeType;
    private String transmissionType;
    private String transmissionCategory;
}
