package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.dto.OptionalCodeDto;
import com.mercedesbenz.om.common.entity.OptionalCode;
import com.mercedesbenz.om.common.exception.DuplicateValueException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.mapper.OptionalCodeMapper;
import com.mercedesbenz.om.common.repository.OptionalCodeRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.OptionalCodeService;
import com.mercedesbenz.om.common.util.BaumusterUtils;
import com.mercedesbenz.om.common.util.OmConstants;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.DISABLED;

@Slf4j
@Service
public record OptionalCodeServiceImpl(OptionalCodeRepository repository,
                                      BrandService brandService) implements OptionalCodeService {

    @Override
    public List<OptionalCodeDto> all(long brandId, String query) {
        List<OptionalCode> optionalCodesString = repository.findAllByActiveEqualsAndBrandIdAndQuery(ACTIVE, brandId, query);
        Set<OptionalCode> optionalCodesMatched = repository
                .findAllByActiveAndBrandId(ACTIVE, brandId)
                .stream().filter(optionalCode ->
                        codesContainQuery(optionalCode.getRelatedCodes().getCodes(), query) ||
                                codesContainQuery(optionalCode.getOmittedCodes().getCodes(), query)
                ).collect(Collectors.toSet());
        optionalCodesMatched.addAll(optionalCodesString);

        return optionalCodesMatched
                .stream().map(OptionalCodeMapper.INSTANCE::toDto).toList();
    }

    private boolean codesContainQuery(List<String> codes, String query) {
        if (query == null) return false;
        for (String code : codes) {
            if (code.toLowerCase().startsWith(query.toLowerCase())) return true;
        }
        return false;
    }

    @Override
    public OptionalCodeDto findById(long id) {
        return repository.findById(id)
                .map(OptionalCodeMapper.INSTANCE::toDto)
                .orElseThrow(() -> new EntityNotFoundException(id));
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        var optionalCodes = repository.findAllById(ids);
        optionalCodes.forEach(optionalCode -> optionalCode.setActive(DISABLED));
        repository.saveAll(optionalCodes);
    }

    @Override
    public OptionalCodeDto create(OptionalCodeDto dto) {
        var model = OptionalCodeMapper.INSTANCE.toModel(dto);
        model.setBrand(brandService.findById(dto.getBrand().getId()));
        return OptionalCodeMapper.INSTANCE.toDto(repository.save(model));
    }

    @Override
    public OptionalCodeDto update(long id, OptionalCodeDto dto) {
        dto.setId(findById(id).getId());
        var updated = OptionalCodeMapper.INSTANCE.toModel(dto);
        updated.setBrand(brandService.findById(dto.getBrand().getId()));
        return OptionalCodeMapper.INSTANCE.toDto(repository.save(updated));
    }

    @Override
    public List<OptionalCodeDto> createOrUpdate(List<OptionalCodeDto> dtos) {
        if(dtos.isEmpty()) return new ArrayList<>();
    	validateUniqueness(dtos, repository.findAllByActiveAndBrandId(ACTIVE, dtos.get(0).getBrand().getId()));
        var optionalCodes = dtos.stream()
                .map(OptionalCodeMapper.INSTANCE::toModel).toList();
        optionalCodes.forEach(p -> p.setBrand(
                brandService.findById(p.getBrand().getId())));
        return repository.saveAll(optionalCodes).stream()
                .map(OptionalCodeMapper.INSTANCE::toDto).toList();
    }

   private void validateUniqueness(List<OptionalCodeDto> dtos, List<OptionalCode> optionalCodeList) {
		dtos.forEach(dto -> {
			var requestBaumuster = dto.getBaumuster();
			var requestOptionalCode = dto.getMbOptionalCode();
			optionalCodeList.stream()
					.filter(optionalCode -> optionalCode.getMbOptionalCode().equals(requestOptionalCode))
					.filter(optionalCode -> !optionalCode.getId().equals(dto.getId())
                            && (optionalCode.getBaumuster().startsWith(OmConstants.WILDCARD)
                            || requestBaumuster.startsWith(OmConstants.WILDCARD)
                            || optionalCode.getBaumuster().startsWith(requestBaumuster)
                            || requestBaumuster.startsWith(optionalCode.getBaumuster()))
                    ).findFirst().ifPresent(e -> {
						log.error("Optional MB code and Baumuster is already exists");
						throw new DuplicateValueException("Duplicate values found. Please provide unique values.");
					});
		});
	}

  @Override
	public List<OptionalCodeDto> findAll() {
        return repository.findAll().stream()
                .map(OptionalCodeMapper.INSTANCE::toDto)
                .toList();
    }

    @Override
    public List<OptionalCodeDto> findAllThatMatchBaumuster(String baumuster) {
        var prefixes = BaumusterUtils.getAllPrefixes(baumuster);
        var optionalCodes = repository.findAllByBaumusterInAndActive(prefixes, ACTIVE);
        log.info("Found matched optional codes: [" + optionalCodes.stream()
                .map(OptionalCode::getMbOptionalCode)
                .collect(Collectors.joining(", ")) + "]");
        return checkDuplicatedAbhCodes(optionalCodes) ? Collections.emptyList() :
                optionalCodes.stream()
                        .map(OptionalCodeMapper.INSTANCE::toDto)
                        .toList();
    }

    private boolean checkDuplicatedAbhCodes(List<OptionalCode> zwangsVerbindungs) {
        if (zwangsVerbindungs.stream()
                .map(OptionalCode::getMbOptionalCode)
                .distinct()
                .count() != zwangsVerbindungs.size()) {
            log.error("Optional code mapping table is configured incorrectly - found duplicate MB optional codes for the same baumuster");
            return true;
        }
        return false;
    }
}

