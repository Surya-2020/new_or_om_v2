package com.mercedesbenz.om.common.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MasterDataType {
  SALES_TYPES(1),
  TEMPLATES(2);

  private final int typeId;
}
