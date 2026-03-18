package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PortfolioOptionalCodesDto {
    private long id;
    private String portfolioModelName;
    private String baumuster;
    private String validFrom;
    private String validTo;
    private List<String> typeRestrictions;
    private String typeRestrictionsString;
    private List<String> added;
    private List<String> removed;
    private List<SelectableOptionCodeDto> addedCodesObjects;
    private List<SelectableOptionCodeDto> removedCodesObjects;
}
