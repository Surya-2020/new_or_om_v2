package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.entity.ZwangsVerbindung;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface ZwangsVerbindungMapper {

    ZwangsVerbindungMapper INSTANCE = Mappers.getMapper(ZwangsVerbindungMapper.class);

    @Mapping(target = "brand", source = "brand")
    @Mapping(target = "bodybuilderId", source = "abhId")
    ZwangsVerbindungDto toDto(ZwangsVerbindung source);

    @Mapping(target = "brand", source = "brand")
    @Mapping(target = "abhId", source = "bodybuilderId")
    ZwangsVerbindung toModel(ZwangsVerbindungDto source);
}



