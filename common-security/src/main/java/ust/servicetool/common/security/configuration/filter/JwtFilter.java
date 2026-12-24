package ust.servicetool.common.security.configuration.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import ust.servicetool.common.security.constant.JwtTokensConstants;
import ust.servicetool.common.security.endpoint.registry.UnsecuredEndpointRegistry;
import ust.servicetool.common.security.service.JwtProvider;
import ust.servicetool.common.security.utils.AuthenticationUtils;
import ust.servicetool.common.security.utils.JwtUtils;
import ust.servicetool.common.services.exception.AuthorizationException;
import ust.servicetool.common.services.exception.handler.CustomAuthenticationEntryPoint;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private static final String BEARER_TOKEN_PREFIX = JwtTokensConstants.JWT_TOKEN_TYPE + StringUtils.SPACE;

    private final JwtProvider jwtProvider;
    private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;
    private final UnsecuredEndpointRegistry unsecuredEndpointRegistry;

    @Override
    public void doFilterInternal(@NonNull HttpServletRequest request,
                                 @NonNull HttpServletResponse response,
                                 @NonNull FilterChain filterChain) throws IOException, ServletException {
        var token = getTokenFromRequest(request);
        if (StringUtils.isBlank(token)) {
            filterChain.doFilter(request, response);
            return;
        }
        try {
            var claims = jwtProvider.getAccessClaims(token);
            var authentication = JwtUtils.generate(claims);
            authentication.setAuthenticated(true);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
        } catch (AuthorizationException exception) {
            customAuthenticationEntryPoint.commence(request, response, exception);
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return unsecuredEndpointRegistry.isEndpointRegistered(request) ||
               AuthenticationUtils.isAlreadyAuthenticated();
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        var token = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (token != null && token.startsWith(BEARER_TOKEN_PREFIX)) {
            return token.substring(BEARER_TOKEN_PREFIX.length());
        }
        return null;
    }
}
