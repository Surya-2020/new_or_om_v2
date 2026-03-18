package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.SystemStatusDto;
import com.mercedesbenz.om.common.service.SystemStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/system-status/v1", produces = "application/json")
public class SystemStatusController {

    private final SystemStatusService systemStatusService;

    @GetMapping()
    public ResponseEntity<SystemStatusDto> getCurrentSystemStatus() {
        return ResponseEntity.ok(systemStatusService.getCurrentSystemStatus());
    }
}
