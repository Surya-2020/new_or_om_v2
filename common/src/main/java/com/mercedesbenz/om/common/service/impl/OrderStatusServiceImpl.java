package com.mercedesbenz.om.common.service.impl;

import static java.util.Objects.nonNull;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.order.status.OrderStatusStatesDeterminer;
import com.mercedesbenz.om.common.order.status.TransferPathProvider;
import com.mercedesbenz.om.common.repository.OrderStatusRepository;
import com.mercedesbenz.om.common.service.OrderStatusService;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public record OrderStatusServiceImpl(OrderStatusRepository repository,
                                     TransferPathProvider transferPathProvider) implements
    OrderStatusService {

  private static final String COMMA_DELIMITER = ",";

  @Override
  public Page<OrderStatus> all() {
    return repository.findAll(Pageable.unpaged());
  }

  @Override
  public OrderStatus findById(long id) {
    return repository.findById(id)
                     .orElseThrow(() -> new EntityNotFoundException(id));
  }

  @Override
  public void deleteOrUndoByIds(List<Long> ids, boolean active) {
    var models = repository.findAllById(ids);
    models.forEach(inm -> inm.setActive(active));
    repository.saveAll(models);
  }

  @Override
  public OrderStatus create(OrderStatus dl) {
    return repository.save(dl);
  }

  @Override
  public OrderStatus update(long id, OrderStatus model) {
    model.setId(findById(id).getId());
    return repository.save(model);
  }

  @Override
  public List<OrderStatus> createOrUpdate(List<OrderStatus> orderStatuses) {
    return repository.saveAll(orderStatuses);
  }

  @Override
  public OrderStatus findStatusByState(StatusState status) {
    log.info("findStatusByState method usage");
    return repository.findByState(status)
                     .orElseThrow(() -> new EntityNotFoundException(status.name()));
  }

  @Override
  public OrderStatus determineStatus(Order order) {
    OrderStatus preStatus = order.getStatus();
    List<StatusState> achievedStates = OrderStatusStatesDeterminer
        .determineAchievedStates(order, transferPathProvider);
    OrderStatus postStatus = repository
        .findFirstByStateInOrderByLevelDescPriorityAsc(achievedStates);
    log.info(
        "Order with commissionNumber={} go from {} to {} | achieved statuses: {}",
        order.getNumber(),
        mapPreStatusForLogging(preStatus),
        postStatus.getState(),
        prepareAchievedStatesForLogging(achievedStates)
    );
    return postStatus;
  }

  private static String prepareAchievedStatesForLogging(List<StatusState> achievedStates) {
    return achievedStates.stream()
                         .map(StatusState::name)
                         .collect(Collectors.joining(COMMA_DELIMITER));
  }

  private static String mapPreStatusForLogging(OrderStatus preStatus) {
    return nonNull(preStatus)
        ? preStatus.getState()
                   .toString()
        : "NONE";
  }

  @Override
  public Map<StatusState, OrderStatus> findStatusesByStates(List<StatusState> orderStates) {
    List<OrderStatus> statuses = repository.findByStateIn(orderStates);
    Map<StatusState, OrderStatus> statusMap = statuses.stream()
            .collect(Collectors.toMap(OrderStatus::getState, Function.identity()));
    for (StatusState state : orderStates) {
      if (!statusMap.containsKey(state)) {
        throw new EntityNotFoundException(state.name());
      }
    }
    return statusMap;
  }

}

