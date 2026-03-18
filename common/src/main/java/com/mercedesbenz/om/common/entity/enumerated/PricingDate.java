package com.mercedesbenz.om.common.entity.enumerated;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PricingDate {
  ORDER_DATE("Order Date"),
  REQUESTED_DELIVERY_DATE("Requested Delivery Date");

  private final String date;
}
