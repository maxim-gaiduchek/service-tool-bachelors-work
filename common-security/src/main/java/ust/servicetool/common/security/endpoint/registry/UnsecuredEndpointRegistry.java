package ust.servicetool.common.security.endpoint.registry;

import ust.servicetool.common.security.endpoint.annotation.UnsecuredEndpoint;
import ust.servicetool.common.security.endpoint.registrar.UnsecuredEndpointRegistrar;
import ust.servicetool.common.services.registry.endpoint.AnnotatedEndpointRegistry;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.ArrayList;
import java.util.List;

@Component
public class UnsecuredEndpointRegistry extends AnnotatedEndpointRegistry<UnsecuredEndpoint> {

    private final List<UnsecuredEndpointRegistrar> registrars;
    private final List<RequestMatcher> csrfIgnoredEndpointMatchers = new ArrayList<>();

    public UnsecuredEndpointRegistry(List<UnsecuredEndpointRegistrar> registrars) {
        super(UnsecuredEndpoint.class);
        this.registrars = registrars;
    }

    @Override
    protected void afterInitRegistration() {
        registerEndpoint("/swagger-ui/**", RequestMethod.GET);
        registerEndpoint("/v3/api-docs/**", RequestMethod.GET);
        registerEndpoint("/actuator/**", RequestMethod.GET);
        CollectionUtils.emptyIfNull(registrars).forEach(registrar -> registrar.register(this));
    }

    public void registerCsrfIgnoredEndpoint(String pathPattern, RequestMethod method) {
        registerEndpoint(pathPattern, method);
        csrfIgnoredEndpointMatchers.add(PathPatternRequestMatcher.withDefaults()
                .matcher(method.asHttpMethod(), pathPattern));
    }

    public RequestMatcher[] getCsrfIgnoredEndpointMatchers() {
        return csrfIgnoredEndpointMatchers.toArray(RequestMatcher[]::new);
    }
}
