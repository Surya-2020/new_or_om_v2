package com.mercedesbenz.om.common.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import com.mercedesbenz.om.common.order.status.TransferPathProvider;
import com.mercedesbenz.om.common.repository.OrderStatusRepository;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderStatusServiceImplTest {

  @Mock
  private OrderStatusRepository repository;
  @Mock
  private TransferPathProvider transferPathProvider;
  @InjectMocks
  private OrderStatusServiceImpl service;
  @Captor
  private ArgumentCaptor<List<StatusState>> statusStatesCaptor;

  @ParameterizedTest
  @EnumSource(value = TransferPath.class)
  void should_determineStatus(TransferPath transferPath) {
    // given
    Brand brand = getBrand();
    Order order = getOrderWith(brand);
    when(transferPathProvider.getTransferPathFor(order)).thenReturn(transferPath);
    OrderStatus orderStatus = OrderStatus.builder()
                                         .build();
    when(repository.findFirstByStateInOrderByLevelDescPriorityAsc(anyList()))
        .thenReturn(orderStatus);

    // when
    OrderStatus result = service.determineStatus(order);

    // then
    assertEquals(orderStatus, result);
    verify(repository).findFirstByStateInOrderByLevelDescPriorityAsc(statusStatesCaptor.capture());
    assertThat(statusStatesCaptor.getValue())
        .containsExactly(StatusState.NEW_ORDER_REQUEST_RECEIVED);
  }

  private static Order getOrderWith(Brand brand) {
    return Order.builder()
                .brand(brand)
                .build();
  }

  private static Brand getBrand() {
    return Brand.builder()
                .build();
  }
}
