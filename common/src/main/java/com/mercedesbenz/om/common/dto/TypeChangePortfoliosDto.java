package com.mercedesbenz.om.common.dto;

import com.mercedesbenz.om.common.dto.response.ResultPage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class TypeChangePortfoliosDto {
    MasterDataOverviewDto currentPortfolio;
    ResultPage<MasterDataOverviewDto> typeChangePortfolios;
}
