package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.OrderRequestValidationDto;
import com.mercedesbenz.om.common.entity.OrderRequestValidation;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface OrderRequestValidationMapper extends Mappable<OrderRequestValidation, OrderRequestValidationDto> {

    OrderRequestValidationMapper INSTANCE = Mappers.getMapper(OrderRequestValidationMapper.class);

    @Mapping(target = "brand", source = "brand")
    OrderRequestValidationDto toDto(OrderRequestValidation source);

    @Mapping(target = "brand", source = "brand")
    OrderRequestValidation toModel(OrderRequestValidationDto source);
}
