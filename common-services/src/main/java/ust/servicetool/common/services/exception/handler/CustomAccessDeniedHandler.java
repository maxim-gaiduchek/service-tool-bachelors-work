package ust.servicetool.common.services.exception.handler;

import ust.servicetool.common.services.domain.error.mapper.ErrorMapper;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private final ErrorMapper errorMapper;
    private final ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        var status = HttpStatus.FORBIDDEN;
        var exceptionCode = accessDeniedException instanceof CsrfException
                ? AccessExceptionCode.INVALID_CSRF_TOKEN
                : AccessExceptionCode.ACCESS_DENIED;
        var errorDto = errorMapper.buildErrorDto(exceptionCode, status);
        response.setStatus(status.value());
        response.setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(errorDto));
        response.getWriter().flush();
    }
}
