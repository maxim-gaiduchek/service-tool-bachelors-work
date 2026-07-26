package ust.servicetool.common.services.websocket.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.error.mapper.ErrorMapper;
import ust.servicetool.common.services.exception.AbstractException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.messaging.StompSubProtocolErrorHandler;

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

    private final ErrorMapper errorMapper;
    private final ObjectMapper objectMapper;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker(USERS_DESTINATION_PREFIX, GENERAL_DESTINATION_PREFIX);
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
        registry.setErrorHandler(new StompSubProtocolErrorHandler() {
            @SneakyThrows
            @Override
            public Message<byte[]> handleClientMessageProcessingError(Message<byte[]> clientMessage, @NonNull Throwable ex) {
                var headerAccessor = StompHeaderAccessor.create(StompCommand.ERROR);
                var exception = ex.getCause();
                if (exception instanceof AbstractException abstractException) {
                    var exceptionCode = abstractException.getExceptionCode();
                    var errorDto = errorMapper.buildErrorDto(abstractException);
                    var errorPayload = objectMapper.writeValueAsBytes(errorDto);
                    headerAccessor.setMessage(exceptionCode.getCode());
                    headerAccessor.setLeaveMutable(true);
                    log.error("WebSocket AbstractException: code={}, description={}", exceptionCode.getCode(),
                            exceptionCode.getDescription());
                    return MessageBuilder.createMessage(errorPayload, headerAccessor.getMessageHeaders());
                }
                return null;
            }
        });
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
