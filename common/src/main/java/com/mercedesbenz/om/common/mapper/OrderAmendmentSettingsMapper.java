package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.OrderAmendmentSettingsDto;
import com.mercedesbenz.om.common.dto.OrderTransmissionDto;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(uses = { ZonedDateTimeMapper.class })
public interface OrderAmendmentSettingsMapper extends Mappable<OrderAmendmentSettings, OrderAmendmentSettingsDto> {
	
	OrderAmendmentSettingsMapper INSTANCE = Mappers.getMapper(OrderAmendmentSettingsMapper.class);

}
