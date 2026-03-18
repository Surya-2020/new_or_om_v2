package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.OptionalCodeDto;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.service.OptionalCodeService;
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
@RequestMapping(value = "/api/optional-codes/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class OptionalCodeController {

    private final OptionalCodeService optionalCodeService;

    @GetMapping
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_OPTIONALCODES')")
    public ResponseEntity<List<OptionalCodeDto>> all(@RequestParam long brandId,
                                                           @RequestParam(required = false) String query) {
        log.info("Entering all with brandId: {}, query : {}", brandId, query);
        return ResponseEntity.ok(optionalCodeService.all(brandId, query));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_OPTIONALCODES')")
    public ResponseEntity<OptionalCodeDto> findById(@PathVariable("id") long id) {
        log.info("Entering findById with id: {}", id);
        return ResponseEntity.ok(optionalCodeService.findById(id));
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_OPTIONALCODES')")
    public void deleteById(@RequestBody IdSetRequest<Long> request) {
        log.info("Entering delete with request: {}", request);
        optionalCodeService.deleteByIds(request.getIds());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_OPTIONALCODES')")
    public ResponseEntity<OptionalCodeDto> create(@RequestBody OptionalCodeDto dto) {
        log.info("Entering create with dto: {}", dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(optionalCodeService.create(dto));
    }

    @PostMapping("/create-or-update")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_OPTIONALCODES')")
    public ResponseEntity<List<OptionalCodeDto>> createOrUpdate(@RequestBody List<OptionalCodeDto> dto) {
        log.info("Entering createOrUpdate with dtos: {}", dto);
        return ResponseEntity
                .ok(optionalCodeService.createOrUpdate(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_OPTIONALCODES')")
    public ResponseEntity<OptionalCodeDto> update(@PathVariable("id") long id,
                                                  @RequestBody OptionalCodeDto dto) {
        log.info("Entering update with id: {}, dto: {}", id, dto);
        return ResponseEntity.ok(optionalCodeService.update(id, dto));
    }
}
