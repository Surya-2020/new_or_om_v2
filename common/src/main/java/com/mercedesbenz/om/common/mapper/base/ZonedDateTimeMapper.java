package com.mercedesbenz.om.common.mapper.base;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.time.ZonedDateTime;
import java.util.Objects;

@Mapper
public abstract class ZonedDateTimeMapper {

    public static final ZonedDateTimeMapper INSTANCE = Mappers.getMapper(ZonedDateTimeMapper.class);

    public String toDto(ZonedDateTime zdt) {
        if (Objects.nonNull(zdt)) {
            return zdt.toOffsetDateTime()
                    .toString();
        }
        return null;
    }
}
