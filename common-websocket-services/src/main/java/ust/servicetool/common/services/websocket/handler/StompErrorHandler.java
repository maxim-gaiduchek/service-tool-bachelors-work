package ust.servicetool.common.services.websocket.handler;

import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.domain.error.mapper.ErrorMapper;
import ust.servicetool.common.services.exception.AbstractException;
import ust.servicetool.common.services.exception.AuthorizationException;
import ust.servicetool.common.services.exception.code.DefaultExceptionCode;
import ust.servicetool.common.services.exception.handler.ExceptionStatusResolver;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.StompSubProtocolErrorHandler;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class StompErrorHandler extends StompSubProtocolErrorHandler {

    private final ErrorMapper errorMapper;
    private final ObjectMapper objectMapper;

    @SneakyThrows
    @Override
    public Message<byte[]> handleClientMessageProcessingError(Message<byte[]> clientMessage, @NonNull Throwable ex) {
        var exception = Optional.ofNullable(ex.getCause()).orElse(ex);
        var errorDto = buildErrorDto(exception);
        var headerAccessor = StompHeaderAccessor.create(StompCommand.ERROR);
        headerAccessor.setMessage(errorDto.getCode());
        headerAccessor.setLeaveMutable(true);
        var errorPayload = objectMapper.writeValueAsBytes(errorDto);
        return MessageBuilder.createMessage(errorPayload, headerAccessor.getMessageHeaders());
    }

    private ErrorDto buildErrorDto(Throwable exception) {
        if (exception instanceof AbstractException abstractException) {
            var exceptionCode = abstractException.getExceptionCode();
            log.warn("WebSocket AbstractException: code={}, description={}", exceptionCode.getCode(),
                    exceptionCode.getDescription());
            return errorMapper.buildErrorDto(abstractException,
                    ExceptionStatusResolver.resolveStatus(abstractException));
        }
        if (exception instanceof AuthorizationException authorizationException) {
            var exceptionCode = authorizationException.getExceptionCode();
            log.warn("WebSocket AuthorizationException: code={}", exceptionCode.getCode());
            return errorMapper.buildErrorDto(exceptionCode, HttpStatus.UNAUTHORIZED);
        }
        log.error("Unexpected WebSocket exception", exception);
        return errorMapper.buildErrorDto(DefaultExceptionCode.UNHANDLED_ERROR, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
