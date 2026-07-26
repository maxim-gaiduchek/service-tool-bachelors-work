package ust.servicetool.common.services.websocket.registry.registrar;

import ust.servicetool.common.security.endpoint.registrar.UnsecuredEndpointRegistrar;
import ust.servicetool.common.security.endpoint.registry.UnsecuredEndpointRegistry;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;

@Component
public class WebsocketUnsecuredEndpointRegistrar implements UnsecuredEndpointRegistrar {

    @Override
    public void register(UnsecuredEndpointRegistry registry) {
        registry.registerEndpoint("/websocket/**", RequestMethod.GET);
    }
}
