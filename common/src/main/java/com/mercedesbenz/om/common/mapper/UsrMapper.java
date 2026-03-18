package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.UsrDto;
import com.mercedesbenz.om.common.entity.Usr;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface UsrMapper extends Mappable<Usr, UsrDto> {

    UsrMapper INSTANCE = Mappers.getMapper(UsrMapper.class);
}
