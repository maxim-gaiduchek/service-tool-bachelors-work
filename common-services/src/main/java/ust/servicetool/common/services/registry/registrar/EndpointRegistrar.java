package ust.servicetool.common.services.registry.registrar;

import ust.servicetool.common.services.registry.endpoint.EndpointRegistry;

public interface EndpointRegistrar<T extends EndpointRegistry> {

    void register(T registry);
}
