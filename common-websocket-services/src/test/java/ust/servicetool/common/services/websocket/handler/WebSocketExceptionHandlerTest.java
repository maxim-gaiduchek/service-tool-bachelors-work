package ust.servicetool.common.services.websocket.handler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.converter.MessageConversionException;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.domain.error.mapper.ErrorMapper;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.common.services.exception.code.DefaultExceptionCode;
import ust.servicetool.common.services.exception.code.ValidationExceptionCode;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WebSocketExceptionHandlerTest {

    private static final Long USER_ID = 5L;

    @Mock
    private ErrorMapper errorMapper;
    @Mock
    private SimpMessageSendingOperations messagingTemplate;

    private WebSocketExceptionHandler webSocketExceptionHandler;
    private JwtAuthentication principal;
    private ErrorDto errorDto;

    @BeforeEach
    void setUp() {
        webSocketExceptionHandler = new WebSocketExceptionHandler(errorMapper, messagingTemplate);
        principal = new JwtAuthentication();
        principal.setUserId(USER_ID);
        errorDto = ErrorDto.builder()
                .code("TEST-ERR-001")
                .build();
    }

    @Test
    void handleAbstractException_shouldSendForbiddenErrorToUser_whenAccessIsDenied() {
        var exception = new AccessException(AccessExceptionCode.ACCESS_DENIED);
        when(errorMapper.buildErrorDto(exception, HttpStatus.FORBIDDEN)).thenReturn(errorDto);

        webSocketExceptionHandler.handleAbstractException(exception, principal);

        verifyErrorSentToUser();
    }

    @Test
    void handleAbstractException_shouldSendNotFoundErrorToUser_whenEntityDoesNotExist() {
        var exception = new EntityNotFoundException(DefaultExceptionCode.UNHANDLED_ERROR);
        when(errorMapper.buildErrorDto(exception, HttpStatus.NOT_FOUND)).thenReturn(errorDto);

        webSocketExceptionHandler.handleAbstractException(exception, principal);

        verifyErrorSentToUser();
    }

    @Test
    void handleMessageConversionException_shouldSendMalformedRequestBodyError() {
        when(errorMapper.buildErrorDto(ValidationExceptionCode.MALFORMED_REQUEST_BODY, HttpStatus.BAD_REQUEST))
                .thenReturn(errorDto);

        webSocketExceptionHandler.handleMessageConversionException(principal);

        verifyErrorSentToUser();
    }

    @Test
    void handleAccessDeniedException_shouldSendAccessDeniedError() {
        when(errorMapper.buildErrorDto(AccessExceptionCode.ACCESS_DENIED, HttpStatus.FORBIDDEN)).thenReturn(errorDto);

        webSocketExceptionHandler.handleAccessDeniedException(principal);

        verifyErrorSentToUser();
    }

    @Test
    void handleException_shouldSendUnhandledError_whenExceptionIsUnexpected() {
        when(errorMapper.buildErrorDto(DefaultExceptionCode.UNHANDLED_ERROR, HttpStatus.INTERNAL_SERVER_ERROR))
                .thenReturn(errorDto);

        webSocketExceptionHandler.handleException(new MessageConversionException("Unexpected"), principal);

        verifyErrorSentToUser();
    }

    @Test
    void handleException_shouldNotSendError_whenPrincipalIsNotJwtAuthentication() {
        when(errorMapper.buildErrorDto(DefaultExceptionCode.UNHANDLED_ERROR, HttpStatus.INTERNAL_SERVER_ERROR))
                .thenReturn(errorDto);

        webSocketExceptionHandler.handleException(new IllegalStateException("Unexpected"),
                new UsernamePasswordAuthenticationToken("user", null));

        verify(messagingTemplate, never()).convertAndSendToUser(anyString(), anyString(), any());
    }

    @Test
    void handleException_shouldNotSendError_whenPrincipalIsMissing() {
        when(errorMapper.buildErrorDto(DefaultExceptionCode.UNHANDLED_ERROR, HttpStatus.INTERNAL_SERVER_ERROR))
                .thenReturn(errorDto);

        webSocketExceptionHandler.handleException(new IllegalStateException("Unexpected"), null);

        verifyNoInteractions(messagingTemplate);
    }

    private void verifyErrorSentToUser() {
        verify(messagingTemplate).convertAndSendToUser(USER_ID.toString(),
                WebSocketExceptionHandler.ERRORS_DESTINATION, errorDto);
    }
}
