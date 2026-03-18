package com.mercedesbenz.om.common.mapper.base;

import com.mercedesbenz.om.common.dto.PriceDto;
import com.mercedesbenz.om.common.util.OmConstants;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.Objects;

@Mapper
public abstract class PriceMapper {

    public static final PriceMapper INSTANCE = Mappers.getMapper(PriceMapper.class);

    public PriceDto toDto(Double price) {
        if (Objects.isNull(price)) {
            price = OmConstants.ZERO;
        }
        return PriceDto.builder()
                .amount(price)
                .unit(OmConstants.DEFAULT_CURRENCY)
                .build();
    }
}
