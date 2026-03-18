package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.DeliveryLocationDto;
import com.mercedesbenz.om.common.dto.OrderDeliveryLocation;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface DeliveryLocationMapper extends Mappable<DeliveryLocation, DeliveryLocationDto> {

    DeliveryLocationMapper INSTANCE = Mappers.getMapper(DeliveryLocationMapper.class);

    @Mapping(target = "brand", source = "brand")
    DeliveryLocation toModel(DeliveryLocationDto source);

    @Mapping(target = "brand", source = "brand")
    List<DeliveryLocation> toModel(List<DeliveryLocationDto> sources);

    @Mapping(target = "brand", source = "brand")
    DeliveryLocationDto toDto(DeliveryLocation source);

    @Mapping(target = "brand", source = "brand")
    List<DeliveryLocationDto> toDto(List<DeliveryLocation> sources);

    OrderDeliveryLocation toOrderDeliveryLocation(DeliveryLocation source);
}
