package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.CustomerInfoDto;
import com.mercedesbenz.om.common.dto.OrderTransmissionDto;
import com.mercedesbenz.om.common.dto.OrderingInfoSettingsDto;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(uses = { ZonedDateTimeMapper.class })
public interface OrderInfoSettingsMapper extends Mappable<BrandAdditionalOrderInfo, OrderTransmissionDto> {
	
	OrderInfoSettingsMapper INSTANCE = Mappers.getMapper(OrderInfoSettingsMapper.class);

	@Mapping(source = "orderTransmission", target = "orderTransmission")
	@Mapping(source = "orderTransmission.country", target = "orderTransmission.country")
	@Mapping(source = "orderTransmission.bbUse", target = "orderTransmission.bbUse")
	@Mapping(source = "orderTransmission.stockCode", target = "orderTransmission.stockCode")
	@Mapping(source = "orderTransmission.indicationOfDeliveryDate", target = "orderTransmission.indicationOfDeliveryDate")
	@Mapping(source = "orderTransmission.registrationCertControl", target = "orderTransmission.registrationCertControl")
	BrandAdditionalOrderInfo toModel(OrderTransmissionDto orderTransmissionDto);

}
