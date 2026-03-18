package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.DeliveryLocationCreateRequest;
import com.mercedesbenz.om.common.dto.DeliveryLocationDto;
import com.mercedesbenz.om.common.dto.DeliveryLocationOverviewDto;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.dto.response.AssignResponse;
import com.mercedesbenz.om.common.dto.response.ResultPage;
import com.mercedesbenz.om.common.mapper.DeliveryLocationMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.DeliveryLocationService;
import jakarta.validation.Valid;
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
@RequestMapping(path = "/api/delivery-location/v1")
public class DeliveryLocationController {

    private final DeliveryLocationService deliveryLocationService;
    private final AuthorityHelper authorityHelper;

    @GetMapping("/search")
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_DELIVERYLOCATION')")
    public ResponseEntity<List<DeliveryLocationOverviewDto>> search(@RequestParam(required = false) String query,
                                                                          @RequestParam long brandId,
                                                                          @RequestParam(defaultValue = "true") boolean active) {
        log.info("Entering search with brandId: {}, query: {}, active: {}", brandId, query, active);
        return ResponseEntity.ok(deliveryLocationService.search(brandId, query, active)
                .stream()
                .map(DeliveryLocationOverviewDto::fromModel)
                                                        .toList());
    }

    @GetMapping
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_DELIVERYLOCATION')")
    public ResponseEntity<ResultPage<DeliveryLocationDto>> all(@RequestParam long brandId,
                                                               @RequestParam(defaultValue = "0", required = false) int page,
                                                               @RequestParam(defaultValue = "25", required = false) int pageSize) {
        log.info("Entering all with brandId: {}, page: {}, pageSize: {}", brandId, page, pageSize);
        return ResponseEntity.ok(new ResultPage<>(deliveryLocationService.all(brandId, page, pageSize)
                .map(DeliveryLocationMapper.INSTANCE::toDto)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_DELIVERYLOCATION')")
    public ResponseEntity<DeliveryLocationDto> findById(@PathVariable("id") long id) {
        log.info("Entering findById with id: {}", id);
        return ResponseEntity.ok(DeliveryLocationMapper.INSTANCE.toDto(deliveryLocationService.findById(id)));
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_DELIVERYLOCATION')")
    public ResponseEntity<AssignResponse> deleteOrUndoByIds(@RequestParam boolean active, @RequestBody IdSetRequest<Long> request, @RequestParam long brandId) {
        log.info("Entering deleteOrUndoByIds with request: {}, active: {}, brandId: {}", request, active, brandId);
        AssignResponse response = deliveryLocationService.deleteOrUndoByIds(request.getIds(), active, brandId);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_DELIVERYLOCATION')")
    public ResponseEntity<DeliveryLocationDto> create(@RequestBody DeliveryLocationDto dto) {
        log.info("Entering create with dto: {}", dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(DeliveryLocationMapper.INSTANCE.toDto(deliveryLocationService.create(DeliveryLocationMapper.INSTANCE.toModel(dto))));
    }

    @PostMapping("/create-or-update")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_DELIVERYLOCATION')")
    public ResponseEntity<Long> createOrUpdate(@RequestBody @Valid DeliveryLocationCreateRequest request) {
        log.info("Entering create or update with request: {}", request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(deliveryLocationService.createOrUpdate(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OR_MD_CRUD_GENERIC_CONTROLTABLE_PORTFOLIOINFO_DELIVERYLOCATION')")
    public ResponseEntity<DeliveryLocationDto> update(@PathVariable("id") long id,
                                                      @RequestBody DeliveryLocationDto dto) {
        log.info("Entering update with id: {}, dto: {}", id, dto);
        return ResponseEntity.ok(DeliveryLocationMapper.INSTANCE.toDto(deliveryLocationService.update(id, DeliveryLocationMapper.INSTANCE.toModel(dto))));
    }
}
