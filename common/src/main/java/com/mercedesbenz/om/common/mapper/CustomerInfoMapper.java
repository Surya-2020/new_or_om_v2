package com.mercedesbenz.om.common.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.mercedesbenz.om.common.dto.CustomerInfoDto;
import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;

@Mapper(uses = { ZonedDateTimeMapper.class })
public interface CustomerInfoMapper extends Mappable<CustomerInfo, CustomerInfoDto> {
	
	CustomerInfoMapper INSTANCE = Mappers.getMapper(CustomerInfoMapper.class);

	@Mapping(target = "brand", source = "brand")
	CustomerInfo toModel(CustomerInfoDto source);

	@Mapping(target = "brand", source = "brand")
	CustomerInfoDto toDto(CustomerInfo source);

}
