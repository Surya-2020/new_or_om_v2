package com.mercedesbenz.om.common.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.entity.TransportationCost;
import com.mercedesbenz.om.common.exception.TransportationCostException;
import com.mercedesbenz.om.common.repository.TransportationCostRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.TransportationCostService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransportationCostServiceImpl implements TransportationCostService {

	private final TransportationCostRepository transportationCostRepository;
	private final BrandService brandService;

	@Override
	public List<TransportationCost> getAll(Long brandId) {
		return transportationCostRepository.findAllByBrand_IdAndActiveTrue(brandId);
	}

	@Override
	public List<Long> deleteByIds(List<Long> ids) {
		var transportationCost = transportationCostRepository.findAllById(ids);
		transportationCost.stream().forEach(tc -> tc.setActive(false));
		transportationCostRepository.saveAll(transportationCost);
		return ids;
	}

	@Override
	public TransportationCost create(TransportationCost transportationCost) {
		if (transportationCostRepository.existsByRangeAndActiveTrue(transportationCost.getRange())) {
			throw new TransportationCostException();
		}
		transportationCost.setBrand(brandService.findById(transportationCost.getBrand().getId()));
		return transportationCostRepository.save(transportationCost);
	}

	@Override
	public TransportationCost update(long id, TransportationCost transportationCost) {
		if (transportationCostRepository.existsByRangeAndActiveTrueAndIdNot(transportationCost.getRange(),id)) {
			throw new TransportationCostException();
		}
		var optionalTransportCost = transportationCostRepository.findById(id);
		if (optionalTransportCost.isPresent()) {			
			transportationCost.setId(optionalTransportCost.get().getId());
			transportationCost.setBrand(brandService.findById(transportationCost.getBrand().getId()));
			return transportationCostRepository.save(transportationCost);
		}
		return null;
	}
}
