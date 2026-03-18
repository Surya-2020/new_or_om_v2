package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.ContactCreateRequest;
import com.mercedesbenz.om.common.dto.ContactDto;
import com.mercedesbenz.om.common.dto.ContactOverviewDto;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.mapper.ContactMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.ContactService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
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
@RequestMapping(path = "/api/contact/v1")
public class ContactController {

    private final ContactService contactService;
    private final AuthorityHelper authorityHelper;

    @GetMapping("/search")
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_READ_GENERIC_CONTROLTABLE_CONTACTS')")
    public ResponseEntity<List<ContactOverviewDto>> search(@RequestParam(required = false) String query,
                                                                 @RequestParam long brandId) {
        log.info("Entering search with brandId: {}, query: {}", brandId, query);
        return ResponseEntity.ok(contactService.search(brandId, query)
                .stream()
                .map(ContactMapper.INSTANCE::toOverview)
                .toList()
        );
    }

    @GetMapping
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_READ_GENERIC_CONTROLTABLE_CONTACTS')")
    public ResponseEntity<List<ContactDto>> all(@RequestParam long brandId) {
        log.info("Entering all with brandId: {}", brandId);
        return ResponseEntity.ok(contactService.all(brandId)
                .stream()
                .map(ContactMapper.INSTANCE::toDto)
                .toList()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OR_MD_READ_GENERIC_CONTROLTABLE_CONTACTS')")
    public ResponseEntity<ContactDto> findById(@PathVariable("id") long id) {
        log.info("Entering findById with id: {}", id);
        return ResponseEntity.ok(ContactMapper.INSTANCE.toDto(contactService.findById(id)));
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('OR_MD_READ_GENERIC_CONTROLTABLE_CONTACTS')")
    public void deleteOrUndoByIds(@RequestParam boolean active, @RequestBody IdSetRequest<Long> request) {
        log.info("Entering deleteOrUndoByIds with request: {}, active: {}", request, active);
        contactService.deleteOrUndoByIds(request.getIds(), active);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OR_MD_READ_GENERIC_CONTROLTABLE_CONTACTS')")
    public ResponseEntity<ContactDto> create(@RequestBody ContactDto dto) {
        log.info("Entering create with dto: {}", dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ContactMapper.INSTANCE.toDto(contactService.create(ContactMapper.INSTANCE.toModel(dto))));
    }

    @PostMapping("/create-or-update")
    @PreAuthorize("hasAnyRole('OR_MD_READ_GENERIC_CONTROLTABLE_CONTACTS')")
    public ResponseEntity<Long> createOrUpdate(@RequestBody ContactCreateRequest request) {
        log.info("Entering createOrUpdate with request: {}", request);
        return ResponseEntity
                .ok(contactService.createOrUpdate(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OR_MD_READ_GENERIC_CONTROLTABLE_CONTACTS')")
    public ResponseEntity<ContactDto> update(@PathVariable("id") long id,
                                             @RequestBody ContactDto dto) {
        log.info("Entering update with id: {}, dto: {}", id, dto);
        return ResponseEntity.ok(ContactMapper.INSTANCE.toDto(contactService.update(id, ContactMapper.INSTANCE.toModel(dto))));
    }
}
