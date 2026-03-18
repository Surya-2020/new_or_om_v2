package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;

public interface OrderStatusService {

  Page<OrderStatus> all();

  OrderStatus findById(long id);

  void deleteOrUndoByIds(List<Long> ids, boolean active);

  OrderStatus create(OrderStatus dto);

  OrderStatus update(long id, OrderStatus dto);

  List<OrderStatus> createOrUpdate(List<OrderStatus> orderOriginators);

  OrderStatus findStatusByState(StatusState status);

  OrderStatus determineStatus(Order order);

  Map<StatusState, OrderStatus> findStatusesByStates(List<StatusState> orderStates);
}
