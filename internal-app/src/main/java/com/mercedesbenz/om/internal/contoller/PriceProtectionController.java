package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.PriceProtectionDetailsDto;
import com.mercedesbenz.om.common.dto.PriceProtectionDto;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.mapper.PriceProtectionMapper;
import com.mercedesbenz.om.common.service.PriceProtectionService;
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
@RequestMapping(value = "/api/price-protection/v1",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class PriceProtectionController {

    private final PriceProtectionService priceProtectionService;

    @GetMapping
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_PRICEPROTECTION')")
    public ResponseEntity<PriceProtectionDetailsDto> all(@RequestParam long brandId,
                                                         @RequestParam(required = false) String query) {
        log.info("Entering all with brandId: {}, query: {}", brandId, query);
        return ResponseEntity.ok(priceProtectionService.all(brandId, query));
    }

    @PutMapping("/pricing-date")
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_PRICEPROTECTION')")
    public void updatePricingDateDefaultSettings(@RequestParam long brandId,
                                                 @RequestParam String pricingDate) {
        log.info("Entering updatePricingDateDefaultSettings with brandId: {}, pricingDate: {}", brandId, pricingDate);
        priceProtectionService.updatePricingDateDefaultSettings(brandId, pricingDate);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_PRICEPROTECTION')")
    public ResponseEntity<PriceProtectionDto> findById(@PathVariable("id") long id) {
        log.info("Entering findById with id: {}", id);
        return ResponseEntity.ok(PriceProtectionMapper.INSTANCE.toDto(priceProtectionService.findById(id)));
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_PRICEPROTECTION')")
    public void deleteById(@RequestBody IdSetRequest<Long> request) {
        log.info("Entering delete with request: {}", request);
        priceProtectionService.deleteByIds(request.getIds());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_PRICEPROTECTION')")
    public ResponseEntity<PriceProtectionDto> create(@RequestBody PriceProtectionDto dto) {
        log.info("Entering create with dto: {}", dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(PriceProtectionMapper.INSTANCE.toDto(
                        priceProtectionService.create(PriceProtectionMapper.INSTANCE.toModel(dto))
                ));
    }

    @PostMapping("/create-or-update")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_PRICEPROTECTION')")
    public ResponseEntity<List<PriceProtectionDto>> createOrUpdate(@RequestBody List<PriceProtectionDto> dtoList) {
        log.info("Entering createOrUpdate with dtos: {}", dtoList);
        return ResponseEntity
                .ok(PriceProtectionMapper.INSTANCE.toDto(
                        priceProtectionService.createOrUpdate(PriceProtectionMapper.INSTANCE.toModel(dtoList))
                ));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_PRICEPROTECTION')")
    public ResponseEntity<PriceProtectionDto> update(@PathVariable("id") long id, @RequestBody PriceProtectionDto dto) {
        log.info("Entering update with id: {}, dto: {}", id, dto);
        return ResponseEntity.ok(PriceProtectionMapper.INSTANCE.toDto(
                priceProtectionService.update(id, PriceProtectionMapper.INSTANCE.toModel(dto))
        ));
    }
}
