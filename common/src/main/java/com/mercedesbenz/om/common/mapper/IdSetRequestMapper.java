package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.IdSetResponseDto;
import com.mercedesbenz.om.common.util.OmConstants;
import java.time.LocalDate;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;


@Mapper
public interface IdSetRequestMapper {

  IdSetRequestMapper INSTANCE = Mappers.getMapper(IdSetRequestMapper.class);

  @SuppressWarnings("static-access")
  default IdSetResponseDto mapIdsToResponse(List<Long> ids) {
    return new IdSetResponseDto().builder()
                                 .ids(ids)
                                 .fileType(OmConstants.BLANK)
                                 .referenceDate(LocalDate.now()
                                                         .toString())
                                 .build();

  }

}
