package com.mercedesbenz.om.internal;

import static java.util.Objects.nonNull;

import com.fasterxml.jackson.databind.ObjectMapper;
import static com.mercedesbenz.om.common.util.OmConstants.BROADCAST_TO_USER;
import com.google.gson.Gson;
import com.mercedesbenz.om.common.dto.notification.JWTRequest;
import com.mercedesbenz.om.common.dto.notification.NotificationModel;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.mercedesbenz.om.common.service.UserNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationWebSocketHandler extends TextWebSocketHandler {
    private final AuthorityHelper authorityHelper;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final UserNotificationService userNotificationService;
    private final Map<String, List<WebSocketSession>> sessionMap = new ConcurrentHashMap<>();
   
    private static final String MODULE = "INT";
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userID = getUserID(session);
        List<NotificationModel> notifications = new ArrayList<>();
        userNotificationService.trigger(userID);
        userNotificationService.sessionUpdate(userID, MODULE).forEach(
                (brandId, notificationModel) -> notifications.add(notificationModel)
        );
        TextMessage message = new TextMessage(objectMapper.writeValueAsString(notifications));
        session.sendMessage(message);
        if (!StringUtils.isEmpty(userID) && sessionMap.containsKey(userID)) {
            List<WebSocketSession> sessions = sessionMap.get(userID);
            sessions.add(session);
        } else if (!StringUtils.isEmpty(userID)) {
            List<WebSocketSession> sessions = new ArrayList<>();
            sessions.add(session);
            sessionMap.put(userID, sessions);
        }
    }

    public void fetchNotification(String userID) {
        List<NotificationModel> notifications = new ArrayList<>();
        userNotificationService.trigger(userID);
        userNotificationService.sessionUpdate(userID, MODULE).forEach(
                (brandId, notificationModel) -> notifications.add(notificationModel)
        );
        try {
            TextMessage message = new TextMessage(objectMapper.writeValueAsString(notifications));
            if (!StringUtils.isEmpty(userID) && sessionMap.containsKey(userID)) {
                List<WebSocketSession> sessions = sessionMap.get(userID);
                for (var session : sessions) {
                    session.sendMessage(message);
                }
            }
        } catch (Exception exception) {
            log.info("Fetch notifications for user: " + userID + " failed");
        }
    }

    public void broadcastOnEvent() {
        sessionMap.forEach(
                (userId, sessions) -> {
                    List<NotificationModel> notifications = new ArrayList<>();
                    log.info(BROADCAST_TO_USER+ userId + " started");
                    userNotificationService.trigger(userId);
                    log.info("User Notifications Triggered");
                    userNotificationService.sessionUpdate(userId, MODULE).forEach(
                            (brandId, notificationModel) -> notifications.add(notificationModel)
                    );
                    try {
                        TextMessage message = new TextMessage(objectMapper.writeValueAsString(notifications));
                        for (WebSocketSession session : sessions) {
                            session.sendMessage(message);
                        }
                        log.info(BROADCAST_TO_USER + userId + " completed");
                    } catch(Exception exception) {
                        log.error(BROADCAST_TO_USER + userId + " failed");
                    }
                }
        );
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String userID = getUserID(session);
        super.afterConnectionClosed(session, status);
        if (!StringUtils.isEmpty(userID) && sessionMap.containsKey(userID)) {
            List<WebSocketSession> sessions = sessionMap.get(userID);
            sessions.remove(session);
        }
    }

    public void sendToUser(List<NotificationModel> notifications, String userID) {
        if (!StringUtils.isEmpty(userID) && sessionMap.containsKey(userID)) {
            List<WebSocketSession> sessions = sessionMap.get(userID);
            for (WebSocketSession session : sessions) {
                try {
                    TextMessage message = new TextMessage(objectMapper.writeValueAsString(notifications));
                    session.sendMessage(message);
                } catch (Exception exception) {
                    log.error("Unknown Exception: " + exception);
                }
            }
        }
    }

    private static String getUserID(WebSocketSession session) {
        String userID = "SYSTEM";
        try {
            var value = session.getHandshakeHeaders().get("authorization");
            if(value != null) {
                String token = value.get(0);
                if (nonNull(token)) {
                    String[] splitString = token.split("\\.");
                    String base64EncodedBody = splitString[1];
                    Base64 base64Url = new Base64(true);
                    String body = new String(base64Url.decode(base64EncodedBody));
                    JWTRequest jWTRequest = new Gson().fromJson(body, JWTRequest.class);
                    userID = jWTRequest.getSub();
                }
            }
        } catch (Exception exception) {
            log.info("Unknown Exception: " + exception);
        }
        return userID;
    }
}

