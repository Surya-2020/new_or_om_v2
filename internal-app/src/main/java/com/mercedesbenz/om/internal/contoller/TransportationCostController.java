package com.mercedesbenz.om.internal.contoller;

import java.util.Comparator;
import java.util.List;
import static com.mercedesbenz.om.common.util.OmConstants.EURO_SYMBOL;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mercedesbenz.om.common.dto.TransportCostDto;
import com.mercedesbenz.om.common.dto.TransportationCostDto;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.mapper.TransportationCostMapper;
import com.mercedesbenz.om.common.service.TransportationCostService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/transportation-cost/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class TransportationCostController {

	private final TransportationCostService transportationCostService;

	@GetMapping
	@PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_TRANSPORTATIONCOST')")
	public ResponseEntity<TransportCostDto> all(@RequestParam long brandId) {
		var dtoList = transportationCostService.getAll(brandId).stream().map(TransportationCostMapper.INSTANCE::toDto)
				.sorted(Comparator.comparingLong(TransportationCostDto::getId)).toList();
		return ResponseEntity
				.ok(TransportCostDto.builder().transportationCosts(dtoList).currency(EURO_SYMBOL).build());
	}

	@DeleteMapping("/delete")
	@PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_TRANSPORTATIONCOST')")
	public ResponseEntity<List<Long>> deleteById(@RequestBody IdSetRequest<Long> request) {
		log.info("Entering delete with request: {}", request);
		return ResponseEntity.ok(transportationCostService.deleteByIds(request.getIds()));
	}

	@PostMapping("/create")
	@PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_TRANSPORTATIONCOST')")
	public ResponseEntity<TransportationCostDto> create(@RequestBody TransportationCostDto dto) {

		return ResponseEntity.ok(TransportationCostMapper.INSTANCE
				.toDto(transportationCostService.create(TransportationCostMapper.INSTANCE.toModel(dto))));

	}

	@PutMapping("/update/{id}")
	@PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_TRANSPORTATIONCOST')")
	public ResponseEntity<TransportationCostDto> update(@PathVariable long id, @RequestBody TransportationCostDto dto) {
		return ResponseEntity.ok(TransportationCostMapper.INSTANCE
				.toDto(transportationCostService.update(id, TransportationCostMapper.INSTANCE.toModel(dto))));

	}

}
