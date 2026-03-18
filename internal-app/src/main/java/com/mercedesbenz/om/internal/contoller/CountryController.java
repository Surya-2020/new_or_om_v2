package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.CountryDto;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.dto.response.ResultPage;
import com.mercedesbenz.om.common.mapper.CountryMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.CountryService;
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
@RequestMapping(value = "/api/country/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class CountryController {

    private final CountryService countryService;
    private final AuthorityHelper authorityHelper;

    @GetMapping
    public ResponseEntity<ResultPage<CountryDto>> all(@RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "25") int pageSize) {
        log.info("Entering all with page: {}, pageSize: {}", page, pageSize);
        return ResponseEntity.ok(new ResultPage<>(countryService.all(page, pageSize)
                .map(CountryMapper.INSTANCE::toDto)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CountryDto> findById(@PathVariable("id") long id) {
        log.info("Entering findById with id: {}", id);
        return ResponseEntity.ok(CountryMapper.INSTANCE.toDto(countryService.findById(id)));
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_GENERALINFO')")
    public void deleteOrUndoByIds(@RequestParam boolean active, @RequestBody IdSetRequest<Long> request) {
        log.info("Entering deleteOrUndoByIds with request: {}, active: {}", request, active);
        countryService.deleteOrUndoByIds(request.getIds(), active);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_GENERALINFO')")
    public ResponseEntity<CountryDto> create(@RequestBody CountryDto dto) {
        log.info("Entering create with dto: {}", dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(CountryMapper.INSTANCE.toDto(countryService.create(CountryMapper.INSTANCE.toModel(dto))));
    }

    @PostMapping("/create-or-update")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_GENERALINFO')")
    public ResponseEntity<List<CountryDto>> createOrUpdate(@RequestBody List<CountryDto> dtos) {
        log.info("Entering createOrUpdate with dtos: {}", dtos);
        return ResponseEntity
                .ok(CountryMapper.INSTANCE.toDto(countryService.createOrUpdate(CountryMapper.INSTANCE.toModel(dtos))));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_GENERALINFO')")
    public ResponseEntity<CountryDto> update(@PathVariable("id") long id,
                                             @RequestBody CountryDto dto) {
        log.info("Entering update with id: {}, dto: {}", id, dto);
        return ResponseEntity.ok(CountryMapper.INSTANCE.toDto(countryService.update(id, CountryMapper.INSTANCE.toModel(dto))));
    }
}
