package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.IbisNumberMappingDto;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.dto.response.AssignResponse;
import com.mercedesbenz.om.common.mapper.IbisNumberMappingMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.IbisNumberMappingService;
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
@RequestMapping(value = "/api/ibis-number-mapping/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class IbisNumberMappingController {

  private final IbisNumberMappingService service;
  private final AuthorityHelper authorityHelper;

  @GetMapping
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_IBIS')")
  public ResponseEntity<List<IbisNumberMappingDto>> all(@RequestParam long brandId) {
    log.info("Entering all with brandId: {}", brandId);
    return ResponseEntity.ok(IbisNumberMappingMapper.INSTANCE.toDto(service.all(brandId)));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_IBIS')")
  public ResponseEntity<IbisNumberMappingDto> findById(@PathVariable("id") long id) {
    log.info("Entering findById with id: {}", id);
    return ResponseEntity.ok(IbisNumberMappingMapper.INSTANCE.toDto(service.findById(id)));
  }

  @DeleteMapping
  @PreAuthorize("hasRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_IBIS')")
  public void deleteById(@RequestBody IdSetRequest<Long> request) {
    log.info("Entering delete with request: {}", request);
    service.deleteByIds(request.getIds());
  }

  @PostMapping
  @PreAuthorize("hasRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_IBIS')")
  public ResponseEntity<IbisNumberMappingDto> create(@RequestBody IbisNumberMappingDto dto) {
    log.info("Entering create with dto: {}", dto);
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(IbisNumberMappingMapper.INSTANCE.toDto(
            service.create(IbisNumberMappingMapper.INSTANCE.toModel(dto))));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_IBIS')")
  public ResponseEntity<IbisNumberMappingDto> update(@PathVariable("id") long id,
      @RequestBody IbisNumberMappingDto dto) {
    log.info("Entering update with id: {}, dto: {}", id, dto);
    return ResponseEntity.ok(IbisNumberMappingMapper.INSTANCE.toDto(
        service.update(id, IbisNumberMappingMapper.INSTANCE.toModel(dto))));
  }

  @PutMapping("/assign")
  @PreAuthorize("hasRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_IBIS')")
  public ResponseEntity<AssignResponse> assign() {
    log.info("Entering assign...");
    AssignResponse response = service.assign();
    return ResponseEntity.ok(response);
  }
}
