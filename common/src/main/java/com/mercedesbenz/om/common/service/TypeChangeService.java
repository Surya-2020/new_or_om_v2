package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.AbhScopeDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.request.AbhDetailsRequest;
import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.entity.AbhScope;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import org.springframework.data.domain.Page;

import java.util.List;

public interface TypeChangeService {

    Page<MasterData> getTypeChangePortfolios(MasterData portfolio, long brandId, MasterDataType masterDataType, boolean active, PageableRequest pageableRequest);

    List<String> getTypeChangeFilters(long portfolioId, String columnName, MasterDataType masterDataType, boolean active, long brandId);
}
