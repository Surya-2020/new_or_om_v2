package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.entity.OrderRequestValidation;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.OrderRequestValidationRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.OrderRequestValidationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.DISABLED;

@Slf4j
@Service
public record OrderRequestValidationServiceImpl(OrderRequestValidationRepository repository,
                                                BrandService brandService) implements OrderRequestValidationService {

    @Override
    public List<OrderRequestValidation> all(long brandId, String query) {
        return repository.findAllByActiveEqualsAndBrandIdAndQuery(ACTIVE, brandId, query);
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        var orderRequestValidations = repository.findAllById(ids);
        orderRequestValidations.forEach(item -> item.setActive(DISABLED));
        repository.saveAll(orderRequestValidations);
    }

    @Override
    public OrderRequestValidation createOrUpdate(OrderRequestValidation orderRequestValidation) {
        orderRequestValidation.setBrand(brandService.findById(orderRequestValidation.getBrand().getId()));
        return repository.save(orderRequestValidation);
    }

    @Override
    public Long getTimeSpan(long brandId, String range) {
        return repository.findByRangeAndBrandIdAndActive(range, brandId, ACTIVE).stream()
                .filter(orv -> Objects.nonNull(orv.getRequestedDeliveryLeadTime()))
                .findFirst()
                .map(OrderRequestValidation::getRequestedDeliveryLeadTime)
                .orElse(0L);
    }

    @Override
    public Optional<OrderRequestValidation> findByRangeAndBrandIdAndActive(String range, long brandId, boolean active) {
        return repository.findByRangeAndBrandIdAndActive(range, brandId, active);
    }
}

