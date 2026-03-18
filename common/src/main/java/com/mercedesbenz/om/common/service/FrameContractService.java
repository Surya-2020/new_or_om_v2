package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.FrameContractCreateRequest;
import com.mercedesbenz.om.common.entity.FrameContract;
import org.springframework.data.domain.Page;

import java.util.List;

public interface FrameContractService {

    Page<FrameContract> all(long brandId, int page, int pageSize);

    FrameContract findById(long id);

    void deleteOrUndoByIds(List<Long> ids, boolean active);

    FrameContract create(FrameContract source);

    FrameContract update(long id, FrameContract source);

    long createOrUpdate(FrameContractCreateRequest request);

    List<FrameContract> search(long brandId, String query, boolean active);

    List<FrameContract> findAllByYearAndBrandId(int year, long brandId);
}
