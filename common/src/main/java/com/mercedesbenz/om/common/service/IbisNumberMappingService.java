package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.response.AssignResponse;
import com.mercedesbenz.om.common.entity.IbisNumberMapping;
import java.util.List;

public interface IbisNumberMappingService {

    List<IbisNumberMapping> all(long brandId);

    IbisNumberMapping findById(long id);

    void deleteByIds(List<Long> ids);

    IbisNumberMapping create(IbisNumberMapping source);

    IbisNumberMapping update(long id, IbisNumberMapping source);

    IbisNumberMapping findByBrandId(Long brandId);

    AssignResponse assign();
}
