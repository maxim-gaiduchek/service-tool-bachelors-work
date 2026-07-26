package ust.servicetool.common.security.endpoint.registry;

import ust.servicetool.common.security.endpoint.annotation.UnsecuredEndpoint;
import ust.servicetool.common.security.endpoint.registrar.UnsecuredEndpointRegistrar;
import ust.servicetool.common.services.registry.endpoint.AnnotatedEndpointRegistry;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.List;

@Component
public class UnsecuredEndpointRegistry extends AnnotatedEndpointRegistry<UnsecuredEndpoint> {

    private final List<UnsecuredEndpointRegistrar> registrars;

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
}
