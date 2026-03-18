package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.service.ZwangsVerbindungService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/abh-details/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class ZwangsVerbindungController {

    private final ZwangsVerbindungService zwangsVerbindungService;

    @GetMapping
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_READ_LEASING_CONTROLTABLES_MAPPINGS')")
    public ResponseEntity<List<ZwangsVerbindungDto>> all(@RequestParam long brandId,
                                                         @RequestParam(required = false) String query) {
        log.info("Entering all with brandId: {}, query : {}", brandId, query);
        return ResponseEntity.ok(zwangsVerbindungService.all(brandId, query));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_READ_LEASING_CONTROLTABLES_MAPPINGS')")
    public ResponseEntity<ZwangsVerbindungDto> findById(@PathVariable("id") long id) {
        log.info("Entering findById with id: {}", id);
        return ResponseEntity.ok(zwangsVerbindungService.findById(id));
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_ABH')")
    public void deleteById(@RequestBody IdSetRequest<Long> request) {
        log.info("Entering delete with request: {}", request);
        zwangsVerbindungService.deleteByIds(request.getIds());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_ABH')")
    public ResponseEntity<ZwangsVerbindungDto> create(@RequestBody ZwangsVerbindungDto dto) {
        log.info("Entering create with dto: {}", dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(zwangsVerbindungService.create(dto));
    }

    @PostMapping("/create-or-update")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_ABH')")
    public ResponseEntity<List<ZwangsVerbindungDto>> createOrUpdate(@RequestBody List<ZwangsVerbindungDto> dto) {
        log.info("Entering createOrUpdate with dtos: {}", dto);
        return ResponseEntity
                .ok(zwangsVerbindungService.create(dto));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_ABH')")
    public ResponseEntity<ZwangsVerbindungDto> update(@PathVariable("id") long id,
                                                      @RequestBody ZwangsVerbindungDto dto) {
        log.info("Entering update with id: {}, dto: {}", id, dto);
        return ResponseEntity.ok(zwangsVerbindungService.update(id, dto));
    }

    @PatchMapping("/toggle")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_ABH')")
    public ResponseEntity<List<ZwangsVerbindungDto>> toggle(@RequestBody List<ZwangsVerbindungDto> dtos) {
        log.info("Entering update with dtos: {}", dtos);
        return ResponseEntity.ok(zwangsVerbindungService.toggle(dtos));
    }
}
