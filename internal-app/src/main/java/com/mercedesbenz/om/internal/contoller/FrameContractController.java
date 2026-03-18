package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.FrameContractCreateRequest;
import com.mercedesbenz.om.common.dto.FrameContractDto;
import com.mercedesbenz.om.common.dto.FrameContractOverviewDto;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.mapper.FrameContractMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.FrameContractService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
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

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/frame-contract/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class FrameContractController {

    private final FrameContractService frameContractService;
    private final AuthorityHelper authorityHelper;

    @GetMapping("/search")
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_FRAMECONTRACT')")
    public ResponseEntity<List<FrameContractOverviewDto>> search(@RequestParam(required = false) String query,
                                                                       @RequestParam long brandId,
                                                                       @RequestParam(defaultValue = "true") boolean active) {
        log.info("Entering search with brandId: {}, query: {}, active: {}", brandId, query, active);
        return ResponseEntity.ok(frameContractService.search(brandId, query, active)
            .stream()
                .map(FrameContractMapper.INSTANCE::toOverview)
                                                     .toList());
    }

    @GetMapping
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_FRAMECONTRACT')")
    public ResponseEntity<List<FrameContractDto>> findAllByBrandId(@RequestParam long brandId,
                                                                   @Valid @RequestParam @Min(1900) @Max(2100) int year) {
        log.info("Entering findByBrandId with year: {}, brandId: {}", year, brandId);
        return ResponseEntity.ok(FrameContractMapper.INSTANCE.toDto(frameContractService.findAllByYearAndBrandId(year, brandId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_FRAMECONTRACT')")
    public ResponseEntity<FrameContractDto> findById(@PathVariable("id") long id) {
        log.info("Entering findById with id: {}", id);
        return ResponseEntity.ok(FrameContractMapper.INSTANCE.toDto(frameContractService.findById(id)));
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_FRAMECONTRACT')")
    public void deleteOrUndoByIds(@RequestParam boolean active, @RequestBody IdSetRequest<Long> request) {
        log.info("Entering deleteOrUndoByIds with request: {}, active: {}", request, active);
        frameContractService.deleteOrUndoByIds(request.getIds(), active);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_FRAMECONTRACT')")
    public ResponseEntity<FrameContractDto> create(@RequestBody FrameContractDto dto) {
        log.info("Entering create with dto: {}", dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(FrameContractMapper.INSTANCE.toDto(frameContractService.create(FrameContractMapper.INSTANCE.toModel(dto))));
    }

    @PostMapping("/create-or-update")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_FRAMECONTRACT')")
    public ResponseEntity<Long> createOrUpdate(@RequestBody FrameContractCreateRequest request) {
        log.info("Entering createOrUpdate with request: {}", request);
        return ResponseEntity
                .ok(frameContractService.createOrUpdate(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_FRAMECONTRACT')")
    public ResponseEntity<FrameContractDto> update(@PathVariable("id") long id, @RequestBody FrameContractDto dto) {
        log.info("Entering update with id: {}, dto: {}", id, dto);
        return ResponseEntity.ok(FrameContractMapper.INSTANCE.toDto(frameContractService.update(id, FrameContractMapper.INSTANCE.toModel(dto))));
    }
}
