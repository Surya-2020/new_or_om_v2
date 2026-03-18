package com.mercedesbenz.om.common.order.status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import org.junit.jupiter.api.Test;

class OrderWithTransferPathTest {

  @Test
  void should_getTransferPath() {
    // given
    Order order = mock(Order.class);
    TransferPathProvider transferPathProvider = mock(TransferPathProvider.class);
    TransferPath transferPath = mock(TransferPath.class);
    OrderWithTransferPath orderWithTransferPath = new OrderWithTransferPath(order,
        transferPathProvider);
    when(transferPathProvider.getTransferPathFor(order)).thenReturn(transferPath);

    // when
    TransferPath result = orderWithTransferPath.getTransferPath();

    // then
    assertEquals(transferPath, result);
    verify(transferPathProvider).getTransferPathFor(order);
  }
}
