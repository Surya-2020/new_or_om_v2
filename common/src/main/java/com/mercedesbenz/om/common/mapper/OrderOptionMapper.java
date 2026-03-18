package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderOptionMapper {

    OrderOptionMapper INSTANCE = Mappers.getMapper(OrderOptionMapper.class);

    VehicleConfigurationEquipmentDto fromCcsOption(SelectableOptionCodeDto source);
}
