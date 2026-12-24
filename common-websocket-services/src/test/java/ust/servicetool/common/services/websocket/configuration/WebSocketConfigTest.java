package ust.servicetool.common.services.websocket.configuration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageBuilder;
import ust.servicetool.common.security.configuration.properties.CorsProperties;
import ust.servicetool.common.security.service.JwtProvider;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.common.services.websocket.handler.StompErrorHandler;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class WebSocketConfigTest {

    @Mock
    private JwtProvider jwtProvider;
    @Mock
    private StompErrorHandler stompErrorHandler;
    @Mock
    private MessageChannel channel;

    private ChannelInterceptor interceptor;

    @BeforeEach
    void setUp() {
        var registration = new InspectableChannelRegistration();
        new WebSocketConfig(jwtProvider, stompErrorHandler, new CorsProperties())
                .configureClientInboundChannel(registration);
        interceptor = registration.interceptors().getFirst();
    }

    @Test
    void preSend_shouldPassMessage_whenSendDestinationIsApplicationDestination() {
        var message = buildSendMessage("/app/chats/message.send");

        assertThat(interceptor.preSend(message, channel)).isSameAs(message);
    }

    @Test
    void preSend_shouldThrowAccessException_whenSendDestinationIsUserDestination() {
        var message = buildSendMessage("/users/1/chats");

        assertThatThrownBy(() -> interceptor.preSend(message, channel))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.ACCESS_DENIED);
    }

    @Test
    void preSend_shouldThrowAccessException_whenSendDestinationIsGeneralDestination() {
        var message = buildSendMessage("/general/updates");

        assertThatThrownBy(() -> interceptor.preSend(message, channel))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.ACCESS_DENIED);
    }

    @Test
    void preSend_shouldThrowAccessException_whenSendDestinationOnlyStartsLikeApplicationPrefix() {
        var message = buildSendMessage("/application/chats");

        assertThatThrownBy(() -> interceptor.preSend(message, channel))
                .isInstanceOf(AccessException.class);
    }

    @Test
    void preSend_shouldThrowAccessException_whenSendDestinationIsMissing() {
        var message = buildSendMessage(null);

        assertThatThrownBy(() -> interceptor.preSend(message, channel))
                .isInstanceOf(AccessException.class);
    }

    private Message<byte[]> buildSendMessage(String destination) {
        var accessor = StompHeaderAccessor.create(StompCommand.SEND);
        accessor.setDestination(destination);
        accessor.setLeaveMutable(true);
        return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    }

    private static class InspectableChannelRegistration extends ChannelRegistration {

        List<ChannelInterceptor> interceptors() {
            return getInterceptors();
        }
    }
}
