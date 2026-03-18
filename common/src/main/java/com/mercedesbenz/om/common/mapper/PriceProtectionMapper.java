package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.PriceProtectionDto;
import com.mercedesbenz.om.common.entity.PriceProtection;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface PriceProtectionMapper extends Mappable<PriceProtection, PriceProtectionDto> {

    PriceProtectionMapper INSTANCE = Mappers.getMapper(PriceProtectionMapper.class);

    @Mapping(target = "brand", source = "brand")
    PriceProtection toModel(PriceProtectionDto source);

    @Mapping(target = "brand", source = "brand")
    PriceProtectionDto toDto(PriceProtection source);
}
