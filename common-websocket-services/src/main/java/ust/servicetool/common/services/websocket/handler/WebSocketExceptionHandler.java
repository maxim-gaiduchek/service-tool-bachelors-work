package ust.servicetool.common.services.websocket.handler;

import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.domain.error.mapper.ErrorMapper;
import ust.servicetool.common.services.exception.AbstractException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.common.services.exception.code.DefaultExceptionCode;
import ust.servicetool.common.services.exception.code.ValidationExceptionCode;
import ust.servicetool.common.services.exception.handler.ExceptionStatusResolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.converter.MessageConversionException;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;

import java.security.Principal;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class WebSocketExceptionHandler {

    public static final String ERRORS_DESTINATION = "/errors";

    private final ErrorMapper errorMapper;
    private final SimpMessageSendingOperations messagingTemplate;

    @MessageExceptionHandler(AbstractException.class)
    public void handleAbstractException(AbstractException exception, Principal principal) {
        var status = ExceptionStatusResolver.resolveStatus(exception);
        if (status.is5xxServerError()) {
            log.error("WebSocket message processing failed", exception);
        }
        sendToUser(principal, errorMapper.buildErrorDto(exception, status));
    }

    @MessageExceptionHandler(MethodArgumentNotValidException.class)
    public void handleMethodArgumentNotValidException(MethodArgumentNotValidException exception,
                                                      Principal principal) {
        var bindingResult = exception.getBindingResult();
        var errorDto = bindingResult == null
                ? errorMapper.buildErrorDto(ValidationExceptionCode.INVALID_DTO, HttpStatus.BAD_REQUEST)
                : errorMapper.buildErrorDto(bindingResult, ValidationExceptionCode.INVALID_DTO, HttpStatus.BAD_REQUEST);
        sendToUser(principal, errorDto);
    }

    @MessageExceptionHandler(MessageConversionException.class)
    public void handleMessageConversionException(Principal principal) {
        sendToUser(principal, errorMapper.buildErrorDto(ValidationExceptionCode.MALFORMED_REQUEST_BODY,
                HttpStatus.BAD_REQUEST));
    }

    @MessageExceptionHandler(AccessDeniedException.class)
    public void handleAccessDeniedException(Principal principal) {
        sendToUser(principal, errorMapper.buildErrorDto(AccessExceptionCode.ACCESS_DENIED, HttpStatus.FORBIDDEN));
    }

    @MessageExceptionHandler(Exception.class)
    public void handleException(Exception exception, Principal principal) {
        log.error("Unexpected WebSocket message processing exception", exception);
        sendToUser(principal, errorMapper.buildErrorDto(DefaultExceptionCode.UNHANDLED_ERROR,
                HttpStatus.INTERNAL_SERVER_ERROR));
    }

    private void sendToUser(Principal principal, ErrorDto errorDto) {
        if (!(principal instanceof JwtAuthentication authentication) || authentication.getUserId() == null) {
            log.warn("Cannot send WebSocket error {} to an unauthenticated session", errorDto.getCode());
            return;
        }
        messagingTemplate.convertAndSendToUser(authentication.getUserId().toString(), ERRORS_DESTINATION, errorDto);
    }
}
