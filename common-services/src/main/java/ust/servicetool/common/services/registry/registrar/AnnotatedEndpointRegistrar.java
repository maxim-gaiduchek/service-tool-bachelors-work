package ust.servicetool.common.services.registry.registrar;

import ust.servicetool.common.services.registry.endpoint.AnnotatedEndpointRegistry;

public interface AnnotatedEndpointRegistrar<T extends AnnotatedEndpointRegistry<?>> extends EndpointRegistrar<T> {
}
