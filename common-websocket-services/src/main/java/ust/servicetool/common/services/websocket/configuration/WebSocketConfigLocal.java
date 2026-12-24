package ust.servicetool.common.services.websocket.configuration;

import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.websocket.handler.StompErrorHandler;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.Objects;
import java.util.Set;

@Slf4j
@Configuration
@EnableWebSocketMessageBroker
@EnableWebSocket
@RequiredArgsConstructor
@Profile("local | local_to_dev | test")
public class WebSocketConfigLocal implements WebSocketMessageBrokerConfigurer {

    private static final String APP_DESTINATION_PREFIX = "/app";
    private static final String WEBSOCKET_DESTINATION_PREFIX = "/websocket";
    private static final String USERS_DESTINATION_PREFIX = "/users";
    private static final String GENERAL_DESTINATION_PREFIX = "/general";
    private static final long HEARTBEAT_MILLIS = 10_000;

    private final StompErrorHandler stompErrorHandler;

    private TaskScheduler messageBrokerTaskScheduler;

    @Autowired
    public void setMessageBrokerTaskScheduler(
            @Lazy @Qualifier("messageBrokerTaskScheduler") TaskScheduler messageBrokerTaskScheduler) {
        this.messageBrokerTaskScheduler = messageBrokerTaskScheduler;
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker(USERS_DESTINATION_PREFIX, GENERAL_DESTINATION_PREFIX)
                .setHeartbeatValue(new long[]{HEARTBEAT_MILLIS, HEARTBEAT_MILLIS})
                .setTaskScheduler(messageBrokerTaskScheduler);
        config.setUserDestinationPrefix(USERS_DESTINATION_PREFIX);
        config.setApplicationDestinationPrefixes(APP_DESTINATION_PREFIX);
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint(WEBSOCKET_DESTINATION_PREFIX)
                .setAllowedOriginPatterns(CorsConfiguration.ALL)
                .withSockJS();
        registry.addEndpoint(WEBSOCKET_DESTINATION_PREFIX)
                .setAllowedOriginPatterns(CorsConfiguration.ALL);
        registry.setErrorHandler(stompErrorHandler);
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
                var accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
                if (Objects.nonNull(accessor) && StompCommand.CONNECT.equals(accessor.getCommand())) {
                    var jwtInfoToken = JwtAuthentication.builder()
                            .login("Test Login")
                            .userId(1L)
                            .roles(Set.of(Role.values()))
                            .authenticated(true)
                            .build();
                    accessor.setUser(jwtInfoToken);
                }
                return message;
            }
        });
    }
}
