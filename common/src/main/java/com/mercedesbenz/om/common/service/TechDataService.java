package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.PortfolioModelDto;
import com.mercedesbenz.om.common.dto.TechDataDetailsDto;

import java.util.List;

public interface TechDataService {

    TechDataDetailsDto getTechDataDetailsById(Long id, String query);

    List<PortfolioModelDto> getPortfolioModels(Long brandId);

    TechDataDetailsDto edit(long id, TechDataDetailsDto dto);
}
