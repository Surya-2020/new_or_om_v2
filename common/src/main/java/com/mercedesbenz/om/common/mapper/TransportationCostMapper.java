package com.mercedesbenz.om.common.mapper;

import java.time.ZonedDateTime;
import static com.mercedesbenz.om.common.util.PriceUtils.formatToGerman;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.mercedesbenz.om.common.dto.TransportationCostDto;
import com.mercedesbenz.om.common.entity.TransportationCost;
import com.mercedesbenz.om.common.mapper.base.Mappable;

@Mapper(uses = { ZonedDateTime.class })
public interface TransportationCostMapper extends Mappable<TransportationCost, TransportationCostDto> {

	TransportationCostMapper INSTANCE = Mappers.getMapper(TransportationCostMapper.class);

	@Mapping(target = "brand", source = "brand")
	@Mapping(target = "transportationCostFormatted", expression = "java(getFormattedPrice(source))")
	TransportationCostDto toDto(TransportationCost source);

	@Mapping(target = "brand", source = "brand")
	@Mapping(target = "transportationCostFormatted", expression = "java(getFormattedPriceDto(source))")
	TransportationCost toModel(TransportationCostDto source);
	
	
	default String getFormattedPrice(TransportationCost source) {		
		return formatToGerman(source.getTransportationCost());
	}
	
	default String getFormattedPriceDto(TransportationCostDto dto) {		
		return formatToGerman(dto.getTransportationCost());
	}
}
