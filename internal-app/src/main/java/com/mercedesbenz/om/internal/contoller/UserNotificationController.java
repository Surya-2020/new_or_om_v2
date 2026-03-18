package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.NotificationDto;
import com.mercedesbenz.om.common.service.UserNotificationService;
import com.mercedesbenz.om.internal.NotificationWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/notification/v1",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class UserNotificationController {

    private final UserNotificationService service;
    private final NotificationWebSocketHandler notificationWebSocketHandler;

    @GetMapping
    public ResponseEntity<List<NotificationDto>> getLatestNotifications(@RequestParam Long brandId,
                                                      @RequestParam String userId) {
        log.info("Entering getLatestNotifications with brandId: {}, userId: {}", brandId, userId);
        return ResponseEntity.ok(service.getLatestNotifications(brandId, userId, "INT"));
    }

    @PutMapping
    public ResponseEntity<String> markAsRead(@RequestParam String userId,
                                             @RequestBody List<Long> ids) {
        log.info("Entering markAsRead with userId: {}, ids: {}", userId, ids);
        var response =  ResponseEntity.ok(service.markAsRead(userId, ids));
        notificationWebSocketHandler.fetchNotification(userId);
        return response;
    }

    @PutMapping("/all")
    public ResponseEntity<String> markAllAsRead(@RequestParam String userId,
                                                @RequestParam Long brandId) {
        log.info("Entering markAllAsRead with userId: {}, brandId: {}", userId, brandId);
        var response = ResponseEntity.ok(service.markAllAsRead(userId, brandId, "INT"));
        notificationWebSocketHandler.fetchNotification(userId);
        return response;
    }
}
