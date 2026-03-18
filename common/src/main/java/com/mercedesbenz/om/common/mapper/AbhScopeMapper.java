package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.AbhScopeDto;
import com.mercedesbenz.om.common.entity.AbhScope;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface AbhScopeMapper extends Mappable<AbhScope, AbhScopeDto> {

    AbhScopeMapper INSTANCE = Mappers.getMapper(AbhScopeMapper.class);

}
