package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.entity.SteeringCode;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/steering/v1")
public class SteeringCodeController {

    private final SteeringCodeService steeringCodeService;
    private final AuthorityHelper authorityHelper;
    @GetMapping
    @PreAuthorize("hasAnyRole('OR_AS_CREATE_UPDATE_DELETE_ADMINSETTINGS')")
    public ResponseEntity<List<SteeringCode>> getSteeringCodes() {
        log.info("Entering getSteeringCodes");
        return ResponseEntity.ok(steeringCodeService.getSteeringCodes());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OR_AS_CREATE_UPDATE_DELETE_ADMINSETTINGS')")
    public ResponseEntity<List<SteeringCode>> createSteeringCodes(@RequestParam String steeringCodes) {
        log.info("Entering createSteeringCodes with steeringCodes: {}", steeringCodes);
        return ResponseEntity.ok(steeringCodeService.createSteeringCodes(steeringCodes));
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('OR_AS_CREATE_UPDATE_DELETE_ADMINSETTINGS')")
    public void deleteSteeringCode(@RequestBody SteeringCode steeringCode) {
        log.info("Entering deleteSteeringCode with steeringCode: {}", steeringCode);
        steeringCodeService.deleteSteeringCode(steeringCode);
    }
}
