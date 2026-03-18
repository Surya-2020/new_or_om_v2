package com.mercedesbenz.om.external;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistration;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@ExtendWith(MockitoExtension.class)
class WebSocketConfigTest {

    @Mock
    private NotificationWebSocketHandler notificationWebSocketHandler;

    @InjectMocks
    private WebSocketConfig webSocketConfig;

    @Test
    void notifiactaionWebSocketHandler_shouldReturnInjectedHandler() {
        WebSocketHandler result = webSocketConfig.notifiactaionWebSocketHandler();

        assertThat(result).isSameAs(notificationWebSocketHandler);
    }

    @Test
    void registerWebSocketHandlers_shouldRegisterHandlerOnCorrectPath() {
        WebSocketHandlerRegistry registry = mock(WebSocketHandlerRegistry.class);
        WebSocketHandlerRegistration registration = mock(WebSocketHandlerRegistration.class);

        when(registry.addHandler(any(WebSocketHandler.class), eq("/api/extsocket")))
                .thenReturn(registration);
        when(registration.setAllowedOrigins("*")).thenReturn(registration);

        webSocketConfig.registerWebSocketHandlers(registry);

        verify(registry).addHandler(notificationWebSocketHandler, "/api/extsocket");
        verify(registration).setAllowedOrigins("*");
    }
}
