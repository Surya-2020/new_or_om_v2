package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.CountryDto;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface CountryMapper extends Mappable<Country, CountryDto> {

    CountryMapper INSTANCE = Mappers.getMapper(CountryMapper.class);
}
