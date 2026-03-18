package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.FrameContractDto;
import com.mercedesbenz.om.common.dto.FrameContractOverviewDto;
import com.mercedesbenz.om.common.entity.FrameContract;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.time.ZonedDateTime;
import java.util.List;

@Mapper(uses = {ZonedDateTime.class})
public interface FrameContractMapper extends Mappable<FrameContract, FrameContractDto> {

    FrameContractMapper INSTANCE = Mappers.getMapper(FrameContractMapper.class);

    @Mapping(target = "brand", source = "brand")
    FrameContract toModel(FrameContractDto source);

    List<FrameContract> toModel(List<FrameContractDto> sources);

    @Mapping(target = "brand", source = "brand")
    FrameContractDto toDto(FrameContract source);

    FrameContractOverviewDto toOverview(FrameContract source);

    List<FrameContractDto> toDto(List<FrameContract> sources);
}
