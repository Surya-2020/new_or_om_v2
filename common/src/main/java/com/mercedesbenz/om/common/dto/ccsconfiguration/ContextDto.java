package com.mercedesbenz.om.common.dto.ccsconfiguration;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ContextDto {
    private MarketDto market;
    private String salesLevel;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate configurationDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate pricingDate;
}
