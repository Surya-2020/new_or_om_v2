package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.entity.OrderOriginator;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.OrderOriginatorRepository;
import com.mercedesbenz.om.common.service.OrderOriginatorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public record OrderOriginatorServiceImpl(OrderOriginatorRepository repository) implements OrderOriginatorService {

    @Override
    public Page<OrderOriginator> all() {
        return repository.findAll(Pageable.unpaged());
    }

    @Override
    public OrderOriginator findById(long id) {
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
    public OrderOriginator create(OrderOriginator dl) {
        return repository.save(dl);
    }

    @Override
    public OrderOriginator update(long id, OrderOriginator model) {
        model.setId(findById(id).getId());
        return repository.save(model);
    }

    @Override
    public List<OrderOriginator> createOrUpdate(List<OrderOriginator> orderOriginators) {
        return repository.saveAll(orderOriginators);
    }

    @Override
    public OrderOriginator findByCode(String code) {
        return repository.findByCode(code);
    }
}

