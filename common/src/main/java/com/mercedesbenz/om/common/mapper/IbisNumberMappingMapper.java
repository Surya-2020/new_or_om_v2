package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.IbisNumberMappingDto;
import com.mercedesbenz.om.common.entity.IbisNumberMapping;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface IbisNumberMappingMapper extends Mappable<IbisNumberMapping, IbisNumberMappingDto> {

    IbisNumberMappingMapper INSTANCE = Mappers.getMapper(IbisNumberMappingMapper.class);

    @Mapping(target = "brand", source = "brand")
    IbisNumberMapping toModel(IbisNumberMappingDto source);

    @Mapping(target = "brand", source = "brand")
    IbisNumberMappingDto toDto(IbisNumberMapping source);
}
