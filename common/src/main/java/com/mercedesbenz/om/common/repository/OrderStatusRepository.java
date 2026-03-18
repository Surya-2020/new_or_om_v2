package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderStatusRepository extends JpaRepository<OrderStatus, Long> {

  Optional<OrderStatus> findByState(StatusState status);

  OrderStatus findFirstByStateInOrderByLevelDescPriorityAsc(Collection<StatusState> statusStates);

    List<OrderStatus> findByStateIn(List<StatusState> orderStates);
}
