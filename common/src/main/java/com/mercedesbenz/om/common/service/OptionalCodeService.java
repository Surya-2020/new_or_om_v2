package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.OptionalCodeDto;

import java.util.List;

public interface OptionalCodeService {
    List<OptionalCodeDto> all(long brandId, String query);

    OptionalCodeDto findById(long id);

    void deleteByIds(List<Long> ids);

    OptionalCodeDto create(OptionalCodeDto dto);

    OptionalCodeDto update(long id, OptionalCodeDto dto);

    List<OptionalCodeDto> createOrUpdate(List<OptionalCodeDto> dtos);

    List<OptionalCodeDto> findAll();

    List<OptionalCodeDto> findAllThatMatchBaumuster(String baumuster);
}
