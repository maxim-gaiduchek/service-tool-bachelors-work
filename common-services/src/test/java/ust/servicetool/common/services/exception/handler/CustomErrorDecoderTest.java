package ust.servicetool.common.services.exception.handler;

import feign.Request;
import feign.RequestTemplate;
import feign.Response;
import feign.Target;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import ust.servicetool.common.services.exception.ClientException;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CustomErrorDecoderTest {

    private static final String SERVICE_NAME = "root-service";
    private static final String METHOD_KEY = "RootClient#getUserById(Long)";
    private static final String ERROR_DTO_BODY = """
            {"statusCode":"404 NOT_FOUND","code":"ROOT-USER-001","description":"User with id {} does not exist"}
            """;

    private CustomErrorDecoder customErrorDecoder;

    @BeforeEach
    void setUp() {
        customErrorDecoder = new CustomErrorDecoder(new ObjectMapper());
    }

    @Test
    void decode_shouldReturnClientExceptionWithErrorCode_whenBodyIsErrorDto() {
        var exception = customErrorDecoder.decode(METHOD_KEY, buildResponse(404, ERROR_DTO_BODY));

        assertThat(exception).isInstanceOf(ClientException.class);
        var clientException = (ClientException) exception;
        assertThat(clientException.getServiceName()).isEqualTo(SERVICE_NAME);
        assertThat(clientException.getStatus()).isEqualTo(404);
        assertThat(clientException.getErrorBody()).isEqualTo(ERROR_DTO_BODY);
        assertThat(clientException.getErrorCode()).isEqualTo("ROOT-USER-001");
    }

    @Test
    void decode_shouldReturnClientExceptionWithoutErrorCode_whenBodyIsNotJson() {
        var exception = (ClientException) customErrorDecoder.decode(METHOD_KEY,
                buildResponse(502, "<html>Bad gateway</html>"));

        assertThat(exception.getErrorCode()).isNull();
        assertThat(exception.getStatus()).isEqualTo(502);
    }

    @Test
    void decode_shouldReturnClientExceptionWithoutErrorCode_whenJsonHasNoCode() {
        var exception = (ClientException) customErrorDecoder.decode(METHOD_KEY,
                buildResponse(500, "{\"message\":\"Internal error\"}"));

        assertThat(exception.getErrorCode()).isNull();
    }

    @Test
    void decode_shouldReturnClientExceptionWithoutBody_whenBodyIsMissing() {
        var exception = (ClientException) customErrorDecoder.decode(METHOD_KEY, buildResponse(503, null));

        assertThat(exception.getErrorBody()).isNull();
        assertThat(exception.getErrorCode()).isNull();
        assertThat(exception.getServiceName()).isEqualTo(SERVICE_NAME);
    }

    private Response buildResponse(int status, String body) {
        var requestTemplate = new RequestTemplate()
                .feignTarget(new Target.HardCodedTarget<>(Object.class, SERVICE_NAME, "http://root"));
        var request = Request.create(Request.HttpMethod.GET, "http://root/users/internal", Map.of(), null,
                StandardCharsets.UTF_8, requestTemplate);
        var builder = Response.builder()
                .status(status)
                .request(request)
                .headers(Map.of());
        if (body != null) {
            builder.body(body, StandardCharsets.UTF_8);
        }
        return builder.build();
    }
}
