package com.mercedesbenz.om.dc.controller;

import com.mercedesbenz.om.common.dto.contingency.ContingencyDto;
import com.mercedesbenz.om.dc.service.ContingencyDCService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/contingency/v1")
@RequiredArgsConstructor
public class ContingencyController {

  private final ContingencyDCService contingencyDCService;

  @PostMapping("/process")
  public ResponseEntity<List<ContingencyDto>> process(@RequestBody List<ContingencyDto> dtoList) {
    log.info("Entering createOrUpdate with dtos: {}", dtoList);
    return ResponseEntity
        .ok(contingencyDCService.process(dtoList));
  }

}



