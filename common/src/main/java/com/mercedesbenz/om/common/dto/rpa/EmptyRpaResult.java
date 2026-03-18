package com.mercedesbenz.om.common.dto.rpa;

import static com.mercedesbenz.om.common.util.OmConstants.RPA_NAME;

import com.mercedesbenz.om.common.entity.Order;
import java.time.Instant;

public record EmptyRpaResult() implements RpaResult {

  @Override
  public void update(Order order) {
    order.setCreatedInAfab(Boolean.TRUE);
    order.setLastModifiedBy(RPA_NAME);
    order.setTransferTimestamp(Instant.now());
  }

}
