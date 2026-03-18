package com.mercedesbenz.om.common.order.status;

import com.mercedesbenz.om.common.entity.Order;

@FunctionalInterface
public interface StatusCondition {

  boolean check(Order order);
}
