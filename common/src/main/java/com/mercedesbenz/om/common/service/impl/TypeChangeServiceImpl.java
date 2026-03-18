package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.repository.MasterDataRepository;
import com.mercedesbenz.om.common.service.*;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TypeChangeServiceImpl implements TypeChangeService {

    private final MasterDataRepository masterDataRepository;
    private final MasterDataService masterDataService;
    private final OrderAmendmentSettingsService amendmentSettingsService;

    @Override
    public Page<MasterData> getTypeChangePortfolios(MasterData portfolio, long brandId, MasterDataType masterDataType, boolean active, PageableRequest pageableRequest) {
        OrderAmendmentSettings orderAmendmentSettings = amendmentSettingsService.getOrderAmendmentSettings(brandId);
        return masterDataRepository.getTypeChangePortfolios(portfolio, brandId, masterDataType, active, orderAmendmentSettings, pageableRequest);
    }

    @Override
    public List<String> getTypeChangeFilters(long portfolioId, String columnName, MasterDataType masterDataType, boolean active, long brandId) {
        MasterData portfolio = masterDataService.fetchPortfolioByPortfolioIdAndBrandId(portfolioId, brandId);
        OrderAmendmentSettings orderAmendmentSettings = amendmentSettingsService.getOrderAmendmentSettings(brandId);
        return masterDataRepository.getTypeChangeFilters(portfolio, columnName, masterDataType, active, brandId, orderAmendmentSettings);
    }

}
