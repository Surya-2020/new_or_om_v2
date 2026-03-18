package com.mercedesbenz.om.common.service.impl;

import java.util.List;
import java.util.Optional;

import static com.mercedesbenz.om.common.util.OmConstants.NST_MAPPING_DELETION_MSG;

import com.mercedesbenz.om.common.dto.response.AssignResponse;
import com.mercedesbenz.om.common.exception.ValidationException;
import com.mercedesbenz.om.common.service.MasterDataService;
import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.entity.NstMapping;
import com.mercedesbenz.om.common.exception.DuplicateValueException;
import com.mercedesbenz.om.common.repository.NstMappingRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.NstMappingService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public record NstMappingServiceImpl(NstMappingRepository repository, BrandService brandService, MasterDataService masterDataService)
		implements NstMappingService {

	@Override
	public List<NstMapping> all(long brandId) {
		return repository.findAllByBrandIdOrderById(brandId);
	}

	@Override
	public void createOrUpdate(NstMapping request) {
		log.info("Entering create or Update NST Mapping ");
		var portfolios = masterDataService.getActivePortfoliosForBaumuster(request.getBrand().getId(), request.getBaumuster());
		if(portfolios.isEmpty())
			throw new ValidationException("No available portfolio for the added Baumuster");
		Optional.ofNullable(request.getId())
		.flatMap(repository::findById)
		.map(existing -> update(request, existing))
		.orElseGet(() -> create(request));
	}

	private NstMapping create(NstMapping request) {
		log.info("Entered create NST Mapping ");
		var existingCount = repository.countAllByBaumusterAndRealAndDummyNst(request.getDummyNst(), request.getRealNst(), request.getBaumuster(),
				request.getBrand().getId());
		if (existingCount > 0) {
			log.error("Baumuster, Real NST and Dummy NST combination already exists. Count: {}", existingCount);
			throw new DuplicateValueException("Duplicate values found. Please provide unique values.");
		}
		var brand = brandService.findById(request.getBrand().getId());
		request.setBrand(brand);
		return repository.save(request);
	}

	private NstMapping update(NstMapping request, NstMapping existing) {
		log.info("Entered update NST Mapping ");
		var existingCount = repository.countAllByBaumusterAndRealAndDummyNstAndIdNotIn(request.getDummyNst(), request.getRealNst(), request.getBaumuster(),
				request.getBrand().getId(), request.getId());
		if (existingCount > 0) {
			log.error("Baumuster, Real NST and Dummy NST combination already exists. Count: {}", existingCount);
			throw new DuplicateValueException("Duplicate values found. Please provide unique values.");
		}
		return repository
				.save(existing.toBuilder()
						.realNst(request.getRealNst())
						.dummyNst(request.getDummyNst())
						.baumuster(request.getBaumuster())
						.build());
	}

	@Override
	public AssignResponse deleteByIds(List<Long> ids) {
		log.info("Entering delete NST Mapping");
		repository.deleteByIds(ids);
		return  new AssignResponse(NST_MAPPING_DELETION_MSG);
	}

	@Override
	public List<String> findAllByRealNstAndBaumuster(String nst, String baumster, long brandId) {
		return repository.findAllByRealNstAndBaumusterAndBrandId(nst, baumster, brandId);
	}

}
