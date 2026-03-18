package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.dto.FrameContractCreateRequest;
import com.mercedesbenz.om.common.entity.FrameContract;
import com.mercedesbenz.om.common.exception.DuplicateValueException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.FrameContractRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.FrameContractService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;

@Slf4j
@Service
public record FrameContractServiceImpl(BrandService brandService,
                                       FrameContractRepository repository) implements FrameContractService {

    @Override
    public Page<FrameContract> all(long brandId, int page, int pageSize) {
        return repository.findAllByActiveAndBrandId(ACTIVE,
                brandId,
                PageRequest.of(page, pageSize, Sort.by(Sort.Direction.ASC, "createdDate")));
    }

    @Override
    public FrameContract findById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(id));
    }

    @Override
    public void deleteOrUndoByIds(List<Long> ids, boolean active) {
        var models = repository.findAllById(ids);
        models.forEach(fc -> fc.setActive(active));
        repository.saveAll(models);
    }

    @Override
    public FrameContract create(FrameContract source) {
        source.setBrand(brandService.findByName(source.getBrand().getName()));
        return repository.save(source);
    }

    @Override
    public FrameContract update(long id, FrameContract source) {
        source.setId(findById(id).getId());
        source.setBrand(brandService.findByName(source.getBrand().getName()));
        return repository.save(source);
    }

    @Override
    public long createOrUpdate(FrameContractCreateRequest request) {
    	validateUniqueness(request.getId(), request.getContractNumber(),
                request.getValidFrom(), request.getValidTo());
        var frameContract = Optional.ofNullable(request.getId())
                .flatMap(repository::findById)
                .map(existing -> update(request, existing))
                .orElseGet(() -> create(request));
        return frameContract.getId();
    }

	private void validateUniqueness(Long id, String contractNumber, LocalDate validFrom, LocalDate validTo) {
		var exitingCount = repository.getCountByIdNotEqualsAndContractNumberAndValidityPeriodAndActive(id, contractNumber, validFrom, validTo, ACTIVE);
		var validityOverlappingCount = repository.getCountByIdNotEqualsAndContractNumberAndValidityPeriodOverlappingAndActive(id, contractNumber, validFrom, validTo, ACTIVE);
		if (exitingCount > 0) {
			log.error("Frame Contract is already exist with contract Number and Validity and Count is : {}",exitingCount);
			throw new DuplicateValueException("Duplicate values found. Please provide unique values.");
		} else if (validityOverlappingCount > 0) {
			log.error("Validity period for same Frame Contract is overlapping and Count is : {}",validityOverlappingCount);
			throw new DuplicateValueException("Validity period is overlapping. Please provide new values.");
		}
	}

	@Override
    public List<FrameContract> search(long brandId, String query, boolean active) {
        return repository.findAllByBrandIdAndQuery(brandId, query, active);
    }

    @Override
    public List<FrameContract> findAllByYearAndBrandId(int year, long brandId) {
        return repository.findAllByYearAndBrandIdAndActive(year, brandId, ACTIVE);
    }

    private FrameContract create(FrameContractCreateRequest request) {
        var brand = brandService.findById(request.getBrandId());
        return repository.save(FrameContract.builder()
                .frameContractName(request.getContractNumber())
                .validFrom(request.getValidFrom())
                .validTo(request.getValidTo())
                .contractSignedOn(request.getContractSignedOn())
                .active(ACTIVE)
                .brand(brand)
                .build());
    }

    private FrameContract update(FrameContractCreateRequest request, FrameContract existing) {
        return repository.save(existing.toBuilder()
                .frameContractName(request.getContractNumber())
                .validFrom(request.getValidFrom())
                .validTo(request.getValidTo())
                .contractSignedOn(request.getContractSignedOn())
                .build());
    }
}

