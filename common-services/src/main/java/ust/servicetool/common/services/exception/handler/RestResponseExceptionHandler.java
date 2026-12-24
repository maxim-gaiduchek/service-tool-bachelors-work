package ust.servicetool.common.services.exception.handler;

import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;
import ust.servicetool.common.services.domain.error.dto.param.ObjectErrorParamDto;
import ust.servicetool.common.services.domain.error.mapper.AbstractErrorParamMapper;
import ust.servicetool.common.services.domain.error.mapper.ErrorMapper;
import ust.servicetool.common.services.exception.AbstractException;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.AuthorizationException;
import ust.servicetool.common.services.exception.ClientException;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.FileUploadExceptionException;
import ust.servicetool.common.services.exception.FileStorageException;
import ust.servicetool.common.services.exception.StateConflictException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.common.services.exception.code.ClientExceptionCode;
import ust.servicetool.common.services.exception.code.DefaultExceptionCode;
import ust.servicetool.common.services.exception.code.ExceptionCode;
import ust.servicetool.common.services.exception.code.PersistenceExceptionCode;
import ust.servicetool.common.services.exception.code.RequestExceptionCode;
import ust.servicetool.common.services.exception.code.ValidationExceptionCode;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import feign.RetryableException;
import feign.Target;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.TypeMismatchException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.servlet.autoconfigure.MultipartProperties;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.jpa.JpaObjectRetrievalFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestCookieException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class RestResponseExceptionHandler extends ResponseEntityExceptionHandler {

    private static final int MAX_LOGGED_BODY_LENGTH = 1000;
    private static final String MEGABYTES_SUFFIX = "MB";

    private final ErrorMapper errorMapper;
    private final AbstractErrorParamMapper errorParamMapper;
    private final ObjectProvider<MultipartProperties> multipartProperties;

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
        var errorDto = errorMapper.buildErrorDto(exception.getExceptionCode(), HttpStatus.UNAUTHORIZED);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(errorDto);
    }

    @ExceptionHandler(ClientException.class)
    public ResponseEntity<?> handleClientException(ClientException exception) {
        var serviceName = exception.getServiceName();
        var errorCode = exception.getErrorCode();
        if (errorCode == null) {
            log.error("Service {} returned an invalid error response: status={}, body={}", serviceName,
                    exception.getStatus(), StringUtils.abbreviate(exception.getErrorBody(), MAX_LOGGED_BODY_LENGTH));
            return buildErrorResponse(ClientExceptionCode.INVALID_SERVICE_RESPONSE, HttpStatus.BAD_GATEWAY,
                    serviceName);
        }
        if (AccessExceptionCode.X_API_KEY_REQUIRED.getCode().equals(errorCode)) {
            log.error("Internal request to service {} was rejected: status={}", serviceName, exception.getStatus());
            return buildErrorResponse(ClientExceptionCode.INTERNAL_REQUEST_REJECTED, HttpStatus.BAD_GATEWAY,
                    serviceName);
        }
        var status = Optional.ofNullable(HttpStatus.resolve(exception.getStatus()))
                .orElse(HttpStatus.INTERNAL_SERVER_ERROR);
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(exception.getErrorBody());
    }

    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<ErrorDto> handleRetryableException(RetryableException exception) {
        var serviceName = fetchServiceName(exception);
        log.error("Service {} is unavailable", serviceName, exception);
        return buildErrorResponse(ClientExceptionCode.SERVICE_UNAVAILABLE, HttpStatus.SERVICE_UNAVAILABLE,
                serviceName);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorDto> handleFeignException(FeignException exception) {
        var serviceName = fetchServiceName(exception);
        log.error("Request to service {} failed", serviceName, exception);
        return buildErrorResponse(ClientExceptionCode.INVALID_SERVICE_RESPONSE, HttpStatus.BAD_GATEWAY,
                serviceName);
    }

    @ExceptionHandler(FileStorageException.class)
    public ResponseEntity<ErrorDto> handleAbstractException(FileStorageException exception) {
        log.error("File Storage Exception", exception.getTargetException());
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

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDto> handleDataIntegrityViolationException(DataIntegrityViolationException exception) {
        log.warn("Data integrity violation", exception);
        return buildErrorResponse(PersistenceExceptionCode.DATA_INTEGRITY_VIOLATION, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorDto> handleOptimisticLockingFailureException(
            OptimisticLockingFailureException exception) {
        log.warn("Concurrent modification", exception);
        return buildErrorResponse(PersistenceExceptionCode.CONCURRENT_MODIFICATION, HttpStatus.CONFLICT);
    }

    @ExceptionHandler({jakarta.persistence.EntityNotFoundException.class, JpaObjectRetrievalFailureException.class})
    public ResponseEntity<ErrorDto> handleReferencedEntityNotFoundException(Exception exception) {
        log.warn("Referenced entity does not exist", exception);
        return buildErrorResponse(PersistenceExceptionCode.REFERENCED_ENTITY_DOES_NOT_EXIST, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorDto> handleConstraintViolationException(ConstraintViolationException exception) {
        var errorDto = errorMapper.buildErrorDto(ValidationExceptionCode.INVALID_DTO, HttpStatus.BAD_REQUEST);
        errorDto.setErrors(buildConstraintViolationErrors(exception));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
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

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(@NonNull Exception exception,
                                                             Object body,
                                                             @NonNull HttpHeaders headers,
                                                             @NonNull HttpStatusCode statusCode,
                                                             @NonNull WebRequest request) {
        if (request instanceof ServletWebRequest servletWebRequest && servletWebRequest.getResponse() != null
            && servletWebRequest.getResponse().isCommitted()) {
            return null;
        }
        var status = Optional.ofNullable(HttpStatus.resolve(statusCode.value()))
                .orElse(HttpStatus.INTERNAL_SERVER_ERROR);
        if (status.is5xxServerError()) {
            log.error("Request processing failed", exception);
        }
        var errorDto = buildStandardErrorDto(exception, status);
        return ResponseEntity.status(status)
                .headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDto);
    }

    private ErrorDto buildStandardErrorDto(Exception exception, HttpStatus status) {
        return switch (exception) {
            case HttpMessageNotReadableException ignored ->
                    buildErrorDto(ValidationExceptionCode.MALFORMED_REQUEST_BODY, status);
            case MethodArgumentTypeMismatchException e ->
                    buildErrorDto(ValidationExceptionCode.INVALID_PARAMETER, status, e.getName());
            case TypeMismatchException e ->
                    buildErrorDto(ValidationExceptionCode.INVALID_PARAMETER, status, e.getPropertyName());
            case MissingServletRequestParameterException e ->
                    buildErrorDto(ValidationExceptionCode.MISSING_PARAMETER, status, e.getParameterName());
            case MissingServletRequestPartException e ->
                    buildErrorDto(ValidationExceptionCode.MISSING_PARAMETER, status, e.getRequestPartName());
            case MissingRequestHeaderException e ->
                    buildErrorDto(ValidationExceptionCode.MISSING_PARAMETER, status, e.getHeaderName());
            case MissingRequestCookieException e ->
                    buildErrorDto(ValidationExceptionCode.MISSING_PARAMETER, status, e.getCookieName());
            case ServletRequestBindingException ignored when status.is4xxClientError() ->
                    buildErrorDto(ValidationExceptionCode.MISSING_PARAMETER, status);
            case HandlerMethodValidationException ignored -> buildErrorDto(ValidationExceptionCode.INVALID_DTO, status);
            case MaxUploadSizeExceededException ignored ->
                    buildErrorDto(RequestExceptionCode.PAYLOAD_TOO_LARGE, status, fetchMaxFileSize());
            case HttpRequestMethodNotSupportedException e ->
                    buildErrorDto(RequestExceptionCode.METHOD_NOT_SUPPORTED, status, e.getMethod());
            case HttpMediaTypeNotSupportedException e ->
                    buildErrorDto(RequestExceptionCode.MEDIA_TYPE_NOT_SUPPORTED, status,
                            Optional.ofNullable(e.getContentType())
                                    .map(contentType -> new MediaType(contentType.getType(), contentType.getSubtype()))
                                    .map(MediaType::toString)
                                    .orElse(null));
            case HttpMediaTypeNotAcceptableException ignored ->
                    buildErrorDto(RequestExceptionCode.MEDIA_TYPE_NOT_ACCEPTABLE, status);
            case NoResourceFoundException ignored -> buildErrorDto(RequestExceptionCode.RESOURCE_NOT_FOUND, status);
            case NoHandlerFoundException ignored -> buildErrorDto(RequestExceptionCode.RESOURCE_NOT_FOUND, status);
            case AsyncRequestTimeoutException ignored -> buildErrorDto(RequestExceptionCode.REQUEST_TIMEOUT, status);
            default -> buildErrorDto(DefaultExceptionCode.UNHANDLED_ERROR, status);
        };
    }

    private ResponseEntity<ErrorDto> buildErrorResponse(ExceptionCode exceptionCode, HttpStatus status,
                                                        Object... params) {
        return ResponseEntity.status(status)
                .body(buildErrorDto(exceptionCode, status, params));
    }

    private ErrorDto buildErrorDto(ExceptionCode exceptionCode, HttpStatus status, Object... params) {
        var paramDtos = Arrays.stream(params)
                .map(this::mapToParamDto)
                .toArray(ErrorParamDto[]::new);
        return errorMapper.buildErrorDto(new AbstractException(exceptionCode, paramDtos), status);
    }

    private ErrorParamDto mapToParamDto(Object param) {
        return param == null ? new ObjectErrorParamDto() : errorParamMapper.mapToParamDto(param);
    }

    private String fetchMaxFileSize() {
        return Optional.ofNullable(multipartProperties.getIfAvailable())
                .map(MultipartProperties::getMaxFileSize)
                .map(maxFileSize -> maxFileSize.toMegabytes() + MEGABYTES_SUFFIX)
                .orElse(null);
    }

    private String fetchServiceName(FeignException exception) {
        return Optional.ofNullable(exception.request())
                .map(Request::requestTemplate)
                .map(RequestTemplate::feignTarget)
                .map(Target::name)
                .orElse(null);
    }

    private Map<String, List<String>> buildConstraintViolationErrors(ConstraintViolationException exception) {
        return exception.getConstraintViolations().stream()
                .collect(Collectors.groupingBy(violation -> violation.getPropertyPath().toString(),
                        Collectors.mapping(ConstraintViolation::getMessage, Collectors.toList())));
    }
}
