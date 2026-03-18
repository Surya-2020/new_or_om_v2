package com.mercedesbenz.om.common.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IdSetResponseDto {

  private List<Long> ids;
  private String fileType;
  private String referenceDate;

}
