package ust.servicetool.common.security.configuration.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import ust.servicetool.common.security.authentication.ApiKeyAuthentication;
import ust.servicetool.common.security.endpoint.registry.TechnicalEndpointRegistry;
import ust.servicetool.common.security.utils.AuthenticationUtils;
import ust.servicetool.common.services.exception.AuthorizationException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.common.services.exception.handler.CustomAuthenticationEntryPoint;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import static ust.servicetool.common.security.constant.CustomSecurityHttpHeaders.X_API_KEY;

@Slf4j
@Component
@RequiredArgsConstructor
public class XApiKeyFilter extends OncePerRequestFilter {

    @Value("${security.api-key}")
    private String apiKey;

    private final TechnicalEndpointRegistry technicalEndpointRegistry;
    private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

    @Override
    public void doFilterInternal(@NonNull HttpServletRequest request,
                                 @NonNull HttpServletResponse response,
                                 @NonNull FilterChain filterChain) throws IOException, ServletException, AuthenticationException {
        var requestApiKey = request.getHeader(X_API_KEY);
        if (!isValidApiKey(requestApiKey)) {
            var exception = new AuthorizationException(AccessExceptionCode.X_API_KEY_REQUIRED);
            customAuthenticationEntryPoint.commence(request, response, exception);
            return;
        }
        var authentication = new ApiKeyAuthentication(requestApiKey);
        authentication.setAuthenticated(true);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !technicalEndpointRegistry.isEndpointRegistered(request) ||
               AuthenticationUtils.isAlreadyAuthenticated();
    }

    private boolean isValidApiKey(String value) {
        return value != null && MessageDigest.isEqual(apiKey.getBytes(StandardCharsets.UTF_8),
                value.getBytes(StandardCharsets.UTF_8));
    }
}
