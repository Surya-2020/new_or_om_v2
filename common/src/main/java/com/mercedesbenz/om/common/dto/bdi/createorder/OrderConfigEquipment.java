package com.mercedesbenz.om.common.dto.bdi.createorder;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderConfigEquipment {

  private String code;
  private String codeType;
}
