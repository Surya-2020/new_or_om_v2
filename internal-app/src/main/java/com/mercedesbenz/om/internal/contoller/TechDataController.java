package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.PortfolioModelDto;
import com.mercedesbenz.om.common.dto.TechDataDetailsDto;
import com.mercedesbenz.om.common.service.TechDataService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/tech-data/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class TechDataController {

    private final TechDataService service;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_TECHNICAL_INFO')")
    public ResponseEntity<TechDataDetailsDto> getTechDataDetails(@PathVariable("id") long id,
                                                                 @RequestParam(value = "query", required = false, defaultValue = "") String query) {
        log.info("Entering getTechDataDetails with id: {}, query: {}", id, query);
        return ResponseEntity.ok(service.getTechDataDetailsById(id, query));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_TECHNICAL_INFO')")
    public ResponseEntity<TechDataDetailsDto> edit(@PathVariable("id") long id,
                                                   @RequestBody TechDataDetailsDto dto) {
        log.info("Entering edit with id: {}, dto: {}", id, dto);
        return ResponseEntity.ok(service.edit(id, dto));
    }

    @GetMapping("/models")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_TECHNICAL_INFO')")
    public ResponseEntity<List<PortfolioModelDto>> getPortfolioModels(@RequestParam long brandId) {
        log.info("Entering getPortfolioModels with brandId: {}", brandId);
        return ResponseEntity.ok(service.getPortfolioModels(brandId));
    }

}
