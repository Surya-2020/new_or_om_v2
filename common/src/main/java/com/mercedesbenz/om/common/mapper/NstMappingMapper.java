package com.mercedesbenz.om.common.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.mercedesbenz.om.common.dto.NstMappingDto;
import com.mercedesbenz.om.common.entity.NstMapping;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface NstMappingMapper extends Mappable<NstMapping, NstMappingDto> {

    NstMappingMapper INSTANCE = Mappers.getMapper(NstMappingMapper.class);

    @Mapping(target = "brand", source = "brand")
    NstMappingDto toDto(NstMapping source);

    @Mapping(target = "brand", source = "brand")
    NstMapping toModel(NstMappingDto source);

}
