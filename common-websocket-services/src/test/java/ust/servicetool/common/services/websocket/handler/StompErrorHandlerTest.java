package ust.servicetool.common.services.websocket.handler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import tools.jackson.databind.ObjectMapper;
import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.domain.error.mapper.ErrorMapper;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.AuthorizationException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.common.services.exception.code.DefaultExceptionCode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StompErrorHandlerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private ErrorMapper errorMapper;

    private StompErrorHandler stompErrorHandler;
    private Message<byte[]> clientMessage;

    @BeforeEach
    void setUp() {
        stompErrorHandler = new StompErrorHandler(errorMapper, objectMapper);
        clientMessage = MessageBuilder.withPayload(new byte[0]).build();
    }

    @Test
    void handleClientMessageProcessingError_shouldReturnErrorFrameWithCode_whenAbstractExceptionIsThrown()
            throws Exception {
        var accessException = new AccessException(AccessExceptionCode.ACCESS_DENIED);
        when(errorMapper.buildErrorDto(accessException, HttpStatus.FORBIDDEN))
                .thenReturn(buildErrorDto(AccessExceptionCode.ACCESS_DENIED.getCode()));

        var errorMessage = stompErrorHandler.handleClientMessageProcessingError(clientMessage,
                new MessageDeliveryException(clientMessage, accessException));

        assertErrorFrame(errorMessage, AccessExceptionCode.ACCESS_DENIED.getCode());
    }

    @Test
    void handleClientMessageProcessingError_shouldReturnErrorFrameWithCode_whenTokenIsInvalid() throws Exception {
        when(errorMapper.buildErrorDto(AccessExceptionCode.INVALID_TOKEN, HttpStatus.UNAUTHORIZED))
                .thenReturn(buildErrorDto(AccessExceptionCode.INVALID_TOKEN.getCode()));

        var errorMessage = stompErrorHandler.handleClientMessageProcessingError(clientMessage,
                new MessageDeliveryException(clientMessage,
                        new AuthorizationException(AccessExceptionCode.INVALID_TOKEN)));

        assertErrorFrame(errorMessage, AccessExceptionCode.INVALID_TOKEN.getCode());
    }

    @Test
    void handleClientMessageProcessingError_shouldReturnUnhandledErrorFrame_whenExceptionIsUnexpected()
            throws Exception {
        when(errorMapper.buildErrorDto(DefaultExceptionCode.UNHANDLED_ERROR, HttpStatus.INTERNAL_SERVER_ERROR))
                .thenReturn(buildErrorDto(DefaultExceptionCode.UNHANDLED_ERROR.getCode()));

        var errorMessage = stompErrorHandler.handleClientMessageProcessingError(clientMessage,
                new MessageDeliveryException(clientMessage, new IllegalStateException("Unexpected")));

        assertErrorFrame(errorMessage, DefaultExceptionCode.UNHANDLED_ERROR.getCode());
    }

    private ErrorDto buildErrorDto(String code) {
        return ErrorDto.builder()
                .code(code)
                .build();
    }

    private void assertErrorFrame(Message<byte[]> errorMessage, String code) throws Exception {
        assertThat(errorMessage).isNotNull();
        var accessor = StompHeaderAccessor.wrap(errorMessage);
        assertThat(accessor.getCommand()).isEqualTo(StompCommand.ERROR);
        assertThat(accessor.getMessage()).isEqualTo(code);
        assertThat(objectMapper.readTree(errorMessage.getPayload()).path("code").asText()).isEqualTo(code);
    }
}
