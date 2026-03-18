package com.mercedesbenz.om.common.order.transfer;

public record VanBdiOrderId(Long value) {

  public String mapToMessageKey() {
    return "OR" + String.format("%010d", value);
  }
}
