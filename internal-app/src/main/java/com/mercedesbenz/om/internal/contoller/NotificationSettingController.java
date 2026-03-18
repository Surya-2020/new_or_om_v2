package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.SettingToggleDto;
import com.mercedesbenz.om.common.service.NotificationSettingService;
import java.util.List;

import com.mercedesbenz.om.internal.NotificationWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/notification-setting/v1",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class NotificationSettingController {

    private final NotificationSettingService service;
    private final NotificationWebSocketHandler notificationWebSocketHandler;

    @GetMapping
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_GS_CRUD_GENERAL_SETTINGS')")
    public ResponseEntity<List<Long>> getCurrentSettings(@RequestParam Long brandId,
                                                         @RequestParam String user) {
        log.info("Entering getCurrentSettings with brandId: {}, user: {}", brandId, user);
        return ResponseEntity.ok(service.getCurrentSettings(brandId, user, "INT"));
    }

    @PutMapping
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_GS_CRUD_GENERAL_SETTINGS')")
    public ResponseEntity<String> toggleSetting(@RequestParam Long brandId,
                                                      @RequestParam String user,
                                                      @RequestBody List<SettingToggleDto> settings) {
        log.info("Entering toggleSetting with brandId: {}, user: {}, request:{}", brandId, user, settings);
        var response = ResponseEntity.ok(service.toggleSettings(settings, brandId, user, "INT"));
        notificationWebSocketHandler.fetchNotification(user);
        return response;
    }
}
