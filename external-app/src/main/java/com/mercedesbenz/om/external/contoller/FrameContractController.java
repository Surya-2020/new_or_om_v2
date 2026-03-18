package com.mercedesbenz.om.external.contoller;

import com.mercedesbenz.om.common.dto.FrameContractDto;
import com.mercedesbenz.om.common.mapper.FrameContractMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.FrameContractService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/frame-contract/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class FrameContractController {

    private final FrameContractService frameContractService;
    private final AuthorityHelper authorityHelper;

    @GetMapping
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_DP_READ_DELIVERYPLAN')")
    public ResponseEntity<List<FrameContractDto>> findAllByBrandId(@RequestParam long brandId,
                                                                   @Valid @RequestParam @Min(1900) @Max(2100) int year) {
        log.info("Entering findByBrandId with year: {}, brandId: {}", year, brandId);
        return ResponseEntity.ok(FrameContractMapper.INSTANCE.toDto(frameContractService.findAllByYearAndBrandId(year, brandId)));
    }
}
