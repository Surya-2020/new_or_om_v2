package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.OrderOriginator;
import org.springframework.data.domain.Page;

import java.util.List;

public interface OrderOriginatorService {
    Page<OrderOriginator> all();

    OrderOriginator findById(long id);

    void deleteOrUndoByIds(List<Long> ids, boolean active);

    OrderOriginator create(OrderOriginator dto);

    OrderOriginator update(long id, OrderOriginator dto);

    List<OrderOriginator> createOrUpdate(List<OrderOriginator> orderOriginators);

    OrderOriginator findByCode(String code);
}
