package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.DateUtils.isBetween;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.BWFPS;
import static com.mercedesbenz.om.common.util.OmConstants.DISABLED;

import com.mercedesbenz.om.common.dto.response.AssignResponse;
import com.mercedesbenz.om.common.entity.IbisNumberMapping;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.Color;
import com.mercedesbenz.om.common.exception.EditIbisMaxVehicleNumberException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.exception.IbisNumberExistsException;
import com.mercedesbenz.om.common.repository.IbisNumberMappingRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.IbisNumberMappingService;
import com.mercedesbenz.om.common.util.OmConstants;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class IbisNumberMappingServiceImpl implements IbisNumberMappingService {

    private final BrandService brandService;
    private final IbisNumberMappingRepository repository;
    private final OrderRepository orderRepository;

    @Override
    public List<IbisNumberMapping> all(long brandId) {
        return repository.findAllByActiveEqualsAndBrandId(ACTIVE, brandId);
    }

    @Override
    public IbisNumberMapping findById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(id));
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        var ibisNumberMappingList = repository.findAllById(ids);
        ibisNumberMappingList.forEach(fc -> fc.setActive(DISABLED));
        repository.saveAll(ibisNumberMappingList);
    }

    @Override
    public IbisNumberMapping create(IbisNumberMapping source) {
        validateUniqueIbisNumber(source);
        source.setVehiclesLeft(source.getMaximumVehicleLimit());
        source.setBrand(brandService.findById(source.getBrand().getId()));
        return repository.save(source);
    }

    @Override
    public IbisNumberMapping update(long id, IbisNumberMapping updatedMapping) {
        var existingMapping = findById(id);
        updatedMapping.setId(existingMapping.getId());
        ensureMaxVehicleLimitNotDecreased(updatedMapping, existingMapping);

        if (existingMapping.getMaximumVehicleLimit() < updatedMapping.getMaximumVehicleLimit()) {
            var limitIncrease = updatedMapping.getMaximumVehicleLimit() - existingMapping.getMaximumVehicleLimit();
            existingMapping.setMaximumVehicleLimit(updatedMapping.getMaximumVehicleLimit());
            existingMapping.setVehiclesLeft(existingMapping.getVehiclesLeft() + limitIncrease);
            existingMapping.setBrand(brandService.findById(updatedMapping.getBrand().getId())); 
            return repository.save(existingMapping);
        }

        return existingMapping;
    }

    @Override
    public IbisNumberMapping findByBrandId(Long brandId) {
        return repository.findAllByActiveEqualsAndBrandId(ACTIVE, brandId).stream()
                .findFirst()
                .orElseThrow(EntityNotFoundException::new);
    }

    @Transactional
    @Override
    public AssignResponse assign() {
        var orders = orderRepository.findAllByIbisNumberMappingCriteria(OmConstants.BWFPS, ACTIVE, Color.RED);
        log.info("IbisNumberMappingService :: Assign :: order count : "+orders.size());
        if(orders.isEmpty()) {
        	return new AssignResponse("No orders were found for the assignment within the validity period of the current Ibis number");
        }
        var ibisEntries = repository.findAllAvailableByBrand(ACTIVE, BWFPS);
        
        var duplicateEntries = identifyDuplicateModelEntries(ibisEntries);
        log.info("IbisNumberMappingService :: Assign :: duplicate entries  count : "+duplicateEntries.size());
        var ibisEntriesMap = new HashMap<String, Queue<IbisNumberMapping>>();
        ibisEntries.forEach(ibisEntry -> ibisEntriesMap.computeIfAbsent(ibisEntry.getPortfolioModelName(), k -> new LinkedList<>()).add(ibisEntry));

        var modifiedOrders = new HashSet<Order>();
        var modifiedIbisEntries = new HashSet<IbisNumberMapping>();

        orders.forEach(order -> {
            var availableIbisForModel = ibisEntriesMap.getOrDefault(order.getCustomerModelName(), new LinkedList<>());
            var ibisEntry = availableIbisForModel.peek();
            while (ibisEntry != null && !isMatchingIbisEntry(order, ibisEntry)) {
                availableIbisForModel.poll();
                ibisEntry = availableIbisForModel.peek();
            }

            if (ibisEntry != null && ibisEntry.getVehiclesLeft() > 0) {
                order.setIbisNumber(ibisEntry.getIbisNumber());
                ibisEntry.decrementVehiclesLeft();
                modifiedOrders.add(order);
                modifiedIbisEntries.add(ibisEntry);

                if (ibisEntry.getVehiclesLeft() == 0) {
                    availableIbisForModel.poll();
                }
            }
        });

        if (!modifiedOrders.isEmpty()) {
            orderRepository.saveAll(modifiedOrders);
        }
        if (!modifiedIbisEntries.isEmpty()) {
            repository.saveAll(modifiedIbisEntries);
        }
        if(!(duplicateEntries.isEmpty())) {
        	return new AssignResponse("Ibis number will be assigned in sequence order.");
        }
       return new AssignResponse("Assignment of Ibis Numbers is completed");
    }
    
	private List<IbisNumberMapping> identifyDuplicateModelEntries(List<IbisNumberMapping> ibisEntries) {
		return ibisEntries.stream().filter(entry -> ibisEntries.stream()
				.anyMatch(other -> other != entry && other.getPortfolioModelName().equals(entry.getPortfolioModelName())
						&& ((isBetween(other.getValidFrom(), entry.getValidFrom(), entry.getValidTo())
						|| 	 isBetween(other.getValidTo(), entry.getValidFrom(), entry.getValidTo()))
						|| (other.getValidFrom().equals(entry.getValidFrom())
						&&  other.getValidTo().equals(entry.getValidTo())))))
				.toList();
	}

    private void validateUniqueIbisNumber(IbisNumberMapping source) {
        repository.findByIbisNumber(source.getIbisNumber())
                .ifPresent(foundMapping -> {
                    throw new IbisNumberExistsException(source.getIbisNumber());
                });
    }

    private boolean isMatchingIbisEntry(Order order, IbisNumberMapping ibisEntry) {
        return isBetween(order.getCreatedDate().toLocalDate(), ibisEntry.getValidFrom(), ibisEntry.getValidTo())
                && order.getCustomerModelName().equals(ibisEntry.getPortfolioModelName());
    }

    private void ensureMaxVehicleLimitNotDecreased(IbisNumberMapping updatedMapping, IbisNumberMapping existingMapping) {
        if (existingMapping.getMaximumVehicleLimit() > updatedMapping.getMaximumVehicleLimit()) {
            throw new EditIbisMaxVehicleNumberException();
        }
    }

}

