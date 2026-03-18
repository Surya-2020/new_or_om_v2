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
public class HilfsDetailsCode {
    private String mbHilfsCode;
    private String mbHilfsCodeDescription;
    private String bwfpsHilfscode;
    private String bwfpsCodeDescription;
    private PriceDto price;
    private List<String> omittedCodes;
}