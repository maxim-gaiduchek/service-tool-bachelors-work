package ust.servicetool.common.services.exception.handler;

import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.domain.error.mapper.ErrorMapper;
import ust.servicetool.common.services.exception.AbstractException;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.AuthorizationException;
import ust.servicetool.common.services.exception.ClientException;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.FileUploadExceptionException;
import ust.servicetool.common.services.exception.MinioException;
import ust.servicetool.common.services.exception.StateConflictException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.common.services.exception.code.DefaultExceptionCode;
import ust.servicetool.common.services.exception.code.ValidationExceptionCode;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Optional;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class RestResponseExceptionHandler extends ResponseEntityExceptionHandler {

    private final ErrorMapper errorMapper;

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleException(Exception exception) {
        log.error("Unexpected exception", exception);
        var errorDto = errorMapper.buildErrorDto(DefaultExceptionCode.UNHANDLED_ERROR, HttpStatus.INTERNAL_SERVER_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorDto);
    }

    @ExceptionHandler(AbstractException.class)
    public ResponseEntity<ErrorDto> handleAbstractException(AbstractException exception) {
        log.error("Unexpected AbstractException", exception);
        var errorDto = errorMapper.buildErrorDto(exception, HttpStatus.INTERNAL_SERVER_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorDto);
    }

    @ExceptionHandler(AccessException.class)
    public ResponseEntity<ErrorDto> handleAccessException(AbstractException exception) {
        var errorDto = errorMapper.buildErrorDto(exception, HttpStatus.FORBIDDEN);
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(errorDto);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorDto> handleEntityNotFoundException(AbstractException exception) {
        var errorDto = errorMapper.buildErrorDto(exception, HttpStatus.NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(errorDto);
    }

    @ExceptionHandler(StateConflictException.class)
    public ResponseEntity<ErrorDto> handleStateConflictException(AbstractException exception) {
        var errorDto = errorMapper.buildErrorDto(exception, HttpStatus.CONFLICT);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(errorDto);
    }

    @ExceptionHandler({ValidationException.class})
    public ResponseEntity<ErrorDto> handleBadRequestExceptions(AbstractException exception) {
        var errorDto = errorMapper.buildErrorDto(exception, HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(errorDto);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDto> handleAccessDeniedException() {
        var errorDto = errorMapper.buildErrorDto(AccessExceptionCode.ACCESS_DENIED, HttpStatus.FORBIDDEN);
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(errorDto);
    }

    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<ErrorDto> handleAuthorizationException(AuthorizationException exception) {
        var errorDto = errorMapper.buildErrorDto(exception.getExceptionCode(), HttpStatus.FORBIDDEN);
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(errorDto);
    }

    @ExceptionHandler(ClientException.class)
    public ResponseEntity<String> handleClientException(ClientException clientException) {
        var errorBody = clientException.getErrorBody();
        var status = clientException.getStatus();
        var statusCode = Optional.ofNullable(HttpStatus.resolve(status))
                .orElse(HttpStatus.INTERNAL_SERVER_ERROR);
        return ResponseEntity.status(statusCode)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorBody);
    }

    @ExceptionHandler(MinioException.class) // TODO do it in extended component
    public ResponseEntity<ErrorDto> handleAbstractException(MinioException exception) {
        log.error("MinIO Exception", exception.getTargetException());
        var errorDto = errorMapper.buildErrorDto(exception, HttpStatus.INTERNAL_SERVER_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorDto);
    }

    @ExceptionHandler(FileUploadExceptionException.class)
    public ResponseEntity<ErrorDto> handleFileUploadExceptionException(FileUploadExceptionException exception) {
        var errorDto = errorMapper.buildErrorDto(exception, HttpStatus.INTERNAL_SERVER_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorDto);
    }

    @Override
    public ResponseEntity<Object> handleMethodArgumentNotValid(@NonNull MethodArgumentNotValidException exception,
                                                               @NonNull HttpHeaders headers,
                                                               @NonNull HttpStatusCode status,
                                                               @NonNull WebRequest request) {
        var errorDto = errorMapper.buildErrorDto(exception, ValidationExceptionCode.INVALID_DTO, HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(errorDto);
    }
}
