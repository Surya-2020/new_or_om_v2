package com.mercedesbenz.om.external;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercedesbenz.om.common.dto.notification.NotificationModel;
import com.mercedesbenz.om.common.service.UserNotificationService;
import com.mercedesbenz.om.external.config.MockedDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
@ExtendWith(MockitoExtension.class)
class NotificationWebSocketHandlerTest {

    @InjectMocks
    private NotificationWebSocketHandler notificationWebSocketHandler;
    @Mock
    private UserNotificationService userNotificationService;
    @Mock
    private ObjectMapper objectMapper;
    private Map<String, List<WebSocketSession>> mockSessionMap;
    private List<WebSocketSession> mockWebSocketSessionList;
    private static final String USER_ID = "userId";
    private static final String MODULE = "EXT";
    private static final String MAPPED_TEXT = "TEXT";

    @BeforeEach
    public void setUp() throws Exception {
        mockSessionMap = mock(Map.class);
        mockWebSocketSessionList = mock(List.class);

        var objectMapperField = NotificationWebSocketHandler.class.getDeclaredField("objectMapper");
        objectMapperField.setAccessible(true);
        objectMapperField.set(notificationWebSocketHandler, objectMapper);

        var sessionMapField = NotificationWebSocketHandler.class.getDeclaredField("sessionMap");
        sessionMapField.setAccessible(true);
        sessionMapField.set(notificationWebSocketHandler, mockSessionMap);
    }

    @Test
    void afterConnectionEstablishedTest_NewSession() throws Exception {
        var mockWebSocketSession = mock(WebSocketSession.class);
        var mockHttpHeaders = mock(HttpHeaders.class);

        when(mockWebSocketSession.getHandshakeHeaders()).thenReturn(mockHttpHeaders);
        when(mockHttpHeaders.get("authorization")).thenReturn(List.of(generateMockJwt(USER_ID)));

        doNothing().when(userNotificationService).trigger(USER_ID);
        var sessionNotifications = getSessionNotifications();
        when(userNotificationService.sessionUpdate(USER_ID, MODULE)).thenReturn(sessionNotifications);

        when(objectMapper.writeValueAsString(getNotificationModelList())).thenReturn(MAPPED_TEXT);
        doNothing().when(mockWebSocketSession).sendMessage(new TextMessage(MAPPED_TEXT));

        when(mockSessionMap.containsKey(USER_ID)).thenReturn(false);
        notificationWebSocketHandler.afterConnectionEstablished(mockWebSocketSession);

        verify(userNotificationService, times(1)).trigger(USER_ID);
        verify(userNotificationService, times(1)).sessionUpdate(USER_ID, MODULE);
        verify(mockSessionMap, times(1)).put(anyString(), any());
    }

    @Test
    void afterConnectionEstablishedTest_MultipleSessions() throws Exception {
        var mockWebSocketSession = mock(WebSocketSession.class);
        var mockHttpHeaders = mock(HttpHeaders.class);
       
        when(mockWebSocketSession.getHandshakeHeaders()).thenReturn(mockHttpHeaders);
        when(mockHttpHeaders.get("authorization")).thenReturn(List.of(generateMockJwt(USER_ID)));
        doNothing().when(userNotificationService).trigger(USER_ID);

        var sessionNotifications = getSessionNotifications();
        when(userNotificationService.sessionUpdate(USER_ID, MODULE)).thenReturn(sessionNotifications);

        when(objectMapper.writeValueAsString(getNotificationModelList())).thenReturn(MAPPED_TEXT);
        doNothing().when(mockWebSocketSession).sendMessage(new TextMessage(MAPPED_TEXT));

        when(mockSessionMap.containsKey(USER_ID)).thenReturn(true);
        when(mockSessionMap.get(USER_ID)).thenReturn(mockWebSocketSessionList);
        notificationWebSocketHandler.afterConnectionEstablished(mockWebSocketSession);

        verify(userNotificationService, times(1)).trigger(USER_ID);
        verify(userNotificationService, times(1)).sessionUpdate(USER_ID, MODULE);
        verify(mockWebSocketSessionList, times(1)).add(mockWebSocketSession);
        verify(mockSessionMap, never()).put(USER_ID, mockWebSocketSessionList);
    }

    @Test
    void fetchNotificationTest() throws Exception {
        var mockWebSocketSession = mock(WebSocketSession.class);
        var webSocketSessionList = List.of(mockWebSocketSession);
        doNothing().when(userNotificationService).trigger(USER_ID);

        var sessionNotifications = getSessionNotifications();
        when(userNotificationService.sessionUpdate(USER_ID, MODULE)).thenReturn(sessionNotifications);

        when(objectMapper.writeValueAsString(getNotificationModelList())).thenReturn(MAPPED_TEXT);
        doNothing().when(mockWebSocketSession).sendMessage(new TextMessage(MAPPED_TEXT));

        when(mockSessionMap.containsKey(USER_ID)).thenReturn(true);
        when(mockSessionMap.get(USER_ID)).thenReturn(webSocketSessionList);
        notificationWebSocketHandler.fetchNotification(USER_ID);

        verify(userNotificationService, times(1)).trigger(USER_ID);
        verify(userNotificationService, times(1)).sessionUpdate(USER_ID, MODULE);
        verify(mockWebSocketSession, times(1)).sendMessage(new TextMessage(MAPPED_TEXT));
    }

    @Test
    void broadcastOnEventTest() throws Exception {
        var mockWebSocketSession = mock(WebSocketSession.class);
        var webSocketSessionList = List.of(mockWebSocketSession);
        doNothing().when(userNotificationService).trigger(USER_ID);

        var sessionNotifications = getSessionNotifications();
        when(userNotificationService.sessionUpdate(USER_ID, MODULE)).thenReturn(sessionNotifications);

        when(objectMapper.writeValueAsString(getNotificationModelList())).thenReturn(MAPPED_TEXT);
        doNothing().when(mockWebSocketSession).sendMessage(new TextMessage(MAPPED_TEXT));

        // adding one entry to enter for each block
        mockSessionMap = new HashMap<>();
        mockSessionMap.put(USER_ID, webSocketSessionList);
        var sessionMapField = NotificationWebSocketHandler.class.getDeclaredField("sessionMap");
        sessionMapField.setAccessible(true);
        sessionMapField.set(notificationWebSocketHandler, mockSessionMap);

        notificationWebSocketHandler.broadcastOnEvent();

        verify(userNotificationService, times(1)).trigger(USER_ID);
        verify(userNotificationService, times(1)).sessionUpdate(USER_ID, MODULE);
        verify(mockWebSocketSession, times(1)).sendMessage(new TextMessage(MAPPED_TEXT));
    }

    @Test
    void afterConnectionClosedTest() throws Exception {
        var mockWebSocketSession = mock(WebSocketSession.class);
        var mockHttpHeaders = mock(HttpHeaders.class);
        var mockCloseStatus = mock(CloseStatus.class);

        when(mockWebSocketSession.getHandshakeHeaders()).thenReturn(mockHttpHeaders);
        when(mockHttpHeaders.get("authorization")).thenReturn(List.of(generateMockJwt(USER_ID)));

        when(mockSessionMap.containsKey(USER_ID)).thenReturn(true);
        when(mockSessionMap.get(USER_ID)).thenReturn(mockWebSocketSessionList);
        notificationWebSocketHandler.afterConnectionClosed(mockWebSocketSession, mockCloseStatus);

        verify(mockWebSocketSessionList, times(1)).remove(mockWebSocketSession);
    }

    // ─── Exception / catch-block tests ────────────────────────────────────────

    @Test
    void fetchNotification_shouldNotPropagateException_whenSendMessageThrows() throws Exception {
        var mockWebSocketSession = mock(WebSocketSession.class);
        var webSocketSessionList = List.of(mockWebSocketSession);
        doNothing().when(userNotificationService).trigger(USER_ID);

        var sessionNotifications = getSessionNotifications();
        when(userNotificationService.sessionUpdate(USER_ID, MODULE)).thenReturn(sessionNotifications);

        when(objectMapper.writeValueAsString(getNotificationModelList())).thenReturn(MAPPED_TEXT);
        doThrow(new RuntimeException("send failed")).when(mockWebSocketSession).sendMessage(new TextMessage(MAPPED_TEXT));

        when(mockSessionMap.containsKey(USER_ID)).thenReturn(true);
        when(mockSessionMap.get(USER_ID)).thenReturn(webSocketSessionList);

        // must not throw
        notificationWebSocketHandler.fetchNotification(USER_ID);

        verify(mockWebSocketSession, times(1)).sendMessage(new TextMessage(MAPPED_TEXT));
    }

    @Test
    void broadcastOnEvent_shouldNotPropagateException_whenSendMessageThrows() throws Exception {
        var mockWebSocketSession = mock(WebSocketSession.class);
        var webSocketSessionList = List.of(mockWebSocketSession);
        doNothing().when(userNotificationService).trigger(USER_ID);

        var sessionNotifications = getSessionNotifications();
        when(userNotificationService.sessionUpdate(USER_ID, MODULE)).thenReturn(sessionNotifications);

        when(objectMapper.writeValueAsString(getNotificationModelList())).thenReturn(MAPPED_TEXT);
        doThrow(new RuntimeException("broadcast send failed")).when(mockWebSocketSession).sendMessage(new TextMessage(MAPPED_TEXT));

        mockSessionMap = new HashMap<>();
        mockSessionMap.put(USER_ID, webSocketSessionList);
        var sessionMapField = NotificationWebSocketHandler.class.getDeclaredField("sessionMap");
        sessionMapField.setAccessible(true);
        sessionMapField.set(notificationWebSocketHandler, mockSessionMap);

        // must not throw
        notificationWebSocketHandler.broadcastOnEvent();

        verify(mockWebSocketSession, times(1)).sendMessage(new TextMessage(MAPPED_TEXT));
    }

    @Test
    void getUserID_shouldFallbackToSystemUser_whenAuthorizationHeaderHasMalformedJwt() throws Exception {
        // A token without a valid Base64-encoded JSON payload causes an exception inside getUserID.
        // The catch block swallows it and returns "SYSTEM", which means sessionMap is keyed by "SYSTEM".
        var mockWebSocketSession = mock(WebSocketSession.class);
        var mockHttpHeaders = mock(HttpHeaders.class);

        when(mockWebSocketSession.getHandshakeHeaders()).thenReturn(mockHttpHeaders);
        // malformed – payload part is not valid JSON after Base64 decode
        when(mockHttpHeaders.get("authorization")).thenReturn(List.of("header.!!!invalid-base64!!!.sig"));

        doNothing().when(userNotificationService).trigger("SYSTEM");
        when(userNotificationService.sessionUpdate("SYSTEM", MODULE)).thenReturn(new HashMap<>());
        when(objectMapper.writeValueAsString(List.of())).thenReturn("[]");
        doNothing().when(mockWebSocketSession).sendMessage(new TextMessage("[]"));

        when(mockSessionMap.containsKey("SYSTEM")).thenReturn(false);

        // must not throw; falls back to "SYSTEM" as userId
        notificationWebSocketHandler.afterConnectionEstablished(mockWebSocketSession);

        verify(userNotificationService, times(1)).trigger("SYSTEM");
        verify(mockSessionMap).put(eq("SYSTEM"), any());
    }

    private HashMap<Long, NotificationModel> getSessionNotifications() {
        var hashMap = new HashMap<Long, NotificationModel>();
        hashMap.put(1L, getNotificationModel());
        return hashMap;
    }

    private List<NotificationModel> getNotificationModelList() {
        return List.of(getNotificationModel());
    }

    private NotificationModel getNotificationModel() {
        return NotificationModel.builder()
                .brandId(1L).brandName("Test-Brand").count(10)
                .build();
    }
    
    private static String generateMockJwt(String userId) {
        String header = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes());
        String payload = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString(("{\"sub\":\"" + userId + "\",\"exp\":9999999999}").getBytes());
        String signature = "dummysignature";
        return header + "." + payload + "." + signature;
    }

}