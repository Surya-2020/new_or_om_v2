package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.ConfigurationDto;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface ConfigurationMapper extends Mappable<Configuration, ConfigurationDto> {

    ConfigurationMapper INSTANCE = Mappers.getMapper(ConfigurationMapper.class);

    @Mapping(target = "options", source = "options")
    Configuration toModel(ConfigurationDto source);

    @Mapping(target = "options", source = "options")
    List<Configuration> toModel(List<ConfigurationDto> sources);

    @Mapping(target = "options", source = "options")
    ConfigurationDto toDto(Configuration source);

    @Mapping(target = "options", source = "options")
    List<ConfigurationDto> toDto(List<Configuration> sources);
}
