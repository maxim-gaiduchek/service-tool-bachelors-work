package ust.servicetool.common.security.endpoint.registry;

import ust.servicetool.common.security.endpoint.annotation.TechnicalEndpoint;
import ust.servicetool.common.services.registry.endpoint.AnnotatedEndpointRegistry;
import org.springframework.stereotype.Component;

@Component
public class TechnicalEndpointRegistry extends AnnotatedEndpointRegistry<TechnicalEndpoint> {

    public TechnicalEndpointRegistry() {
        super(TechnicalEndpoint.class);
    }
}
