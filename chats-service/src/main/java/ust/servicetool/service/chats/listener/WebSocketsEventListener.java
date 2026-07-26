package ust.servicetool.service.chats.listener;

import ust.servicetool.common.security.authentication.JwtAuthentication;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Slf4j
@Component
@AllArgsConstructor
public class WebSocketsEventListener {

    @EventListener
    public void onWebSocketConnection(SessionConnectedEvent event) {
        var headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        var authentication = (JwtAuthentication) headerAccessor.getUser();
        if (authentication != null) {
            Long userId = authentication.getUserId();
            log.info("New connection for user {}: {}", userId, event);
        } else {
            log.info("New connection (unauthenticated): {}", event);
        }
    }

    @EventListener
    public void onWebSocketDisconnection(SessionDisconnectEvent event) {
        var headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        var authentication = (JwtAuthentication) headerAccessor.getUser();
        if (authentication != null) {
            Long userId = authentication.getUserId();
            log.info("Client disconnected for user {}: {}", userId, event);
        } else {
            log.info("Client disconnected (unauthenticated): {}", event);
        }
    }
}
