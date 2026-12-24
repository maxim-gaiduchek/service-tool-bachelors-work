package ust.servicetool.common.services.exception.handler;

import ust.servicetool.common.services.exception.ClientException;
import feign.Request;
import feign.RequestTemplate;
import feign.Response;
import feign.Target;
import feign.codec.ErrorDecoder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomErrorDecoder implements ErrorDecoder {

    private static final String ERROR_CODE_FIELD = "code";

    private final ObjectMapper objectMapper;

    @Override
    public Exception decode(String methodKey, Response response) {
        var serviceName = fetchServiceName(response);
        var errorBody = readBody(response, methodKey);
        var errorCode = fetchErrorCode(errorBody);
        return new ClientException(serviceName, response.status(), errorBody, errorCode);
    }

    private String fetchServiceName(Response response) {
        return Optional.ofNullable(response.request())
                .map(Request::requestTemplate)
                .map(RequestTemplate::feignTarget)
                .map(Target::name)
                .orElse(null);
    }

    private String readBody(Response response, String methodKey) {
        if (response.body() == null) {
            return null;
        }
        try {
            return IOUtils.toString(response.body().asInputStream(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("Error occurred while reading response body of {}", methodKey, e);
            return null;
        }
    }

    private String fetchErrorCode(String errorBody) {
        if (StringUtils.isBlank(errorBody)) {
            return null;
        }
        try {
            var code = objectMapper.readTree(errorBody).path(ERROR_CODE_FIELD);
            return code.isTextual() ? code.asText() : null;
        } catch (JacksonException e) {
            return null;
        }
    }
}
