package com.mercedesbenz.om.common.order.status;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;

record OrderWithTransferPath(Order order, TransferPathProvider transferPathProvider) {

  TransferPath getTransferPath() {
    return transferPathProvider.getTransferPathFor(order);
  }

}
