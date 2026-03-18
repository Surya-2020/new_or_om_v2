package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.cesar.OrderResponse;
import com.mercedesbenz.om.common.entity.CesarReplyData;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class}, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CesarResponseMapper extends Mappable<CesarReplyData, OrderResponse> {

  CesarResponseMapper INSTANCE = Mappers.getMapper(CesarResponseMapper.class);

  @Mapping(target = "commissionNumber", source = "orderInfo.commissionNumber")
  @Mapping(target = "customerOrderNumber", source = "orderInfo.customerOrderNumber")
  CesarReplyData toModel(OrderResponse source);

}
