package ust.servicetool.common.services.registry.endpoint;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.EnumUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.server.PathContainer;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.condition.PathPatternsRequestCondition;
import org.springframework.web.servlet.mvc.condition.RequestMethodsRequestCondition;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.util.pattern.PathPattern;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class EndpointRegistry implements InitializingBean {

    @Setter(onMethod_ = {@Autowired})
    private RequestMappingHandlerMapping requestMappingHandlerMapping;
    @Getter
    private Set<RequestMappingInfo> requestMappingInfoSet;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    private Logger log;

    @PostConstruct
    private void init() {
        requestMappingInfoSet = new HashSet<>();
        log = LoggerFactory.getLogger(this.getClass());
    }

    @Override
    public void afterPropertiesSet() {
        requestMappingHandlerMapping.getHandlerMethods().entrySet().stream()
                .filter(entry -> shouldIncludeEndpoint(entry.getKey(), entry.getValue()))
                .map(Map.Entry::getKey)
                .forEach(requestMappingInfoSet::add);
        afterInitRegistration();
        log.info("Registered endpoints: {}", getRequestMappingInfoSet());
    }

    protected boolean shouldIncludeEndpoint(RequestMappingInfo requestMappingInfo, HandlerMethod handlerMethod) {
        return true;
    }

    protected void afterInitRegistration() {
    }

    public void registerEndpoint(String pathRegex, RequestMethod method) {
        var requestMappingInfo = RequestMappingInfo.paths(pathRegex).methods(method).build();
        requestMappingInfoSet.add(requestMappingInfo);
    }

    public boolean isEndpointRegistered(HttpServletRequest request) {
        var requestMethod = EnumUtils.getEnumIgnoreCase(RequestMethod.class, request.getMethod());
        if (requestMethod == null) {
            return false;
        }
        var requestUri = request.getRequestURI();
        return requestUri.startsWith(contextPath) &&
               isEndpointRegistered(requestUri.substring(contextPath.length()), requestMethod);
    }

    public boolean isEndpointRegistered(String requestUri, RequestMethod requestMethod) {
        return requestMappingInfoSet.stream()
                .filter(requestMappingInfo ->
                        !requestMappingInfo.getMethodsCondition().getMethods().isEmpty())
                .filter(requestMappingInfo ->
                        requestMappingInfo.getMethodsCondition().getMethods().contains(requestMethod))
                .map(RequestMappingInfo::getPathPatternsCondition)
                .filter(Objects::nonNull)
                .map(PathPatternsRequestCondition::getPatterns)
                .flatMap(Collection::stream)
                .anyMatch(pattern -> pattern.matches(PathContainer.parsePath(requestUri)));
    }

    public RequestMatcher[] getRegisteredEndpointMatchers() {
        return requestMappingInfoSet.stream()
                .flatMap(info -> {
                    var patterns = Optional.ofNullable(info.getPathPatternsCondition())
                            .map(pathPatternsRequestCondition ->
                                    pathPatternsRequestCondition.getPatterns().stream()
                                            .map(PathPattern::getPatternString)
                                            .collect(Collectors.toSet()))
                            .orElse(Collections.emptySet());
                    var methods = Optional.of(info.getMethodsCondition())
                            .map(RequestMethodsRequestCondition::getMethods)
                            .orElse(Collections.emptySet());
                    return methods.stream()
                            .flatMap(method -> patterns.stream()
                                    .map(pattern -> PathPatternRequestMatcher.withDefaults().matcher(method.asHttpMethod(),
                                            pattern)));
                })
                .toArray(RequestMatcher[]::new);
    }
}
