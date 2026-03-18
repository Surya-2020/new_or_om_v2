package com.mercedesbenz.om.common.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class OptionalDetailsCode {
    private String mbOptionalCode;
    private String mbOptionalCodeType;
    private String mbCodeDescription;
    private String bwfpsCode;
    private String bwfpsCodeDescription;
    private PriceDto optionListPrice;
    private List<String> omittedCodes;
}
