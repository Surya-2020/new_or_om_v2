package com.mercedesbenz.om.internal.contoller;

import java.util.List;

import com.mercedesbenz.om.common.dto.response.AssignResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mercedesbenz.om.common.dto.NstMappingDto;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.mapper.NstMappingMapper;
import com.mercedesbenz.om.common.service.NstMappingService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/nst-mapping/v1",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class NstMappingController {

    private final NstMappingService nstMappingService;

    @GetMapping   
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_NSTMAPPING')")
    public ResponseEntity<List<NstMappingDto>> all(@RequestParam long brandId) {
        log.info("Entering all NST Mapping with brandId: {}", brandId);
        return ResponseEntity.ok(nstMappingService.all(brandId).stream().map(
                NstMappingMapper.INSTANCE::toDto
        ).toList());
    }

	@PostMapping("/create-or-update")
	@PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_NSTMAPPING')")
	public void createOrUpdate(@RequestBody NstMappingDto dto) {
		log.info("Entering createOrUpdate NST Mapping with dto: {}", dto);
		nstMappingService.createOrUpdate(NstMappingMapper.INSTANCE.toModel(dto));
	}
    
    @DeleteMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_NSTMAPPING')")
    public ResponseEntity<AssignResponse> deleteById(@RequestBody IdSetRequest<Long> request) {
        log.info("Entering delete NST Mapping with request: {}", request);
        return ResponseEntity.ok(nstMappingService.deleteByIds(request.getIds()));
    }
}
