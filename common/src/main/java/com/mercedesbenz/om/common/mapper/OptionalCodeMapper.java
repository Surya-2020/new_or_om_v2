package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.OptionalCodeDto;
import com.mercedesbenz.om.common.entity.OptionalCode;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface OptionalCodeMapper {

    OptionalCodeMapper INSTANCE = Mappers.getMapper(OptionalCodeMapper.class);

    @Mapping(target = "brand", source = "brand")
    OptionalCodeDto toDto(OptionalCode source);

    @Mapping(target = "brand", source = "brand")
    OptionalCode toModel(OptionalCodeDto source);
}
