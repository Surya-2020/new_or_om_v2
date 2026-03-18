package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.request.AbhDetailsRequest;
import com.mercedesbenz.om.common.service.AbhScopeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/abh/v1")
public class AbhController {

  private final AbhScopeService abhScopeService;

  @PostMapping(value = "/abh-details")
  @PreAuthorize("hasAnyRole('OR_MD_CRUD_LEASING_CONTROLTABLES_MAPPINGS_ABH')")
  public ResponseEntity<Void> saveABhDetails(@RequestBody AbhDetailsRequest abhDetailsRequest) {
    log.info("Entering abh details with request: {}", abhDetailsRequest);
    abhScopeService.saveABhDetails(abhDetailsRequest);
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .build();
  }
}
