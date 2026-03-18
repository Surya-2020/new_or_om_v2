package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.entity.CesarData;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class}, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CesarReplicationDataMapper extends Mappable<CesarData, OrderReplication> {

  CesarReplicationDataMapper INSTANCE = Mappers.getMapper(CesarReplicationDataMapper.class);

  @Mapping(target = "commissionNumber", source = "orderInfo.commissionNumber")
  @Mapping(target = "customerOrderNumber", source = "orderInfo.customerOrderNumber")
  @Mapping(target = "primaryStatus", source = "orderInfo.primaryStatus")
  @Mapping(target = "idrIndicator", source = "orderInfo.idrIndicator")
  CesarData toModel(OrderReplication source);
}
