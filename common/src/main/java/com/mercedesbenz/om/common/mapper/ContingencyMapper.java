package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.contingency.ContingencyDto;
import com.mercedesbenz.om.common.entity.ContingencyData;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface ContingencyMapper extends Mappable<ContingencyData, ContingencyDto> {

  ContingencyMapper INSTANCE = Mappers.getMapper(ContingencyMapper.class);
}
