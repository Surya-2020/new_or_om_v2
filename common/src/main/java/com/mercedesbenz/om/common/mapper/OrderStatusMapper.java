package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.OrderStatusDto;
import com.mercedesbenz.om.common.dto.response.OrderStatusResponse;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface OrderStatusMapper extends Mappable<OrderStatus, OrderStatusDto> {

    OrderStatusMapper INSTANCE = Mappers.getMapper(OrderStatusMapper.class);

    OrderStatusResponse toResponseDto(OrderStatus source);
}
