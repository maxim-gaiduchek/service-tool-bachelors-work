package ust.servicetool.common.services.websocket.configuration;

import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.configuration.properties.CorsProperties;
import ust.servicetool.common.security.constant.JwtTokensConstants;
import ust.servicetool.common.security.service.JwtProvider;
import ust.servicetool.common.security.utils.JwtUtils;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.common.services.websocket.handler.StompErrorHandler;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Configuration
@EnableWebSocketMessageBroker
@EnableWebSocket
@RequiredArgsConstructor
@Profile("!local & !local_to_dev & !test")
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private static final String BEARER_TOKEN_PREFIX = JwtTokensConstants.JWT_TOKEN_TYPE + StringUtils.SPACE;

    private static final String APP_DESTINATION_PREFIX = "/app";
    private static final String WEBSOCKET_DESTINATION_PREFIX = "/websocket";
    private static final String USERS_DESTINATION_PREFIX = "/users";
    private static final String GENERAL_DESTINATION_PREFIX = "/general";
    private static final long HEARTBEAT_MILLIS = 10_000;

    private final JwtProvider jwtProvider;
    private final StompErrorHandler stompErrorHandler;
    private final CorsProperties corsProperties;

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
        var allowedOrigins = toArray(corsProperties.getAllowedOrigins());
        var allowedOriginPatterns = toArray(corsProperties.getAllowedOriginPatterns());
        registry.addEndpoint(WEBSOCKET_DESTINATION_PREFIX)
                .setAllowedOrigins(allowedOrigins)
                .setAllowedOriginPatterns(allowedOriginPatterns)
                .withSockJS();
        registry.addEndpoint(WEBSOCKET_DESTINATION_PREFIX)
                .setAllowedOrigins(allowedOrigins)
                .setAllowedOriginPatterns(allowedOriginPatterns);
        registry.setErrorHandler(stompErrorHandler);
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(
                new ChannelInterceptor() {
                    @Override
                    public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
                        var accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
                        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
                            onConnect(accessor);
                        } else if (accessor != null && StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
                            onSubscribe(accessor);
                        } else if (accessor != null && StompCommand.SEND.equals(accessor.getCommand())) {
                            onSend(accessor);
                        }
                        return message;
                    }
                });
    }

    private static String[] toArray(List<String> values) {
        return CollectionUtils.emptyIfNull(values).toArray(String[]::new);
    }

    private void onConnect(StompHeaderAccessor accessor) {
        var authToken = fetchToken(accessor);
        jwtProvider.validateAccessToken(authToken);
        var claims = jwtProvider.getAccessClaims(authToken);
        var jwtInfoToken = JwtUtils.generate(claims);
        jwtInfoToken.setAuthenticated(true);
        accessor.setUser(jwtInfoToken);
    }

    private String fetchToken(StompHeaderAccessor accessor) {
        return Optional.ofNullable(accessor.getFirstNativeHeader(HttpHeaders.AUTHORIZATION))
                .filter(StringUtils::isNotBlank)
                .filter(token -> token.startsWith(BEARER_TOKEN_PREFIX))
                .map(bearer -> bearer.substring(BEARER_TOKEN_PREFIX.length()))
                .orElse(null);
    }

    private void onSubscribe(StompHeaderAccessor accessor) {
        var destination = accessor.getDestination();
        if (StringUtils.isNotBlank(destination) && destination.startsWith(USERS_DESTINATION_PREFIX)) {
            onUserSubscribe(accessor, destination);
        }
        if (StringUtils.isNotBlank(destination) && destination.startsWith(GENERAL_DESTINATION_PREFIX)) {
            onGeneralSubscribe(accessor);
        }
    }

    private void onUserSubscribe(StompHeaderAccessor accessor, String destination) {
        var userId = fetchUserId(destination);
        var user = (JwtAuthentication) accessor.getUser();
        if (!Objects.requireNonNull(user).getUserId().equals(userId)) {
            throw new AccessException(AccessExceptionCode.ACCESS_DENIED);
        }
    }

    private Long fetchUserId(String destination) {
        return Long.parseLong(destination.split("/")[2]);
    }

    private void onSend(StompHeaderAccessor accessor) {
        var destination = accessor.getDestination();
        if (StringUtils.isBlank(destination) || !destination.startsWith(APP_DESTINATION_PREFIX + "/")) {
            throw new AccessException(AccessExceptionCode.ACCESS_DENIED);
        }
    }

    private void onGeneralSubscribe(StompHeaderAccessor accessor) {
        var user = (JwtAuthentication) accessor.getUser();
        if (user == null || !user.isAuthenticated()) {
            throw new AccessException(AccessExceptionCode.ACCESS_DENIED);
        }
    }
}
