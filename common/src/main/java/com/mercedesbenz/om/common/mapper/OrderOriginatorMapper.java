package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.OrderOriginatorDto;
import com.mercedesbenz.om.common.entity.OrderOriginator;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface OrderOriginatorMapper extends Mappable<OrderOriginator, OrderOriginatorDto> {

    OrderOriginatorMapper INSTANCE = Mappers.getMapper(OrderOriginatorMapper.class);
}
