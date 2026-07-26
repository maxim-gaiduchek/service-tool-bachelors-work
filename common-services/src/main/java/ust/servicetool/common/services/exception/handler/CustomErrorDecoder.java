package ust.servicetool.common.services.exception.handler;

import ust.servicetool.common.services.exception.AbstractException;
import ust.servicetool.common.services.exception.ClientException;
import ust.servicetool.common.services.exception.code.DefaultExceptionCode;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        try {
            var errorBody = readBody(response);
            var status = response.status();
            return new ClientException(errorBody, status);
        } catch (IOException | NullPointerException e) {
            log.error("Error occurred while parsing response body", e);
            return new AbstractException(DefaultExceptionCode.UNHANDLED_ERROR);
        }
    }

    private String readBody(Response response) throws IOException, NullPointerException {
        return IOUtils.toString(response.body().asInputStream(), StandardCharsets.UTF_8);
    }
}
