package ust.servicetool.service.security.configuration;

import feign.Request;
import feign.RequestTemplate;
import feign.RetryableException;
import feign.Target;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.JwtProvider;
import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.domain.error.dto.param.ObjectErrorParamDto;
import ust.servicetool.common.services.exception.ClientException;
import ust.servicetool.common.services.exception.handler.RestResponseExceptionHandler;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RestResponseExceptionHandlerIT extends AbstractIntegrationTest {

    private static final String CONTEXT_PATH = "/security";
    private static final String LOGIN_URL = CONTEXT_PATH + "/auth/login";
    private static final String UNKNOWN_URL = CONTEXT_PATH + "/unknown-resource";

    private static final Long USER_ID = 70L;
    private static final String LOGIN = "exception-handler-login";
    private static final String SERVICE_NAME = "root-service";
    private static final String PARAMETER_NAME = "id";
    private static final String MAX_FILE_SIZE = "20MB";
    private static final String DOWNSTREAM_ERROR_BODY = """
            {"statusCode":"404 NOT_FOUND","code":"ROOT-COM-001","description":"Company with id {} does not exist"}
            """;

    private static final String MALFORMED_REQUEST_BODY_CODE = "API-VLD-002";
    private static final String METHOD_NOT_SUPPORTED_CODE = "API-REQ-001";
    private static final String MEDIA_TYPE_NOT_SUPPORTED_CODE = "API-REQ-002";
    private static final String RESOURCE_NOT_FOUND_CODE = "API-REQ-004";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private RestResponseExceptionHandler restResponseExceptionHandler;
    @Autowired
    private Validator validator;

    private String accessToken;
    private ServletWebRequest webRequest;

    @BeforeEach
    void setUp() {
        accessToken = jwtProvider.generateAccessToken(LOGIN, USER_ID, Set.of(Role.ROLE_ADMIN));
        webRequest = new ServletWebRequest(new MockHttpServletRequest(), new MockHttpServletResponse());
    }

    @Test
    void handleException_shouldReturnMalformedRequestBody_whenJsonIsInvalid() throws Exception {
        mockMvc.perform(withContextPath(post(LOGIN_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(MALFORMED_REQUEST_BODY_CODE));
    }

    @Test
    void handleException_shouldReturnMediaTypeNotSupported_whenContentTypeIsNotJson() throws Exception {
        mockMvc.perform(withContextPath(post(LOGIN_URL))
                        .with(csrf())
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("login"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value(MEDIA_TYPE_NOT_SUPPORTED_CODE))
                .andExpect(jsonPath("$.params[0].value").value(MediaType.TEXT_PLAIN_VALUE));
    }

    @Test
    void handleException_shouldReturnMethodNotSupported_whenMethodIsNotAllowed() throws Exception {
        mockMvc.perform(withContextPath(get(LOGIN_URL))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value(METHOD_NOT_SUPPORTED_CODE))
                .andExpect(jsonPath("$.params[0].value").value("GET"));
    }

    @Test
    void handleException_shouldReturnResourceNotFound_whenEndpointDoesNotExist() throws Exception {
        mockMvc.perform(withContextPath(get(UNKNOWN_URL))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(RESOURCE_NOT_FOUND_CODE));
    }

    @Test
    void handleException_shouldReturnInvalidParameterWithName_whenArgumentTypeMismatches() throws Exception {
        var exception = new MethodArgumentTypeMismatchException("abc", Long.class, PARAMETER_NAME,
                buildMethodParameter(), null);

        var response = restResponseExceptionHandler.handleException(exception, webRequest);

        assertError(response, HttpStatus.BAD_REQUEST, "API-VLD-003");
        assertFirstParamValue(response, PARAMETER_NAME);
    }

    @Test
    void handleException_shouldReturnMissingParameterWithName_whenRequestParameterIsMissing() throws Exception {
        var exception = new MissingServletRequestParameterException(PARAMETER_NAME, "Long");

        var response = restResponseExceptionHandler.handleException(exception, webRequest);

        assertError(response, HttpStatus.BAD_REQUEST, "API-VLD-004");
        assertFirstParamValue(response, PARAMETER_NAME);
    }

    @Test
    void handleException_shouldReturnPayloadTooLargeWithConfiguredMaxSize_whenUploadSizeIsExceeded() throws Exception {
        var response = restResponseExceptionHandler.handleException(new MaxUploadSizeExceededException(1024),
                webRequest);

        assertError(response, HttpStatus.CONTENT_TOO_LARGE, "API-REQ-006");
        assertFirstParamValue(response, MAX_FILE_SIZE);
    }

    @Test
    void handleException_shouldReturnRequestTimeout_whenAsyncRequestTimesOut() throws Exception {
        var response = restResponseExceptionHandler.handleException(new AsyncRequestTimeoutException(), webRequest);

        assertError(response, HttpStatus.SERVICE_UNAVAILABLE, "API-REQ-005");
    }

    @Test
    void handleException_shouldReturnUnhandledError_whenStandardExceptionIsServerError() throws Exception {
        var exception = new MissingPathVariableException(PARAMETER_NAME, buildMethodParameter());

        var response = restResponseExceptionHandler.handleException(exception, webRequest);

        assertError(response, HttpStatus.INTERNAL_SERVER_ERROR, "API-ERR-001");
    }

    @Test
    void handleDataIntegrityViolationException_shouldReturnConflict() {
        var response = restResponseExceptionHandler.handleDataIntegrityViolationException(
                new DataIntegrityViolationException("duplicate key"));

        assertError(response, HttpStatus.CONFLICT, "API-DB-001");
    }

    @Test
    void handleOptimisticLockingFailureException_shouldReturnConflict() {
        var response = restResponseExceptionHandler.handleOptimisticLockingFailureException(
                new ObjectOptimisticLockingFailureException(Object.class, 1L));

        assertError(response, HttpStatus.CONFLICT, "API-DB-002");
    }

    @Test
    void handleReferencedEntityNotFoundException_shouldReturnNotFound() {
        var response = restResponseExceptionHandler.handleReferencedEntityNotFoundException(
                new jakarta.persistence.EntityNotFoundException("not found"));

        assertError(response, HttpStatus.NOT_FOUND, "API-DB-003");
    }

    @Test
    void handleConstraintViolationException_shouldReturnInvalidDtoWithFieldErrors() {
        var violations = validator.validate(new ValidatedValue(null));

        var response = restResponseExceptionHandler.handleConstraintViolationException(
                new ConstraintViolationException(violations));

        assertError(response, HttpStatus.BAD_REQUEST, "API-VLD-001");
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrors()).containsOnlyKeys("value");
    }

    @Test
    void handleClientException_shouldPassDownstreamErrorThrough_whenBodyIsErrorDto() {
        var exception = new ClientException(SERVICE_NAME, 404, DOWNSTREAM_ERROR_BODY, "ROOT-COM-001");

        var response = restResponseExceptionHandler.handleClientException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo(DOWNSTREAM_ERROR_BODY);
    }

    @Test
    void handleClientException_shouldReturnInvalidServiceResponse_whenBodyIsNotErrorDto() {
        var exception = new ClientException(SERVICE_NAME, 502, "<html>Bad gateway</html>", null);

        var response = restResponseExceptionHandler.handleClientException(exception);

        assertError(response, HttpStatus.BAD_GATEWAY, "API-SRV-001");
        assertFirstParamValue(response, SERVICE_NAME);
    }

    @Test
    void handleClientException_shouldReturnInternalRequestRejected_whenApiKeyIsRejected() {
        var exception = new ClientException(SERVICE_NAME, 401, "{\"code\":\"SEC-AUTH-005\"}", "SEC-AUTH-005");

        var response = restResponseExceptionHandler.handleClientException(exception);

        assertError(response, HttpStatus.BAD_GATEWAY, "API-SRV-002");
        assertFirstParamValue(response, SERVICE_NAME);
    }

    @Test
    void handleRetryableException_shouldReturnServiceUnavailable() {
        var requestTemplate = new RequestTemplate()
                .feignTarget(new Target.HardCodedTarget<>(Object.class, SERVICE_NAME, "http://root"));
        var request = Request.create(Request.HttpMethod.GET, "http://root/users", Map.of(), null,
                StandardCharsets.UTF_8, requestTemplate);
        var exception = new RetryableException(-1, "Connection refused", Request.HttpMethod.GET, (Long) null,
                request);

        var response = restResponseExceptionHandler.handleRetryableException(exception);

        assertError(response, HttpStatus.SERVICE_UNAVAILABLE, "API-SRV-003");
        assertFirstParamValue(response, SERVICE_NAME);
    }

    @SuppressWarnings("unused")
    private void handleId(Long id) {
    }

    private MethodParameter buildMethodParameter() throws NoSuchMethodException {
        return new MethodParameter(RestResponseExceptionHandlerIT.class.getDeclaredMethod("handleId", Long.class), 0);
    }

    private void assertError(ResponseEntity<?> response, HttpStatus status, String code) {
        assertThat(response.getStatusCode()).isEqualTo(status);
        assertThat(response.getBody()).isInstanceOf(ErrorDto.class);
        assertThat(((ErrorDto) response.getBody()).getCode()).isEqualTo(code);
    }

    private void assertFirstParamValue(ResponseEntity<?> response, String value) {
        var params = ((ErrorDto) response.getBody()).getParams();
        assertThat(params).hasSize(1);
        assertThat(params.getFirst()).isInstanceOf(ObjectErrorParamDto.class);
        assertThat(((ObjectErrorParamDto) params.getFirst()).getValue()).isEqualTo(value);
    }

    private MockHttpServletRequestBuilder withContextPath(MockHttpServletRequestBuilder requestBuilder) {
        return requestBuilder.contextPath(CONTEXT_PATH);
    }

    private record ValidatedValue(@NotBlank String value) {
    }
}
