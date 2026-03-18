package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.SessionDto;
import com.mercedesbenz.om.common.entity.Session;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface SessionMapper extends Mappable<Session, SessionDto> {

    SessionMapper INSTANCE = Mappers.getMapper(SessionMapper.class);

    @Mapping(target = "targetCountry", source = "targetCountry")
    @Mapping(target = "options", source = "options")
    @Mapping(target = "deltaWeight", source = "deltaWeight")
    @Mapping(target = "user", source = "user")
    @Mapping(target = "masterData", ignore = true)
    Session toModel(SessionDto source);

    @Mapping(target = "targetCountry", source = "targetCountry")
    @Mapping(target = "options", source = "options")
    @Mapping(target = "deltaWeight", source = "deltaWeight")
    @Mapping(target = "user", source = "user")
    @Mapping(target = "masterData", ignore = true)
    SessionDto toDto(Session source);

    @Mapping(target = "targetCountry", source = "targetCountry")
    @Mapping(target = "options", source = "options")
    @Mapping(target = "deltaWeight", source = "deltaWeight")
    @Mapping(target = "user", source = "user")
    @Mapping(target = "masterData", ignore = true)
    List<SessionDto> toDto(List<Session> source);

    @Mapping(target = "targetCountry", source = "targetCountry")
    @Mapping(target = "options", source = "options")
    @Mapping(target = "deltaWeight", source = "deltaWeight")
    @Mapping(target = "user", source = "user")
    @Mapping(target = "masterData", ignore = true)
    List<Session> toModel(List<SessionDto> source);
}
